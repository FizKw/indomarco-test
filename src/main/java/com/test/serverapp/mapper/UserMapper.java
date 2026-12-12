package com.test.serverapp.mapper;

import com.test.serverapp.dto.response.UserResponse;
import com.test.serverapp.model.Role;
import com.test.serverapp.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    UserResponse toResponse(User user);

    default List<String> toRoleNames(Set<Role> roles) {
        if (roles == null) {
            return List.of();
        }
        return roles.stream().map(Role::getName).sorted().toList();
    }
}
