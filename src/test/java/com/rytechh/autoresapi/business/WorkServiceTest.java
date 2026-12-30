package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.infrastructure.entity.Author;
import com.rytechh.autoresapi.infrastructure.repository.AuthorRepository;
import com.rytechh.autoresapi.infrastructure.entity.Work;
import com.rytechh.autoresapi.infrastructure.repository.WorkRepository;
import org.junit.jupiter.api.*;
import com.rytechh.autoresapi.business.dto.in.WorkRequest;
import com.rytechh.autoresapi.business.converter.WorkConverter;
import com.rytechh.autoresapi.infrastructure.exceptions.*;
import org.mapstruct.factory.Mappers;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkServiceTest {
    private final AuthorRepository authors = mock(AuthorRepository.class);
    private final WorkRepository works = mock(WorkRepository.class);
    private final WorkService service = new WorkService(authors, works, Mappers.getMapper(WorkConverter.class));
    private final Work entity = new Work();
    private final WorkRequest request = new WorkRequest(
            new WorkRequest.Details("Example", null, LocalDate.now(), null), Set.of(1L));

    @BeforeEach
    void prepare() {
        when(works.findById(1L)).thenReturn(Optional.of(entity));
        when(works.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(authors.findAllById(Set.of(1L))).thenReturn(List.of(new Author()));
    }

    @Test
    void creates() {
        assertEquals("Example", service.save(null, request).details().name());
        verify(works).saveAndFlush(any(Work.class));
    }

    @Test
    void readsAndLists() {
        when(works.findAll()).thenReturn(List.of(entity));
        assertEquals(List.of(service.get(1L)), service.list());
        assertThrows(ResourceNotFoundException.class, () -> service.get(2L));
    }

    @Test
    void updatesExistingEntity() {
        service.save(1L, request);
        assertEquals("Example", entity.getDetails().name());
        verify(works).saveAndFlush(entity);
    }

    @Test
    void deletes() {
        service.delete(1L);
        verify(works).delete(entity);
    }

    @Test
    void rejectsMissingAuthor() {
        assertThrows(ResourceNotFoundException.class, () -> service.save(null, new WorkRequest(request.details(), Set.of(2L))));
        verify(works, never()).saveAndFlush(any());
    }
}
