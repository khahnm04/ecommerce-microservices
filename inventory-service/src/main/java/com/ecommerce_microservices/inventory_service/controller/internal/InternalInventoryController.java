package com.ecommerce_microservices.inventory_service.controller.internal;

import com.ecommerce_microservices.inventory_service.dto.request.CheckStockQuantityRequest;
import com.ecommerce_microservices.inventory_service.dto.response.ApiResponse;
import com.ecommerce_microservices.inventory_service.dto.response.CheckStockQuantityResponse;
import com.ecommerce_microservices.inventory_service.service.InventoryService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RestController
@RequestMapping("/internal/api/v1/inventories")
@RequiredArgsConstructor
public class InternalInventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/check-stock-quantities")
    ApiResponse<List<CheckStockQuantityResponse>> checkStockQuantity(
        @Valid @RequestBody CheckStockQuantityRequest request
    ) {
        var data = inventoryService.checkStockQuantity(request);
        return ApiResponse.<List<CheckStockQuantityResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Stock quantities checked successfully")
            .data(data)
            .build();
    }

}
