package com.example.grocery.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record OrderRequest(
        @NotNull Long customerId,
        @NotEmpty List<Long> groceryItemIds,
        LocalDateTime orderDate
) {
}
