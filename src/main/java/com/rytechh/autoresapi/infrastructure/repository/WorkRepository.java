package com.rytechh.autoresapi.infrastructure.repository;

import com.rytechh.autoresapi.infrastructure.entity.Work;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRepository extends JpaRepository<Work, Long> {
    boolean existsByAuthors_Id(Long id);
}
