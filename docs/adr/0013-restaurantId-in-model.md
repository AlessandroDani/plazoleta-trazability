# Architectural Decision Record (ADR)

**Título:** Seguridad en Trazabilidad mediante Filtrado Obligatorio por ID de Restaurante  
**Versión:** MADR v2.1  
**Estado:** Aprobado  
**Fecha:** 2025-12-21

---

## 1. Contexto y Problema

El microservicio de **Trazabilidad** almacena eventos de todos los restaurantes en una base de datos NoSQL (MongoDB). Al exponer endpoints para consultar la eficiencia de pedidos y el ranking de empleados, surge la necesidad de garantizar que un propietario (`OWNER`) solo pueda visualizar las estadísticas de **sus propios restaurantes**.

**Problema:** ¿Cómo asegurar que las consultas de agregación en MongoDB no expongan datos de terceros y validen la pertenencia del restaurante al solicitante?

---

## 2. Fuerzas

- **Privacidad de Datos:** Un propietario no debe tener acceso a las métricas de rendimiento de la competencia.
- **Seguridad:** El sistema debe forzar el paso del `restaurantId` como parámetro de filtro primario.
- **Rendimiento:** Las consultas de agregación en MongoDB deben ser eficientes mediante el uso de índices sobre el campo `id_restaurante`.

---

## 3. Decisión

Implementar un filtrado obligatorio por `id_restaurante` en todas las consultas del `TraceabilityCustomRepository`:

- **Match Inicial:** Cada flujo de agregación (`Aggregation.newAggregation`) debe comenzar con una etapa de `match` utilizando el `restaurantId` proporcionado.
- **Validación de Acceso:** Trazabilidad solo exige el rol `OWNER`. La validación de que el propietario autenticado tenga autoridad sobre el `restaurantId` la hace **Plazoleta** (`restaurant.validateOwner`) antes de llamar a Trazabilidad, porque Trazabilidad no conoce qué restaurante pertenece a qué propietario. *(Corregido por la ADR 0016: la versión anterior afirmaba que esta validación se hacía en Trazabilidad.)*
- **Denegación por Defecto:** Si no se proporciona un ID de restaurante válido o si el usuario no tiene permiso sobre ese ID, la petición debe ser rechazada (403 Forbidden) en lugar de devolver datos globales.

---

## 4. Estado

✅ **Aprobado e Implementado.** El punto "Validación de Acceso" fue corregido por la ADR 0016.

---

## 5. Consecuencias

**Positivas:**
- **Multitenancy Seguro:** Se garantiza el aislamiento de datos entre diferentes cadenas de restaurantes.
- **Optimización:** El uso de `Aggregation.match` como primera etapa permite a MongoDB descartar documentos innecesarios rápidamente, mejorando el tiempo de respuesta.

**Negativas:**
- **Acoplamiento de ID:** El cliente (Frontend) debe conocer y enviar explícitamente el ID del restaurante para generar cualquier reporte.
- **Pertenencia validada fuera del servicio:** un propietario que llame directamente a Trazabilidad puede consultar las métricas de cualquier restaurante (ver ADR 0016).

---

## 6. Alternativas consideradas

1. **Filtrado en memoria (Java):** Se descartó por ser extremadamente ineficiente; traería miles de documentos innecesarios desde la base de datos para filtrarlos después en la aplicación.

---

## 7. Resultados esperados

- Reportes de eficiencia y rankings precisos y privados.
- Prevención de fugas de información sensible de rendimiento operativo.