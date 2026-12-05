package com.pragma.powerup.infrastructure.out.mongodb.repository.impl;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityCustomRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.Fields;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class TraceabilityCustomRepository  implements ITraceabilityCustomRepository {

    private final MongoTemplate mongoTemplate;
    private static final String RESTAURANT_ID = "id_restaurante";
    private static final String EMPLOYEE_ID = "id_empleado";
    private static final String ORDER_ID = "id_pedido";
    private static final String DATE = "fecha";
    private static final String NEW_STATUS = "estado_nuevo";
    private static final String COLLECTION = "trazabilidad";
    private static final String START_TIME = "startTime";
    private static final String END_TIME = "endTime";
    private static final String STATUSES = "statuses";
    private static final String DURATION = "duration";
    private static final String DURATION_IN_MINUTES_EXPRESSION = "(endTime - startTime) / 60000";
    private static final String AVERAGE_DURATION_MINUTES = "averageDurationInMinutes";
    private static final String PENDING = "PENDIENTE";
    private static final String IN_PREPARATION = "EN_PREPARACION";
    private static final String DELIVERED = "ENTREGADO";

    /**
     * Eficiencia por pedido: tiempo total que ve el cliente, desde que crea el pedido hasta que se le entrega
     * (ADR 0014, "doble métrica"). Solo cuenta pedidos entregados.
     */
    @Override
    public List<OrderEfficiency> getOrdersEfficiency(Long restaurantId) {
        Aggregation aggregation = Aggregation.newAggregation(
                matchTracesBetween(restaurantId, PENDING, DELIVERED),
                Aggregation.group(ORDER_ID)
                        .min(DATE).as(START_TIME)
                        .max(DATE).as(END_TIME)
                        .addToSet(NEW_STATUS).as(STATUSES),
                matchOrdersThatReached(PENDING, DELIVERED),
                Aggregation.project()
                        .and(Fields.UNDERSCORE_ID).as("orderId")
                        .andExpression(DURATION_IN_MINUTES_EXPRESSION).as("durationInMinutes"));
        return mongoTemplate.aggregate(aggregation, COLLECTION, OrderEfficiency.class)
                .getMappedResults();
    }

    /**
     * Ranking de empleados (ADR 0014): tiempo desde que el empleado toma el pedido (EN_PREPARACION) hasta que se
     * entrega, atribuido al empleado que lo tomó. Solo cuenta pedidos entregados.
     */
    @Override
    public List<EmployeePerformance> getEmployeesRanking(Long restaurantId) {
        Aggregation aggregation = Aggregation.newAggregation(
                matchTracesBetween(restaurantId, IN_PREPARATION, DELIVERED),

                Aggregation.sort(Sort.Direction.ASC, DATE),

                Aggregation.group(ORDER_ID)
                        .first(EMPLOYEE_ID).as(EMPLOYEE_ID)
                        .min(DATE).as(START_TIME)
                        .max(DATE).as(END_TIME)
                        .addToSet(NEW_STATUS).as(STATUSES),

                matchOrdersThatReached(IN_PREPARATION, DELIVERED),

                Aggregation.project(EMPLOYEE_ID)
                        .and(Fields.UNDERSCORE_ID).as("orderId")
                        .andExpression(DURATION_IN_MINUTES_EXPRESSION).as(DURATION),

                Aggregation.group(EMPLOYEE_ID)
                        .avg(DURATION).as(AVERAGE_DURATION_MINUTES),

                Aggregation.project()
                        .and(AVERAGE_DURATION_MINUTES).as(AVERAGE_DURATION_MINUTES)
                        .and(Fields.UNDERSCORE_ID).as("employeeId"),

                Aggregation.sort(Sort.Direction.ASC, AVERAGE_DURATION_MINUTES));
        return mongoTemplate.aggregate(aggregation, COLLECTION, EmployeePerformance.class)
                .getMappedResults();
    }

    /** Deja solo las trazas del restaurante que marcan el inicio y el fin de la medición. */
    private MatchOperation matchTracesBetween(Long restaurantId, String startStatus, String endStatus) {
        return Aggregation.match(Criteria.where(RESTAURANT_ID).is(restaurantId)
                .and(NEW_STATUS).in(startStatus, endStatus));
    }

    /**
     * Descarta los pedidos que no tienen las dos trazas (pendientes, en curso o cancelados): para ellos
     * min y max serían la misma fecha y aparecerían con 0 minutos.
     */
    private MatchOperation matchOrdersThatReached(String startStatus, String endStatus) {
        return Aggregation.match(Criteria.where(STATUSES).all(startStatus, endStatus));
    }
}
