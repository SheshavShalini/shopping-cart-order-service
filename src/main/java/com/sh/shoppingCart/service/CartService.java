package com.sh.shoppingCart.service;

import com.sh.shoppingCart.dto.CartItemRequestDto;
import com.sh.shoppingCart.dto.CartItemResponseDto;
import com.sh.shoppingCart.dto.CartResponseDto;
import jakarta.validation.Valid;

public interface CartService {
    CartItemResponseDto addItemToCart(CartItemRequestDto request);

    CartItemResponseDto updateItemToCart(@Valid CartItemRequestDto request);

    CartResponseDto getCartItems(@Valid Long custId);
}
