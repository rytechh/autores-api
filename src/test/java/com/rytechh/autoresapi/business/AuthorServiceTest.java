package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthorServiceTest {
    private final AuthorRepository authors = mock(AuthorRepository.class);
    private final WorkRepository works = mock(WorkRepository.class);
    private final AuthorService service = new AuthorService(authors, works);
    private final Author entity = new Author();
    private final Author.Details details = new Author.Details("Example", null, null, null, "Chile", null);

    @BeforeEach
    void prepare() {
        when(authors.findById(1L)).thenReturn(Optional.of(entity));
        when(authors.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void creates() {
        assertEquals(details, service.save(null, details).details());
        verify(authors).saveAndFlush(any(Author.class));
    }

    @Test
    void readsAndLists() {
        when(authors.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(service.get(1L)), service.list());
        assertThrows(ResponseStatusException.class, () -> service.get(2L));
    }

    @Test
    void updatesExistingEntity() {
        service.save(1L, details);
        assertEquals(details, entity.details());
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
        assertThrows(ResponseStatusException.class, () -> service.delete(1L));
        verify(authors, never()).delete(any(Author.class));
    }
}
