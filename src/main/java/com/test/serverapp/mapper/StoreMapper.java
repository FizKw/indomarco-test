package com.test.serverapp.mapper;

import com.test.serverapp.dto.request.StoreRequest;
import com.test.serverapp.dto.response.StoreResponse;
import com.test.serverapp.model.Store;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StoreMapper {

    /** The branch reference is resolved by the service, not from the request id. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    Store toEntity(StoreRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(StoreRequest request, @MappingTarget Store store);

    @Mapping(source = "branch.id", target = "branchId")
    @Mapping(source = "branch.name", target = "branchName")
    @Mapping(target = "whitelisted", constant = "false")
    StoreResponse toResponse(Store store);

    @Mapping(source = "store.branch.id", target = "branchId")
    @Mapping(source = "store.branch.name", target = "branchName")
    @Mapping(source = "whitelisted", target = "whitelisted")
    StoreResponse toResponse(Store store, boolean whitelisted);
}
