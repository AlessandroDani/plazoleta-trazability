package com.pragma.powerup.infrastructure.out.mongodb.repository.impl;

import com.pragma.powerup.application.dto.response.EmployeePerformanceResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityCustomRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class TraceabilityCustomRepositoryImpl implements ITraceabilityCustomRepository {

    private final MongoTemplate mongoTemplate;
    private static final String EMPLOYEE_ID = "employeeId";
    private static final String ORDER_ID = "orderId";
    private static final String DATE = "date";

    @Override
    public List<OrderEfficiencyResponseDto> getOrdersEfficiency() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group(ORDER_ID)
                        .min(DATE).as("startTime")
                        .max(DATE).as("endTime"),
                Aggregation.project(ORDER_ID)
                        .andExpression("(endTime - startTime) / 60000").as("durationInMinutes"));
        return mongoTemplate.aggregate(aggregation, "traceability_logs", OrderEfficiencyResponseDto.class)
                .getMappedResults();
    }

    @Override
    public List<EmployeePerformanceResponseDto> getEmployeesRanking() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group(ORDER_ID)
                        .first(EMPLOYEE_ID).as(EMPLOYEE_ID)
                        .min(DATE).as("startTime")
                        .max(DATE).as("endTime"),
                Aggregation.project(EMPLOYEE_ID)
                        .andExpression("(endTime - startTime) / 60000").as("duration"),
                Aggregation.group(EMPLOYEE_ID)
                        .avg("duration").as("averageDurationInMinutes"),
                Aggregation.sort(Sort.Direction.ASC, "averageDurationInMinutes"));
        return mongoTemplate.aggregate(aggregation, "traceability_logs", EmployeePerformanceResponseDto.class)
                .getMappedResults();
    }
}
