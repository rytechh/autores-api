package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.entity.Author;
import com.rytechh.autoresapi.infrastructure.repository.AuthorRepository;
import com.rytechh.autoresapi.infrastructure.repository.WorkRepository;
import org.junit.jupiter.api.*;
import com.rytechh.autoresapi.business.dto.in.AuthorRequest;
import com.rytechh.autoresapi.business.converter.AuthorConverter;
import com.rytechh.autoresapi.infrastructure.exceptions.*;
import org.mapstruct.factory.Mappers;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthorServiceTest {
    private final AuthorRepository authors = mock(AuthorRepository.class);
    private final WorkRepository works = mock(WorkRepository.class);
    private final AuthorService service = new AuthorService(authors, works, Mappers.getMapper(AuthorConverter.class));
    private final Author entity = new Author();
    private final AuthorRequest request = new AuthorRequest("Example", null, null, null, "Chile", null);

    @BeforeEach
    void prepare() {
        when(authors.findById(1L)).thenReturn(Optional.of(entity));
        when(authors.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void creates() {
        assertEquals("Example", service.save(null, request).details().name());
        verify(authors).saveAndFlush(any(Author.class));
    }

    @Test
    void readsAndLists() {
        when(authors.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(service.get(1L)), service.list());
        assertThrows(ResourceNotFoundException.class, () -> service.get(2L));
    }

    @Test
    void updatesExistingEntity() {
        service.save(1L, request);
        assertEquals("Example", entity.getDetails().name());
        verify(authors).saveAndFlush(entity);
    }

    @Test
    void deletes() {
        service.delete(1L);
        verify(authors).delete(entity);
    }

    @Test
    void rejectsDeletionOfLinkedAuthor() {
        when(works.existsByAuthors_Id(1L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.delete(1L));
        verify(authors, never()).delete(any(Author.class));
    }
}
