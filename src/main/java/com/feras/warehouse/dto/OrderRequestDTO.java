package com.feras.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDTO {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Priority level is required")
    @Min(value = 1, message = "Priority level must be between 1 and 10")
    @Max(value = 10, message = "Priority level must be between 1 and 10")
    private Integer priorityLevel;

    @Builder.Default
    private List<OrderItemRequestDTO> orderItems = List.of();
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class OrderItemRequestDTO {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}