# Architectural Decision Record (ADR)

**Título:** Cálculo de Eficiencia de Pedidos basado en Tiempo de Gestión del Empleado  
**Versión:** MADR v2.1  
**Estado:** Aprobado  
**Fecha:** 2025-12-21

---

## 1. Contexto y Problema

Al generar reportes de eficiencia y rankings de empleados, el sistema debe medir cuánto tiempo tarda un pedido en procesarse. Sin embargo, un pedido puede permanecer en estado "Pendiente" (desde que el cliente lo crea) durante mucho tiempo antes de que un empleado lo tome.

**Problema:** Si se calcula el tiempo desde la creación del pedido (estado `NONE` a `PENDIENTE`), se penalizaría injustamente el ranking del empleado por un tiempo en el que él no tenía control sobre el pedido.

---

## 2. Fuerzas

- **Equidad en el Ranking:** El desempeño del empleado debe medirse solo por el tiempo que el pedido estuvo bajo su responsabilidad.
- **Precisión de Métricas:** Diferenciar entre "Tiempo total del pedido" (visto por el cliente) y "Tiempo de preparación" (visto por el negocio).
- **Motivación del Personal:** Evitar métricas negativas causadas por factores externos (como alta demanda o falta de personal para tomar pedidos).

---

## 3. Decisión

Ajustar la lógica de agregación en la trazabilidad para medir la duración basándose en la **interacción del empleado**:

| Métrica | Inicio | Fin | Se atribuye a | Pedidos que cuentan |
|---|---|---|---|---|
| **Ranking de empleados** | Traza con estado nuevo `EN_PREPARACION` (el empleado toma el pedido) | Traza con estado nuevo `ENTREGADO` | Empleado que tomó el pedido (el de la traza `EN_PREPARACION`) | Solo entregados |
| **Eficiencia por pedido** | Traza con estado nuevo `PENDIENTE` (el cliente crea el pedido) | Traza con estado nuevo `ENTREGADO` | — | Solo entregados |

- **Cálculo:** `(max(fecha) - min(fecha)) / 60000` sobre **solo las dos trazas** de inicio y fin de cada pedido, lo que da la duración en minutos.
- **Pedidos excluidos:** pendientes, en curso (`EN_PREPARACION` o `LISTO`) y cancelados. Si se incluyeran, aparecerían con 0 minutos o con tiempos parciales y quedarían como "los más eficientes"; en el ranking, los pedidos sin empleado formarían un grupo `null`.
- **Atribución al empleado que lo tomó:** en Plazoleta cualquier empleado del restaurante puede marcar el pedido como listo o entregado. El pedido queda bajo la responsabilidad de quien lo tomó (el chef), así que el tiempo se le atribuye a él.
- **Implementación** (`TraceabilityCustomRepository`): `match` por restaurante y por los dos estados → `group` por pedido con `min`/`max` de la fecha y `addToSet` de los estados → `match` de los pedidos que tienen **los dos** estados → cálculo de la duración.

---

## 4. Estado

✅ **Aprobado e Implementado.**

**Revisión 2026-12-04:** la primera implementación no cumplía esta decisión: medía desde la creación del pedido también en el ranking, atribuía el pedido al último empleado e incluía pedidos pendientes, en curso y cancelados (que en el ranking aparecían como un empleado `null`). Se corrigió y se cubrió con `TraceabilityCustomRepositoryTest`, que ejecuta las agregaciones contra MongoDB.

---

## 5. Consecuencias

**Positivas:**
- **Métricas Reales:** El ranking de empleados refleja la velocidad de cocina y despacho real, no el tiempo de espera en cola del cliente.
- **Transparencia:** El propietario puede identificar si los retrasos son por lentitud en la preparación o por falta de empleados para iniciar la toma de pedidos.

**Negativas:**
- **Doble Métrica:** Requiere mantener dos formas de ver el tiempo: una para el cliente (desde la creación) y otra para el ranking (desde la toma por el empleado).
- **Pedidos en curso no se ven:** un pedido que lleva mucho tiempo en preparación no aparece en las métricas hasta que se entrega.

---

## 6. Alternativas consideradas

1. **Tiempo Total (Creación a Entrega):** Se descartó por no ser una métrica representativa del esfuerzo individual del empleado, distorsionando el ranking de productividad.

---

## 7. Resultados esperados

- Rankings de empleados justos y basados en datos operativos controlables.
- Identificación de cuellos de botella específicos en la fase de preparación de alimentos.