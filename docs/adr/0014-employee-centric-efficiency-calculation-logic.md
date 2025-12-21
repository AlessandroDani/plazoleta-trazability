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

- **Punto de Inicio (startTime):** Para el ranking de empleados, el tiempo comienza a contar desde que el pedido cambia al estado en el que se le asigna un empleado (ej. 'En preparación').
- **Punto Final (endTime):** El tiempo termina cuando el pedido llega a un estado final (ej. 'Listo' o 'Entregado').
- **Cálculo:** Se utiliza la expresión `(max(DATE) - min(DATE)) / 60000` para obtener la duración en minutos, pero solo considerando los eventos donde el pedido ya fue tomado por un operario.

---

## 4. Estado

✅ **Aprobado e Implementado.**

---

## 5. Consecuencias

**Positivas:**
- **Métricas Reales:** El ranking de empleados refleja la velocidad de cocina y despacho real, no el tiempo de espera en cola del cliente.
- **Transparencia:** El propietario puede identificar si los retrasos son por lentitud en la preparación o por falta de empleados para iniciar la toma de pedidos.

**Negativas:**
- **Doble Métrica:** Requiere mantener dos formas de ver el tiempo: una para el cliente (desde la creación) y otra para el ranking (desde la toma por el empleado).

---

## 6. Alternativas consideradas

1. **Tiempo Total (Creación a Entrega):** Se descartó por no ser una métrica representativa del esfuerzo individual del empleado, distorsionando el ranking de productividad.

---

## 7. Resultados esperados

- Rankings de empleados justos y basados en datos operativos controlables.
- Identificación de cuellos de botella específicos en la fase de preparación de alimentos.