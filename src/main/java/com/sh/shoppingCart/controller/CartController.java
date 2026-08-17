package com.sh.shoppingCart.controller;

import com.sh.shoppingCart.dto.CartItemRequestDto;
import com.sh.shoppingCart.dto.CartItemResponseDto;
import com.sh.shoppingCart.dto.CartResponseDto;
import com.sh.shoppingCart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponseDto> addItemToCart(@Valid @RequestBody CartItemRequestDto request) {
        return new ResponseEntity<>(cartService.addItemToCart(request), HttpStatus.CREATED);
    }

    @PutMapping("/items")
    public ResponseEntity<CartItemResponseDto> updateItemToCart(@Valid @RequestBody CartItemRequestDto request) {
        return new ResponseEntity<>(cartService.updateItemToCart(request), HttpStatus.ACCEPTED);
    }
    @GetMapping("/items/{custId}")
    public CartResponseDto getCartItems(@Valid @PathVariable Long custId) {
        return cartService.getCartItems(custId);
    }

}

/*
PUT    /cart/items/{itemId}     - update quantity
DELETE /cart/items/{itemId}     - remove item
GET    /cart                    - view current cart + total
POST   /cart/checkout           - initiate payment
POST   /payments/callback       - payment result (simulated or real webhook)
GET    /orders/{id}             - view order
GET    /orders?customerId=      - order history
 */