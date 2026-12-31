package com.ecommerce_microservices.order_service.mapper;

import com.ecommerce_microservices.order_service.entity.Order;
import com.ecommerce_microservices.order_service.entity.OrderItem;
import com.ecommerce_microservices.order_service.entity.ShippingAddress;
import com.ecommerce_microservices.order_service.dto.request.ShippingAddressRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import com.ecommerce_microservices.order_service.dto.response.ShippingAddressResponse;
import com.ecommerce_microservices.order_service.dto.response.OrderDetailResponse;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrderMapper {

    OrderDetailResponse toOrderDetailResponse(Order order);

    @Mapping(target = "orderId", source = "order.id")
    OrderDetailResponse.OrderItem toOrderItemResponse(OrderItem orderItem);

    CreateOrderResponse toOrderCreateResponse(Order order);

    @Mapping(target = "orderId", source = "order.id")
    CreateOrderResponse.OrderItem toCreateOrderItemResponse(OrderItem orderItem);

    ShippingAddress toShippingAddress(ShippingAddressRequest request);

    ShippingAddressResponse toShippingAddressResponse(ShippingAddress shippingAddress);

}
