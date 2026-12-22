package com.ecommerce_microservices.inventory_service.mapper;

import com.ecommerce_microservices.inventory_service.dto.request.CreateInventoryRequest;
import com.ecommerce_microservices.inventory_service.dto.response.CreateInventoryResponse;
import com.ecommerce_microservices.inventory_service.entity.Inventory;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InventoryMapper {

    Inventory toInventory(CreateInventoryRequest.CreateInventoryItem item);

    CreateInventoryResponse toCreateInventoryResponse(Inventory inventory);

}
