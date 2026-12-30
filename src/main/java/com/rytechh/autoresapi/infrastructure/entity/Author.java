package com.rytechh.autoresapi.infrastructure.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "authors")
public class Author {
    @Id @GeneratedValue
    private Long id;
    @Embedded
    private Details details;

    public Long getId() { return id; }
    public Details getDetails() { return details; }

    public void setDetails(Details details) {
        this.details = details;
    }

    @Embeddable
    public record Details(String name, String sex, @Column(unique = true) String email, LocalDate birthDate, String country, @Column(unique = true) String cpf) {}
}
