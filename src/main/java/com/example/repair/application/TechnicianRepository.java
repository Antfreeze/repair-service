package com.example.repair.application;

import com.example.repair.domain.Technician;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository {

    Technician save(Technician technician);

    Optional<Technician> findById(Long id);

    List<Technician> findAll();
}
