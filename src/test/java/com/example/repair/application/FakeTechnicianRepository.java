package com.example.repair.application;

import com.example.repair.domain.Technician;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeTechnicianRepository implements TechnicianRepository {

    private final Map<Long, Technician> technicians = new LinkedHashMap<>();
    private long nextId = 0;

    @Override
    public synchronized Technician save(Technician technician) {
        if (technician.getId() == null) {
            nextId = nextId + 1;
            technician.setId(nextId);
        }
        technicians.put(technician.getId(), technician);
        return technician;
    }

    @Override
    public synchronized Optional<Technician> findById(Long id) {
        return Optional.ofNullable(technicians.get(id));
    }

    @Override
    public synchronized List<Technician> findAll() {
        return new ArrayList<>(technicians.values());
    }
}
