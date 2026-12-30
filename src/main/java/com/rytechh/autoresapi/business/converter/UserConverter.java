package com.rytechh.autoresapi.business.converter;

import com.rytechh.autoresapi.business.dto.out.UserResponse;
import com.rytechh.autoresapi.infrastructure.entity.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserConverter {
    UserResponse toResponse(UserAccount account);
}
