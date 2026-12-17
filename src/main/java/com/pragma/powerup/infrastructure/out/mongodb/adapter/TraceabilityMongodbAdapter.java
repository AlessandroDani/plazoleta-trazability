package com.pragma.powerup.infrastructure.out.mongodb.adapter;

import com.pragma.powerup.domain.model.EmployeePerformance;
import com.pragma.powerup.domain.model.OrderEfficiency;
import com.pragma.powerup.domain.model.Traceability;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.infrastructure.out.mongodb.mapper.ITraceabilityEntityMapper;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityCustomRepository;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITraceabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityMongodbAdapter implements ITraceabilityPersistencePort {

    private final ITraceabilityRepository traceabilityRepository;
    private final ITraceabilityCustomRepository  traceabilityCustomRepository;
    private final ITraceabilityEntityMapper traceabilityEntityMapper;

    @Override
    public void save(Traceability traceability) {
        traceabilityRepository.save(traceabilityEntityMapper.toEntity(traceability));
    }

    @Override
    public List<Traceability> getTraceability(Long orderId) {
        return traceabilityEntityMapper.toTraceabilityList(traceabilityRepository.findByOrderIdOrderByDateAsc(orderId));
    }

    @Override
    public List<EmployeePerformance> getEmployeesRanking(Long restaurantId) {
        return traceabilityCustomRepository.getEmployeesRanking(restaurantId);
    }

    @Override
    public List<OrderEfficiency> getOrdersEfficiency(Long restaurantId) {
        return traceabilityCustomRepository.getOrdersEfficiency(restaurantId);
    }

}
