package com.rytechh.autoresapi.controller;

import com.rytechh.autoresapi.business.AuthorService;
import com.rytechh.autoresapi.business.AuthorService.View;
import com.rytechh.autoresapi.infrastructure.Author;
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
    public List<View> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public View get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public View create(@Valid @RequestBody Author.Details body) {
        return service.save(null, body);
    }

    @PutMapping("/{id}")
    public View update(@PathVariable Long id, @Valid @RequestBody Author.Details body) {
        return service.save(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
