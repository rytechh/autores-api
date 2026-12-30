package com.rytechh.autoresapi.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRepository extends JpaRepository<Work, Long> {
    boolean existsByAuthors_Id(Long id);
}
