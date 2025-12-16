package com.pragma.powerup.infrastructure.out.mongodb.repository.impl;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityCustomRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.Fields;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class TraceabilityCustomRepository  implements ITraceabilityCustomRepository {

    private final MongoTemplate mongoTemplate;
    private static final String EMPLOYEE_ID = "id_empleado";
    private static final String ORDER_ID = "id_pedido";
    private static final String DATE = "fecha";
    private static final String COLLECTION = "trazabilidad";
    private static final String AVERAGE_DURATION_MINUTES = "averageDurationInMinutes";

    @Override
    public List<OrderEfficiency> getOrdersEfficiency(Long restaurantId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("id_restaurante").is(restaurantId)),
                Aggregation.group(ORDER_ID)
                        .min(DATE).as("startTime")
                        .max(DATE).as("endTime"),
                Aggregation.project()
                        .and(Fields.UNDERSCORE_ID).as("orderId")
                        .andExpression("(endTime - startTime) / 60000").as("durationInMinutes"));
        return mongoTemplate.aggregate(aggregation, COLLECTION, OrderEfficiency.class)
                .getMappedResults();
    }

    @Override
    public List<EmployeePerformance> getEmployeesRanking(Long restaurantId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("id_restaurante").is(restaurantId)),

                Aggregation.sort(Sort.Direction.ASC, DATE),

                Aggregation.group(ORDER_ID)
                        .last(EMPLOYEE_ID).as(EMPLOYEE_ID)
                        .min(DATE).as("startTime")
                        .max(DATE).as("endTime"),

                Aggregation.project(EMPLOYEE_ID)
                        .and(Fields.UNDERSCORE_ID).as("orderId")
                        .andExpression("(endTime - startTime) / 60000").as("duration"),

                Aggregation.group(EMPLOYEE_ID)
                        .avg("duration").as(AVERAGE_DURATION_MINUTES),

                Aggregation.project()
                        .and(AVERAGE_DURATION_MINUTES).as(AVERAGE_DURATION_MINUTES)
                        .and(Fields.UNDERSCORE_ID).as("employeeId"),

                Aggregation.sort(Sort.Direction.ASC, AVERAGE_DURATION_MINUTES));
        return mongoTemplate.aggregate(aggregation, COLLECTION, EmployeePerformance.class)
                .getMappedResults();
    }
}
