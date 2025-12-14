package com.pragma.powerup.infrastructure.out.mongodb.adapter;

import com.pragma.powerup.domain.model.Trazabilidad;
import com.pragma.powerup.domain.spi.ITrazabilidadPersistencePort;
import com.pragma.powerup.infrastructure.out.mongodb.mapper.ITrazabilidadEntityMapper;
import com.pragma.powerup.infrastructure.out.mongodb.repository.ITrazabilidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrazabilidadMongodbAdapter implements ITrazabilidadPersistencePort {

    private final ITrazabilidadRepository trazabilidadRepository;
    private final ITrazabilidadEntityMapper  trazabilidadEntityMapper;

    @Override
    public void save(Trazabilidad trazabilidad) {
        trazabilidadRepository.save(trazabilidadEntityMapper.toEntity(trazabilidad));
    }

    @Override
    public Optional<Trazabilidad> findById(Long id) {
//        return trazabilidadRepository.findById(id);
        return null;
    }

    @Override
    public Optional<Trazabilidad> findByOrderId(Long orderId) {
        return trazabilidadRepository.findByOrderId(orderId);
    }

}
