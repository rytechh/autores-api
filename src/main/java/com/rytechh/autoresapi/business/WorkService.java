package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.entity.Author;
import com.rytechh.autoresapi.infrastructure.repository.AuthorRepository;
import com.rytechh.autoresapi.infrastructure.entity.Work;
import com.rytechh.autoresapi.infrastructure.repository.WorkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rytechh.autoresapi.business.dto.in.WorkRequest;
import com.rytechh.autoresapi.business.dto.out.WorkResponse;
import com.rytechh.autoresapi.business.converter.WorkConverter;
import com.rytechh.autoresapi.infrastructure.exceptions.*;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class WorkService {
    private final WorkRepository works;
    private final AuthorRepository authors;

    private final WorkConverter converter;

    public WorkService(AuthorRepository authors, WorkRepository works, WorkConverter converter) {
        this.converter = converter;
        this.authors = authors;
        this.works = works;
    }

    private Work find(Long id) {
        return works.findById(id).orElseThrow(() -> new ResourceNotFoundException("Work not found"));
    }

    public WorkResponse get(Long id) {
        return converter.toResponse(find(id));
    }

    public List<WorkResponse> list() {
        return works.findAll().stream().map(converter::toResponse).toList();
    }

    @Transactional
    public WorkResponse save(Long id, WorkRequest request) {
        Work entity = id == null ? new Work() : find(id);
        Set<Long> authorIds = request.authorIds();
        List<Author> linked = authors.findAllById(authorIds);
        if (linked.size() != authorIds.size()) {
            throw new ResourceNotFoundException("Author not found");
        }
        converter.update(request, linked, entity);
        return converter.toResponse(works.saveAndFlush(entity));
    }

    @Transactional
    public void delete(Long id) {
        Work entity = find(id);
        works.delete(entity);
    }
}
