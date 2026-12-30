package com.rytechh.autoresapi.business.converter;

import com.rytechh.autoresapi.business.dto.in.AuthorRequest;
import com.rytechh.autoresapi.business.dto.out.AuthorResponse;
import com.rytechh.autoresapi.infrastructure.entity.Author;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AuthorConverter {
    Author.Details toDetails(AuthorRequest request);

    @Mapping(target = "details", source = "request")
    void update(AuthorRequest request, @MappingTarget Author entity);

    AuthorResponse toResponse(Author entity);
}
