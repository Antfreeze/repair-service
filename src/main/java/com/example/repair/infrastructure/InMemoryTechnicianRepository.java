package com.example.repair.infrastructure;

import com.example.repair.application.TechnicianRepository;
import com.example.repair.domain.Technician;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTechnicianRepository implements TechnicianRepository {

    private final Map<Long, Technician> technicians = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Technician save(Technician technician) {
        if (technician.getId() == null) {
            technician.setId(sequence.incrementAndGet());
        }
        technicians.put(technician.getId(), technician);
        return technician;
    }

    @Override
    public Optional<Technician> findById(Long id) {
        return Optional.ofNullable(technicians.get(id));
    }

    @Override
    public List<Technician> findAll() {
        return new ArrayList<>(technicians.values());
    }
}
