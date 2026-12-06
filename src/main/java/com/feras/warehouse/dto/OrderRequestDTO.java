package com.feras.warehouse.dto;

import jakarta.validation.Valid;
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

    @Valid
    @NotNull(message = "Order items cannot be null")
    @Builder.Default
    private List<@NotNull OrderItemRequestDTO> orderItems = List.of();
}
