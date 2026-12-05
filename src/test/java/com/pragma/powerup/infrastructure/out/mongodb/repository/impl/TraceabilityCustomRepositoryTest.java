package com.pragma.powerup.infrastructure.out.mongodb.repository.impl;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Ejecuta las agregaciones reales contra un MongoDB local (base de datos propia, se borra al terminar).
 * Si no hay MongoDB disponible el test se omite.
 */
class TraceabilityCustomRepositoryTest {

    private static final String MONGO_URI = "mongodb://localhost:27017/?serverSelectionTimeoutMS=2000";
    private static final String TEST_DATABASE = "TRAZABILIDAD_TEST";
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OTHER_RESTAURANT_ID = 2L;
    private static final Instant BASE = Instant.parse("2025-12-01T12:00:00Z");

    private static MongoClient mongoClient;
    private static MongoTemplate mongoTemplate;
    private static TraceabilityCustomRepository repository;

    @BeforeAll
    static void setUp() {
        mongoClient = MongoClients.create(MONGO_URI);
        mongoTemplate = new MongoTemplate(mongoClient, TEST_DATABASE);
        assumeTrue(isMongoAvailable(), "MongoDB local no disponible");
        mongoTemplate.getDb().drop();
        mongoTemplate.getCollection("trazabilidad").insertMany(sampleTraces());
        repository = new TraceabilityCustomRepository(mongoTemplate);
    }

    @AfterAll
    static void tearDown() {
        if (isMongoAvailable()) {
            mongoTemplate.getDb().drop();
        }
        mongoClient.close();
    }

    @Test
    void getOrdersEfficiency_OnlyDeliveredOrders_FromCreationToDelivery() {
        Map<Long, Double> efficiency = repository.getOrdersEfficiency(RESTAURANT_ID).stream()
                .collect(Collectors.toMap(OrderEfficiency::getOrderId, OrderEfficiency::getDurationInMinutes));

        assertEquals(Map.of(1L, 40.0, 2L, 25.0), efficiency);
    }

    @Test
    void getEmployeesRanking_OnlyDeliveredOrders_FromPreparationToDelivery_CreditedToEmployeeWhoTookIt() {
        List<EmployeePerformance> ranking = repository.getEmployeesRanking(RESTAURANT_ID);

        assertEquals(2, ranking.size());
        assertEquals(5L, ranking.get(0).getEmployeeId());
        assertEquals(22.0, ranking.get(0).getAverageDurationInMinutes());
        assertEquals(4L, ranking.get(1).getEmployeeId());
        assertEquals(35.0, ranking.get(1).getAverageDurationInMinutes());
    }

    private static List<Document> sampleTraces() {
        List<Document> traces = new ArrayList<>();
        // Entregado por el mismo empleado que lo tomó: total 40 min, preparación -> entrega 35 min (empleado 4)
        traces.add(trace(RESTAURANT_ID, 1L, 0, "PENDIENTE", null));
        traces.add(trace(RESTAURANT_ID, 1L, 5, "EN_PREPARACION", 4L));
        traces.add(trace(RESTAURANT_ID, 1L, 30, "LISTO", 4L));
        traces.add(trace(RESTAURANT_ID, 1L, 40, "ENTREGADO", 4L));
        // Tomado por el empleado 5 y entregado por el 6: total 25 min, 22 min para el empleado 5
        traces.add(trace(RESTAURANT_ID, 2L, 0, "PENDIENTE", null));
        traces.add(trace(RESTAURANT_ID, 2L, 3, "EN_PREPARACION", 5L));
        traces.add(trace(RESTAURANT_ID, 2L, 20, "LISTO", 5L));
        traces.add(trace(RESTAURANT_ID, 2L, 25, "ENTREGADO", 6L));
        // Cancelado, pendiente y en curso: no cuentan
        traces.add(trace(RESTAURANT_ID, 3L, 0, "PENDIENTE", null));
        traces.add(trace(RESTAURANT_ID, 3L, 4, "CANCELADO", null));
        traces.add(trace(RESTAURANT_ID, 4L, 0, "PENDIENTE", null));
        traces.add(trace(RESTAURANT_ID, 5L, 0, "PENDIENTE", null));
        traces.add(trace(RESTAURANT_ID, 5L, 5, "EN_PREPARACION", 4L));
        // Otro restaurante: no cuenta
        traces.add(trace(OTHER_RESTAURANT_ID, 6L, 0, "PENDIENTE", null));
        traces.add(trace(OTHER_RESTAURANT_ID, 6L, 1, "EN_PREPARACION", 7L));
        traces.add(trace(OTHER_RESTAURANT_ID, 6L, 2, "ENTREGADO", 7L));
        return traces;
    }

    private static Document trace(Long restaurantId, Long orderId, int minute, String newStatus, Long employeeId) {
        Document trace = new Document("id_restaurante", restaurantId)
                .append("id_pedido", orderId)
                .append("fecha", Date.from(BASE.plusSeconds(minute * 60L)))
                .append("estado_nuevo", newStatus);
        if (employeeId != null) {
            trace.append("id_empleado", employeeId);
        }
        return trace;
    }

    private static boolean isMongoAvailable() {
        try {
            mongoTemplate.executeCommand(new Document("ping", 1));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
