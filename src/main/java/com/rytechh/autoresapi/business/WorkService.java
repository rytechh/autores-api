package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class WorkService {
    private final WorkRepository works;
    private final AuthorRepository authors;

    public WorkService(AuthorRepository authors, WorkRepository works) {
        this.authors = authors;
        this.works = works;
    }

    public record View(Long id, Work.Details details, Set<Long> authorIds) {
        static View from(Work entity) {
            return new View(entity.id(), entity.details(),
                    entity.authors().stream().map(Author::id).collect(java.util.stream.Collectors.toSet()));
        }
    }

    private Work find(Long id) {
        return works.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Work not found"));
    }

    public View get(Long id) {
        return View.from(find(id));
    }

    public List<View> list() {
        return works.findAll().stream().map(View::from).toList();
    }

    @Transactional
    public View save(Long id, Work.Details details, Set<Long> authorIds) {
        var entity = id == null ? new Work() : find(id);
        var linked = authors.findAllById(authorIds);
        if (linked.size() != authorIds.size()) {
            throw new ResponseStatusException(NOT_FOUND, "Author not found");
        }
        entity.update(details, linked);
        return View.from(works.saveAndFlush(entity));
    }

    @Transactional
    public void delete(Long id) {
        var entity = find(id);
        works.delete(entity);
    }
}
