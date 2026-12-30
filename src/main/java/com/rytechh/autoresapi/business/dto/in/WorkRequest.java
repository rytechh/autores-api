package com.rytechh.autoresapi.business.dto.in;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import jakarta.validation.Valid;

public record WorkRequest(@NotNull @Valid Details details, @NotEmpty Set<@NotNull @Positive Long> authorIds) {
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
