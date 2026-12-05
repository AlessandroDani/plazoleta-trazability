# Architectural Decision Record (ADR)

**Título:** Validación de Pertenencia en el Registro y la Consulta de Trazabilidad  
**Versión:** MADR v2.1  
**Estado:** Aprobado  
**Fecha:** 2026-12-04  
**Corrige a:** ADR 0013 (punto "Validación de Acceso")

---

## 1. Contexto y Problema

El microservicio de **Plazoleta** registra y consulta la trazabilidad reenviando el token del usuario que hace la petición:

| Endpoint | Quién lo llama | Qué validaba Trazabilidad |
|---|---|---|
| `POST /api/trazabilidad` | Cliente (crea o cancela su pedido) y Empleado (cambia el estado) | Solo el **rol** |
| `GET /api/trazabilidad/{id}` | Cliente (consulta su pedido) | Solo el **rol** |
| `GET .../ranking/{restaurantId}` y `GET .../eficiencia/pedidos/{restaurantId}` | Propietario | Solo el **rol** |

Plazoleta sí valida la pertenencia antes de llamar (el pedido es del cliente, el pedido es del restaurante del empleado, el restaurante es del propietario). Pero Trazabilidad está expuesto y se puede llamar directamente con un token válido. Llamándolo así:

- **Cualquier cliente podía leer el historial de cualquier pedido** (estados, fechas e id del empleado que lo atendió).
- **Cualquier cliente o empleado podía registrar trazas a nombre de otro usuario**, por ejemplo atribuir pedidos a otro empleado y alterar el ranking y la eficiencia de la ADR 0014.

Además, la ADR 0013 afirmaba que Trazabilidad validaba que el propietario tuviera autoridad sobre el `restaurantId`, cosa que el código no hacía.

**Limitación:** Trazabilidad no conoce qué empleado trabaja en qué restaurante ni qué restaurante pertenece a qué propietario; esa relación vive en Plazoleta. Por sí mismo solo puede comparar lo que trae el **token** (id y rol) con lo que guarda cada **traza** (`id_cliente`, `id_empleado`).

---

## 2. Fuerzas

- **Seguridad (Defensa en Profundidad):** cada servicio debe rechazar lo que puede verificar por sí mismo, aunque otro servicio ya lo haya validado antes.
- **Integridad de las métricas:** el ranking de empleados y la eficiencia se calculan a partir de las trazas; una traza falsa altera los reportes.
- **Responsabilidad de los datos:** Trazabilidad no debe depender de Plazoleta para autorizar (evita la dependencia circular).
- **Dominio sin frameworks (ADR 0003) y modelos ricos (ADR 0004):** la regla debe vivir en el dominio, no en Spring Security.

---

## 3. Decisión

Validar en el dominio de Trazabilidad que el usuario autenticado corresponda a los datos de la traza:

| Operación | Regla | Si no se cumple |
|---|---|---|
| Registrar traza como **CLIENTE** | `id_cliente` = id del token **y** sin `id_empleado` (creación y cancelación) | 403 |
| Registrar traza como **EMPLEADO** | `id_empleado` = id del token | 403 |
| Registrar traza con **otro rol** | No permitido | 403 |
| Consultar trazas de un pedido | Todas las trazas del pedido tienen `id_cliente` = id del token | 403 (404 si el pedido no tiene trazas) |
| Métricas del propietario | Sin cambios: rol PROPIETARIO; la pertenencia del restaurante la valida Plazoleta | — |

**Implementación:**

- `Traceability.isAuthoredBy(userId, role)` y `Traceability.belongsToClient(userId)`: la regla vive en el modelo.
- `ITokenPort` (puerto de salida del dominio) y `TokenAdapter` (lee id y rol del `SecurityContext`): el mismo patrón que usa Plazoleta para obtener el usuario del token.
- `TraceabilityUseCase` lanza `TraceAuthorMismatchException` al registrar y `ClientIsNotOrderOwnerException` al consultar; `ControllerAdvisor` las traduce a **403**.

**Requisito en Plazoleta:** Plazoleta debe enviar `id_cliente` = cliente del pedido e `id_empleado` = id del token del empleado (cambios de la rama `fix/id-errors`). Antes de ese arreglo Plazoleta enviaba `id_cliente` nulo, y con esta validación esas trazas se rechazarían.

---

## 4. Estado

✅ **Aprobado.** Corrige el punto "Validación de Acceso" de la ADR 0013.

---

## 5. Consecuencias

**Positivas:**
- **Historial privado:** un cliente solo puede consultar la trazabilidad de sus propios pedidos.
- **Sin suplantación:** nadie puede registrar trazas a nombre de otro cliente o de otro empleado, lo que protege las métricas de la ADR 0014.
- **Regla en el dominio:** cubierta por `TraceabilityUseCaseTest` (un caso por rol y por tipo de suplantación) y `TokenAdapterTest`.

**Negativas:**
- **Un empleado puede registrar trazas a su nombre en pedidos de otros restaurantes** si llama directamente a Trazabilidad. No se puede evitar aquí porque Trazabilidad no conoce el restaurante del empleado; Plazoleta sí lo valida.
- **Un propietario puede consultar las métricas de cualquier restaurante** si llama directamente a Trazabilidad, por la misma razón.
- **Orden de despliegue:** Plazoleta debe desplegarse con `fix/id-errors` antes o junto con este cambio.
- **Trazas antiguas con `id_cliente` nulo** (registradas antes del arreglo de Plazoleta) dejan de poder consultarse; hay que corregirlas o volver a generarlas. Los datos de `seeds/` ya tienen el `id_cliente` correcto.

---

## 6. Alternativas consideradas

1. **Dejar toda la validación en Plazoleta (situación anterior):** se descartó porque Trazabilidad se puede llamar directamente.
2. **Consultar a Plazoleta desde Trazabilidad** para validar el pedido y el restaurante: cierra los dos huecos del punto 5, pero crea una dependencia circular Plazoleta ↔ Trazabilidad y agrega una llamada de red a cada operación. Se descartó.
3. **Credencial de servicio** (igual que la alternativa 2 de la ADR 0015): Plazoleta registraría las trazas con su propia identidad y Trazabilidad solo aceptaría `POST` de ese servicio. Cierra el hueco del empleado. **Se pospone** porque requiere elegir el mecanismo de autenticación entre servicios.
4. **Guardar el id del propietario en cada traza** para validar las métricas: obliga a mantener la relación restaurante–propietario sincronizada en dos servicios. Se pospone.

---

## 7. Resultados esperados

- Un cliente recibe 403 al consultar o registrar trazas de un pedido que no es suyo.
- Un empleado recibe 403 al registrar una traza a nombre de otro empleado.
- Los flujos normales (crear, cancelar, cambiar de estado, entregar y consultar el propio pedido) funcionan sin cambios cuando Plazoleta envía los ids correctos.
