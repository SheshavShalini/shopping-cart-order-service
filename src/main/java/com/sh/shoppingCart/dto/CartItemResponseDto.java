package com.sh.shoppingCart.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemResponseDto {
    private Long cartItemId;
    private Long cartId;
    private Long itemId;
    private String itemName;
    private Integer itemQty;
    private BigDecimal itemCostSnapshot;
    private String itemDetails;
    private LocalDateTime reservationExpiresAt;
}
