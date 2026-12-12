package com.test.serverapp.mapper;

import com.test.serverapp.dto.response.WhitelistStoreResponse;
import com.test.serverapp.model.WhitelistStore;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WhitelistStoreMapper {

    /* No toEntity: the request only carries a store id, which the service must resolve to a Store anyway. */
    @Mapping(source = "store.id", target = "storeId")
    @Mapping(source = "store.code", target = "storeCode")
    @Mapping(source = "store.name", target = "storeName")
    WhitelistStoreResponse toResponse(WhitelistStore whitelistStore);
}
