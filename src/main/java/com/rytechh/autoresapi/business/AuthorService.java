package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.entity.Author;
import com.rytechh.autoresapi.infrastructure.repository.AuthorRepository;
import com.rytechh.autoresapi.infrastructure.repository.WorkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rytechh.autoresapi.business.dto.in.AuthorRequest;
import com.rytechh.autoresapi.business.dto.out.AuthorResponse;
import com.rytechh.autoresapi.business.converter.AuthorConverter;
import com.rytechh.autoresapi.infrastructure.exceptions.*;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class AuthorService {
    private final AuthorRepository authors;
    private final WorkRepository works;

    private final AuthorConverter converter;

    public AuthorService(AuthorRepository authors, WorkRepository works, AuthorConverter converter) {
        this.converter = converter;
        this.authors = authors;
        this.works = works;
    }

    private Author find(Long id) {
        return authors.findById(id).orElseThrow(() -> new ResourceNotFoundException("Author not found"));
    }

    public AuthorResponse get(Long id) {
        Author author = find(id);
        return converter.toResponse(author);
    }

    public List<AuthorResponse> list() {
        return authors.findAll().stream().map(converter::toResponse).toList();
    }

    @Transactional
    public AuthorResponse save(Long id, AuthorRequest request) {
        Author entity = id == null ? new Author() : find(id);
        converter.update(request, entity);
        return converter.toResponse(authors.saveAndFlush(entity));
    }

    @Transactional
    public void delete(Long id) {
        Author entity = find(id);
        if (works.existsByAuthors_Id(id)) {
            throw new ConflictException("Author still has works");
        }
        authors.delete(entity);
    }
}
