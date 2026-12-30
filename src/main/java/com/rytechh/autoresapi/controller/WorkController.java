package com.rytechh.autoresapi.controller;

import com.rytechh.autoresapi.business.WorkService;
import com.rytechh.autoresapi.business.WorkService.View;
import com.rytechh.autoresapi.infrastructure.Work;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/works")
public class WorkController {
    private final WorkService service;

    public WorkController(WorkService service) {
        this.service = service;
    }

    public record Request(@NotNull @Valid Work.Details details, @NotEmpty Set<@NotNull @Positive Long> authorIds) {}

    @GetMapping
    public List<View> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public View get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public View create(@Valid @RequestBody Request body) {
        return service.save(null, body.details(), body.authorIds());
    }

    @PutMapping("/{id}")
    public View update(@PathVariable Long id, @Valid @RequestBody Request body) {
        return service.save(id, body.details(), body.authorIds());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
