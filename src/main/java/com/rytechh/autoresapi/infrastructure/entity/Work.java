package com.rytechh.autoresapi.infrastructure.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "works")
public class Work {
    @Id @GeneratedValue
    private Long id;
    @Embedded
    private Details details;

    @ManyToMany
    @JoinTable(name = "work_authors")
    private Set<Author> authors = new LinkedHashSet<>();

    public Long getId() { return id; }
    public Details getDetails() { return details; }
    public Set<Author> getAuthors() { return authors; }

    public void setDetails(Details details) {
        this.details = details;
    }

    @Embeddable
    public record Details(String name, String description, LocalDate publicationDate, LocalDate exhibitionDate) {}
}
