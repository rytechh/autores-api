package com.rytechh.autoresapi.controller;

import com.rytechh.autoresapi.business.AuthorService;
import com.rytechh.autoresapi.business.dto.in.AuthorRequest;
import com.rytechh.autoresapi.business.dto.out.AuthorResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorService service;

    public AuthorController(AuthorService service) {
        this.service = service;
    }

    @GetMapping
    public List<AuthorResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest body) {
        return service.save(null, body);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest body) {
        return service.save(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
