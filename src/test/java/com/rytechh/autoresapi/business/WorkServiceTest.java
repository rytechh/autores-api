package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkServiceTest {
    private final AuthorRepository authors = mock(AuthorRepository.class);
    private final WorkRepository works = mock(WorkRepository.class);
    private final WorkService service = new WorkService(authors, works);
    private final Work entity = new Work();
    private final Work.Details details = new Work.Details("Example", null, LocalDate.now(), null);

    @BeforeEach
    void prepare() {
        when(works.findById(1L)).thenReturn(Optional.of(entity));
        when(works.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(authors.findAllById(Set.of(1L))).thenReturn(List.of(new Author()));
    }

    @Test
    void creates() {
        assertEquals(details, service.save(null, details, Set.of(1L)).details());
        verify(works).saveAndFlush(any(Work.class));
    }

    @Test
    void readsAndLists() {
        when(works.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(service.get(1L)), service.list());
        assertThrows(ResponseStatusException.class, () -> service.get(2L));
    }

    @Test
    void updatesExistingEntity() {
        service.save(1L, details, Set.of(1L));
        assertEquals(details, entity.details());
        verify(works).saveAndFlush(entity);
    }

    @Test
    void deletes() {
        service.delete(1L);
        verify(works).delete(entity);
    }

    @Test
    void rejectsMissingAuthor() {
        assertThrows(ResponseStatusException.class, () -> service.save(null, details, Set.of(2L)));
        verify(works, never()).saveAndFlush(any());
    }
}
