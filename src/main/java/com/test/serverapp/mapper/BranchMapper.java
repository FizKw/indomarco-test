package com.test.serverapp.mapper;

import com.test.serverapp.dto.request.BranchRequest;
import com.test.serverapp.dto.response.BranchResponse;
import com.test.serverapp.model.Branch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BranchMapper {

    /** The province reference is resolved by the service, not from the request id. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "province", ignore = true)
    @Mapping(target = "stores", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    Branch toEntity(BranchRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "province", ignore = true)
    @Mapping(target = "stores", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(BranchRequest request, @MappingTarget Branch branch);

    @Mapping(source = "province.id", target = "provinceId")
    @Mapping(source = "province.name", target = "provinceName")
    BranchResponse toResponse(Branch branch);
}
