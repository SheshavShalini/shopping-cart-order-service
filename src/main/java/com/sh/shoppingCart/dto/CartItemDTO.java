package com.sh.shoppingCart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CartItemDTO {
    @NotNull(message = "Customer id is required")
    private Long custId;

    @NotNull(message = "Item id is required")
    private Long itemId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer itemQty;

    // Optional — colour, size, selected offers, etc. Stored as raw JSON text
    // in CartItem.itemDetails; parse/validate structure in the service layer
    // if you want stricter typing than a free-form string.
    private String itemDetails;

}
