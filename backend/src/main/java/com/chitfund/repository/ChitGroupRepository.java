package com.chitfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chitfund.model.ChitGroup;

import java.util.List;

public interface ChitGroupRepository extends JpaRepository<ChitGroup, Long> {

    List<ChitGroup> findByGroupNameContainingIgnoreCase(String name);

    long countByStatus(String status);
}
