package com.sh.shoppingCart.dto;




import com.sh.shoppingCart.entity.CartStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponseDto {
    private Long cartId;
    private Long custId;
    private CartStatus status;
    private List<CartItemResponseDto> items;
    private BigDecimal total;
    private LocalDateTime lastUpdatedAt;
}
