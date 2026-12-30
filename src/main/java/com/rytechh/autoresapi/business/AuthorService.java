package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class AuthorService {
    private final AuthorRepository authors;
    private final WorkRepository works;

    public AuthorService(AuthorRepository authors, WorkRepository works) {
        this.authors = authors;
        this.works = works;
    }

    public record View(Long id, Author.Details details) {
        static View from(Author entity) {
            return new View(entity.id(), entity.details());
        }
    }

    private Author find(Long id) {
        return authors.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Author not found"));
    }

    public View get(Long id) {
        return View.from(find(id));
    }

    public List<View> list() {
        return authors.findAll().stream().map(View::from).toList();
    }

    @Transactional
    public View save(Long id, Author.Details details) {
        var entity = id == null ? new Author() : find(id);
        entity.update(details);
        return View.from(authors.saveAndFlush(entity));
    }

    @Transactional
    public void delete(Long id) {
        var entity = find(id);
        if (works.existsByAuthors_Id(id)) {
            throw new ResponseStatusException(CONFLICT, "Author still has works");
        }
        authors.delete(entity);
    }
}
