package com.rytechh.autoresapi.business.converter;

import com.rytechh.autoresapi.business.dto.in.WorkRequest;
import com.rytechh.autoresapi.business.dto.out.WorkResponse;
import com.rytechh.autoresapi.infrastructure.entity.Author;
import com.rytechh.autoresapi.infrastructure.entity.Work;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WorkConverter {
    Work.Details toDetails(WorkRequest.Details request);

    @Mapping(target = "details", source = "request.details")
    @Mapping(target = "authors", source = "linked")
    void update(WorkRequest request, List<Author> linked, @MappingTarget Work entity);

    @Mapping(target = "authorIds", source = "authors")
    WorkResponse toResponse(Work entity);

    default Long authorId(Author author) {
        return author.getId();
    }
}
