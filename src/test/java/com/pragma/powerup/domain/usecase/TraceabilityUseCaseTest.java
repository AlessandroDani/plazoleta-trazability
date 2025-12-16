package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.TraceabilityNotFoundException;
import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraceabilityUseCaseTest {

    @Mock
    private ITraceabilityPersistencePort traceabilityPersistencePort;

    @InjectMocks
    private TraceabilityUseCase traceabilityUseCase;

    private Traceability sampleTraceability;
    private static final Long SAMPLE_ORDER_ID = 1L;
    private static final Long SAMPLE_RESTAURANT_ID = 10L;
    private static final Long SAMPLE_CLIENT_ID = 100L;
    private static final String SAMPLE_CLIENT_EMAIL = "cliente@mail.com";

    @BeforeEach
    void setUp() {
        sampleTraceability = Traceability.builder()
                .orderId(SAMPLE_ORDER_ID)
                .restaurantId(SAMPLE_RESTAURANT_ID)
                .clientId(SAMPLE_CLIENT_ID)
                .clientEmail(SAMPLE_CLIENT_EMAIL)
                .lastStatus("NONE")
                .newStatus("PENDIENTE")
                .date(LocalDateTime.now())
                .employeeId(null)
                .employeeEmail(null)
                .id(null)
                .build();
    }

    @Test
    void save_delegatesToPersistencePort() {
        traceabilityUseCase.save(sampleTraceability);
        verify(traceabilityPersistencePort, times(1)).save(sampleTraceability);
    }

    @Test
    void getTraceability_returnsListOfTraces_whenFound() {
        List<Traceability> expectedList = Collections.singletonList(sampleTraceability);
        when(traceabilityPersistencePort.getTraceability(SAMPLE_ORDER_ID)).thenReturn(expectedList);

        List<Traceability> actualList = traceabilityUseCase.getTraceability(SAMPLE_ORDER_ID);

        assertNotNull(actualList);
        assertEquals(1, actualList.size());
        assertEquals(expectedList, actualList);
        verify(traceabilityPersistencePort, times(1)).getTraceability(SAMPLE_ORDER_ID);
    }

    @Test
    void getTraceability_throwsException_whenNotFound() {
        when(traceabilityPersistencePort.getTraceability(SAMPLE_ORDER_ID)).thenReturn(Collections.emptyList());

        assertThrows(TraceabilityNotFoundException.class, () ->
                traceabilityUseCase.getTraceability(SAMPLE_ORDER_ID));


        verify(traceabilityPersistencePort, times(1)).getTraceability(SAMPLE_ORDER_ID);
    }

    @Test
    void getEmployeesRanking_returnsRankingList_whenCalled() {
        EmployeePerformance performance = new EmployeePerformance(12345L, 34.0);
        List<EmployeePerformance> expectedList = Collections.singletonList(performance);
        when(traceabilityPersistencePort.getEmployeesRanking(SAMPLE_RESTAURANT_ID)).thenReturn(expectedList);

        List<EmployeePerformance> actualList = traceabilityUseCase.getEmployeesRanking(SAMPLE_RESTAURANT_ID);

        assertNotNull(actualList);
        assertEquals(1, actualList.size());
        assertEquals(expectedList, actualList);
        verify(traceabilityPersistencePort, times(1)).getEmployeesRanking(SAMPLE_RESTAURANT_ID);
    }

    @Test
    void getOrdersEfficiency_returnsEfficiencyMetrics_whenCalled() {
        OrderEfficiency efficiency = new OrderEfficiency(12345L, 30.5);
        List<OrderEfficiency> expectedList = Collections.singletonList(efficiency);
        when(traceabilityPersistencePort.getOrdersEfficiency(SAMPLE_RESTAURANT_ID)).thenReturn(expectedList);

        List<OrderEfficiency> actualList = traceabilityUseCase.getOrdersEfficiency(SAMPLE_RESTAURANT_ID);

        assertNotNull(actualList);
        assertEquals(1, actualList.size());
        assertEquals(expectedList, actualList);
        verify(traceabilityPersistencePort, times(1)).getOrdersEfficiency(SAMPLE_RESTAURANT_ID);
    }
}
