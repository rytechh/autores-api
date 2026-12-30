package com.rytechh.autoresapi.controller;

import com.rytechh.autoresapi.business.WorkService;
import com.rytechh.autoresapi.business.dto.in.WorkRequest;
import com.rytechh.autoresapi.business.dto.out.WorkResponse;
import jakarta.validation.Valid;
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

    @GetMapping
    public List<WorkResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public WorkResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public WorkResponse create(@Valid @RequestBody WorkRequest body) {
        return service.save(null, body);
    }

    @PutMapping("/{id}")
    public WorkResponse update(@PathVariable Long id, @Valid @RequestBody WorkRequest body) {
        return service.save(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
