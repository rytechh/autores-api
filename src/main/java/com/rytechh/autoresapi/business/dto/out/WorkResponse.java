package com.rytechh.autoresapi.business.dto.out;

import java.time.LocalDate;
import java.util.Set;

public record WorkResponse(Long id, Details details, Set<Long> authorIds) {
    public record Details(String name, String description, LocalDate publicationDate, LocalDate exhibitionDate) {}
}
