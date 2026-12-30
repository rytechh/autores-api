package com.rytechh.autoresapi.infrastructure.repository;

import com.rytechh.autoresapi.infrastructure.entity.Author;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
