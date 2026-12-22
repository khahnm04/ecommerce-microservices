package com.ecommerce_microservices.inventory_service.service;

import com.ecommerce_microservices.inventory_service.dto.request.CreateInventoryRequest;
import com.ecommerce_microservices.inventory_service.dto.request.CheckStockQuantityRequest;
import com.ecommerce_microservices.inventory_service.dto.response.CreateInventoryResponse;
import com.ecommerce_microservices.inventory_service.dto.response.CheckStockQuantityResponse;
import java.util.List;

public interface InventoryService {

    List<CreateInventoryResponse> createInventory(CreateInventoryRequest request);

    List<CheckStockQuantityResponse> checkStockQuantity(CheckStockQuantityRequest request);

}
