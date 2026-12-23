package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.RoleEnum;
import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.domain.spi.ITokenPort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.pragma.powerup.domain.exception.DomainException;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.ForbiddenException;
import com.pragma.powerup.domain.exception.NotFoundException;
import org.junit.jupiter.api.function.Executable;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraceabilityUseCaseTest {

    @Mock
    private ITraceabilityPersistencePort traceabilityPersistencePort;

    @Mock
    private ITokenPort tokenPort;

    @InjectMocks
    private TraceabilityUseCase traceabilityUseCase;

    private Traceability sampleTraceability;
    private static final Long SAMPLE_ORDER_ID = 1L;
    private static final Long SAMPLE_RESTAURANT_ID = 10L;
    private static final Long SAMPLE_CLIENT_ID = 100L;
    private static final String SAMPLE_CLIENT_EMAIL = "cliente@mail.com";
    private static final Long OTHER_CLIENT_ID = 200L;
    private static final Long SAMPLE_EMPLOYEE_ID = 50L;
    private static final Long OTHER_EMPLOYEE_ID = 60L;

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
        authenticateAs(SAMPLE_CLIENT_ID, RoleEnum.CLIENT);

        traceabilityUseCase.save(sampleTraceability);

        verify(traceabilityPersistencePort, times(1)).save(sampleTraceability);
    }

    @Test
    void save_ClientRegisteringTraceForAnotherClient_ThrowsTraceAuthorMismatch() {
        authenticateAs(OTHER_CLIENT_ID, RoleEnum.CLIENT);

        assertDomainError(ForbiddenException.class, ErrorMessage.TRACE_AUTHOR_MISMATCH, () -> traceabilityUseCase.save(sampleTraceability));

        verify(traceabilityPersistencePort, never()).save(any());
    }

    @Test
    void save_ClientRegisteringTraceWithEmployeeData_ThrowsTraceAuthorMismatch() {
        authenticateAs(SAMPLE_CLIENT_ID, RoleEnum.CLIENT);
        Traceability traceWithEmployee = employeeTrace(SAMPLE_EMPLOYEE_ID);

        assertDomainError(ForbiddenException.class, ErrorMessage.TRACE_AUTHOR_MISMATCH, () -> traceabilityUseCase.save(traceWithEmployee));

        verify(traceabilityPersistencePort, never()).save(any());
    }

    @Test
    void save_EmployeeRegisteringOwnStatusChange_SavesTrace() {
        authenticateAs(SAMPLE_EMPLOYEE_ID, RoleEnum.EMPLOYEE);
        Traceability employeeTrace = employeeTrace(SAMPLE_EMPLOYEE_ID);

        traceabilityUseCase.save(employeeTrace);

        verify(traceabilityPersistencePort).save(employeeTrace);
    }

    @Test
    void save_EmployeeRegisteringTraceAsAnotherEmployee_ThrowsTraceAuthorMismatch() {
        authenticateAs(SAMPLE_EMPLOYEE_ID, RoleEnum.EMPLOYEE);
        Traceability traceOfOtherEmployee = employeeTrace(OTHER_EMPLOYEE_ID);

        assertDomainError(ForbiddenException.class, ErrorMessage.TRACE_AUTHOR_MISMATCH, () -> traceabilityUseCase.save(traceOfOtherEmployee));

        verify(traceabilityPersistencePort, never()).save(any());
    }

    @Test
    void save_EmployeeRegisteringTraceWithoutEmployee_ThrowsTraceAuthorMismatch() {
        authenticateAs(SAMPLE_EMPLOYEE_ID, RoleEnum.EMPLOYEE);

        assertDomainError(ForbiddenException.class, ErrorMessage.TRACE_AUTHOR_MISMATCH, () -> traceabilityUseCase.save(sampleTraceability));

        verify(traceabilityPersistencePort, never()).save(any());
    }

    @Test
    void save_RoleThatDoesNotRegisterTraces_ThrowsTraceAuthorMismatch() {
        authenticateAs(SAMPLE_CLIENT_ID, RoleEnum.OWNER);

        assertDomainError(ForbiddenException.class, ErrorMessage.TRACE_AUTHOR_MISMATCH, () -> traceabilityUseCase.save(sampleTraceability));

        verify(traceabilityPersistencePort, never()).save(any());
    }

    @Test
    void getTraceability_returnsListOfTraces_whenFound() {
        List<Traceability> expectedList = Collections.singletonList(sampleTraceability);
        when(traceabilityPersistencePort.getTraceability(SAMPLE_ORDER_ID)).thenReturn(expectedList);
        when(tokenPort.getUserId()).thenReturn(SAMPLE_CLIENT_ID);

        List<Traceability> actualList = traceabilityUseCase.getTraceability(SAMPLE_ORDER_ID);

        assertNotNull(actualList);
        assertEquals(1, actualList.size());
        assertEquals(expectedList, actualList);
        verify(traceabilityPersistencePort, times(1)).getTraceability(SAMPLE_ORDER_ID);
    }

    @Test
    void getTraceability_throwsException_whenNotFound() {
        when(traceabilityPersistencePort.getTraceability(SAMPLE_ORDER_ID)).thenReturn(Collections.emptyList());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                traceabilityUseCase.getTraceability(SAMPLE_ORDER_ID));
        assertEquals(ErrorMessage.TRACEABILITY_NOT_FOUND, exception.getError());
        assertEquals("No se encontró ninguna traza para el pedido con id " + SAMPLE_ORDER_ID + ".", exception.getMessage());

        verify(traceabilityPersistencePort, times(1)).getTraceability(SAMPLE_ORDER_ID);
        verifyNoInteractions(tokenPort);
    }

    @Test
    void getTraceability_OrderOfAnotherClient_ThrowsClientIsNotOrderOwner() {
        List<Traceability> traces = Arrays.asList(sampleTraceability, employeeTrace(SAMPLE_EMPLOYEE_ID));
        when(traceabilityPersistencePort.getTraceability(SAMPLE_ORDER_ID)).thenReturn(traces);
        when(tokenPort.getUserId()).thenReturn(OTHER_CLIENT_ID);

        assertDomainError(ForbiddenException.class, ErrorMessage.CLIENT_IS_NOT_ORDER_OWNER, () ->
                traceabilityUseCase.getTraceability(SAMPLE_ORDER_ID));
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

    private void authenticateAs(Long userId, RoleEnum role) {
        when(tokenPort.getUserId()).thenReturn(userId);
        when(tokenPort.getUserRole()).thenReturn(role);
    }

    private Traceability employeeTrace(Long employeeId) {
        return Traceability.builder()
                .orderId(SAMPLE_ORDER_ID)
                .restaurantId(SAMPLE_RESTAURANT_ID)
                .clientId(SAMPLE_CLIENT_ID)
                .clientEmail(SAMPLE_CLIENT_EMAIL)
                .lastStatus("PENDIENTE")
                .newStatus("EN_PREPARACION")
                .date(LocalDateTime.now())
                .employeeId(employeeId)
                .employeeEmail("empleado@mail.com")
                .build();
    }

    private void assertDomainError(Class<? extends DomainException> type, ErrorMessage error, Executable executable) {
        DomainException exception = assertThrows(type, executable);
        assertEquals(error, exception.getError());
    }
}
