package com.pragma.powerup.infrastructure.out.mongodb.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.pragma.powerup.infrastructure.out.mongodb.entity.TraceabilityEntity;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.support.MongoRepositoryFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Ejecuta la consulta del historial contra un MongoDB local (base de datos propia, se borra al terminar).
 * Si no hay MongoDB disponible el test se omite.
 */
class TraceabilityRepositoryTest {

    private static final String MONGO_URI = "mongodb://localhost:27017/?serverSelectionTimeoutMS=2000";
    private static final String TEST_DATABASE = "TRAZABILIDAD_TEST_HISTORIAL";
    private static final Long ORDER_ID = 1L;
    private static final Long OTHER_ORDER_ID = 2L;
    private static final LocalDateTime BASE = LocalDateTime.of(2025, 12, 1, 12, 0);

    private static MongoClient mongoClient;
    private static MongoTemplate mongoTemplate;
    private static ITraceabilityRepository repository;

    @BeforeAll
    static void setUp() {
        mongoClient = MongoClients.create(MONGO_URI);
        mongoTemplate = new MongoTemplate(mongoClient, TEST_DATABASE);
        assumeTrue(isMongoAvailable(), "MongoDB local no disponible");
        mongoTemplate.getDb().drop();
        // Se insertan fuera del orden cronológico a propósito: el orden de inserción no debe importar.
        mongoTemplate.insert(trace(ORDER_ID, 30, "EN_PREPARACION", "LISTO"));
        mongoTemplate.insert(trace(OTHER_ORDER_ID, 1, "NONE", "PENDIENTE"));
        mongoTemplate.insert(trace(ORDER_ID, 0, "NONE", "PENDIENTE"));
        mongoTemplate.insert(trace(ORDER_ID, 40, "LISTO", "ENTREGADO"));
        mongoTemplate.insert(trace(ORDER_ID, 5, "PENDIENTE", "EN_PREPARACION"));
        repository = new MongoRepositoryFactory(mongoTemplate).getRepository(ITraceabilityRepository.class);
    }

    @AfterAll
    static void tearDown() {
        if (isMongoAvailable()) {
            mongoTemplate.getDb().drop();
        }
        mongoClient.close();
    }

    @Test
    @DisplayName("HU17.3: el historial de un pedido se devuelve en orden cronológico y solo con sus trazas")
    void findByOrderIdOrderByDateAsc_ReturnsOrderTracesInChronologicalOrder() {
        List<String> statuses = repository.findByOrderIdOrderByDateAsc(ORDER_ID).stream()
                .map(TraceabilityEntity::getNewStatus)
                .collect(Collectors.toList());

        assertEquals(List.of("PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO"), statuses);
    }

    private static TraceabilityEntity trace(Long orderId, int minute, String lastStatus, String newStatus) {
        TraceabilityEntity trace = new TraceabilityEntity();
        trace.setRestaurantId(1L);
        trace.setOrderId(orderId);
        trace.setClientId(8L);
        trace.setDate(BASE.plusMinutes(minute));
        trace.setLastStatus(lastStatus);
        trace.setNewStatus(newStatus);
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
