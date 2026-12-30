package com.rytechh.autoresapi.infrastructure;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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

    public Long id() { return id; }
    public Details details() { return details; }
    public Set<Author> authors() { return authors; }

    public void update(Details details, Collection<Author> authors) {
        this.details = details;
        this.authors.clear();
        this.authors.addAll(authors);
    }

    @Embeddable
    public record Details(
            @NotBlank @Size(max = 255) String name,
            @Size(max = 240) String description,
            LocalDate publicationDate,
            LocalDate exhibitionDate) {
        @AssertTrue(message = "Provide a publication or exhibition date")
        public boolean isDated() {
            return publicationDate != null || exhibitionDate != null;
        }
    }
}
