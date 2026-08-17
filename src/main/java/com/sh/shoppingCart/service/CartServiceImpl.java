package com.sh.shoppingCart.service;

import com.sh.shoppingCart.ExceptionHelper;
import com.sh.shoppingCart.dto.CartItemRequestDto;
import com.sh.shoppingCart.dto.CartItemResponseDto;
import com.sh.shoppingCart.dto.CartResponseDto;
import com.sh.graphql.sh_graphql.entity.*;
import com.sh.shoppingCart.entity.*;
import com.sh.shoppingCart.exception.InsufficientStockException;
import com.sh.shoppingCart.exception.ResourceNotFoundException;
import com.sh.shoppingCart.repository.CustomerRepository;
import com.sh.shoppingCart.repository.ProductRepository;
import com.sh.shoppingCart.repository.ShoppingCartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ShoppingCartRepository shoppingCartRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    private static final int RESERVATION_TTL_MINUTES = 20;

    @Override
    @Transactional
    public CartItemResponseDto addItemToCart(CartItemRequestDto request) {

        // 1. Reserve stock FIRST, atomically, before touching the cart at all.
        // Fail fast here rather than creating a cart/item you'd have to roll back.
        int rowsUpdated = productRepository.reserveStock(request.getItemId(), request.getItemQty());
        if (rowsUpdated == 0) {
            ExceptionHelper.throwInsufficientStockException("Insufficient Items");
        }

        Product product = productRepository.findById(request.getItemId())
                .orElseThrow(() ->
                        ExceptionHelper.resourceNotFoundException("Product not found with id: "
                                + request.getItemId()));
        // 2. Find-or-create the customer's ACTIVE cart.
        // This was the inverted if-condition in your draft — the "create" branch
        // belongs when the cart is NOT found, which orElseGet expresses directly.
        ShoppingCart cart = shoppingCartRepository
                .findByCustomer_CustIdAndStatus(request.getCustId(), CartStatus.ACTIVE)
                .orElseGet(() -> createNewCartForCustomer(request.getCustId()));

        // 3. THIS is the DTO -> entity mapping you asked about.
        // Build a CartItem entity from the request DTO. Note itemCostSnapshot
        // comes from `product.getItemCost()` (the live price we just looked up),
        // never from the request DTO itself — a client should never be able to
        // dictate the price it gets charged.
        CartItem cartItem = CartItem.builder()
                .product(product)
                .itemQty(request.getItemQty())
                .itemCostSnapshot(product.getItemCost())
                .itemDetails(request.getItemDetails())
                .reservationExpiresAt(LocalDateTime.now().plusMinutes(RESERVATION_TTL_MINUTES))
                .build();

        // 4. Link both sides of the bidirectional relationship (adds to the
        // list AND sets cartItem.setCart(cart) — see ShoppingCart.addItem()).
        cart.addItem(cartItem);
        cart.setLastUpdatedAt(LocalDateTime.now());

        // 5. Save the cart. Because ShoppingCart.items has cascade = ALL,
        // saving the parent cascades and persists the new CartItem too —
        // you don't need a separate cartItemRepository.save() call.
        ShoppingCart savedCart = shoppingCartRepository.save(cart);

        // The newly added item is the last one in the (now-persisted) list.
        CartItem savedItem = savedCart.getItems().get(savedCart.getItems().size() - 1);

        return toResponseDto(savedItem);
    }

    @Transactional
    @Override
    public CartItemResponseDto updateItemToCart(CartItemRequestDto request) {
        Optional<ShoppingCart> existingCart = Optional.of(shoppingCartRepository.findByCustomer_CustIdAndStatus(request.getCustId(),CartStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found with id: " + request.getCustId())));

       return  updateCart(existingCart,request);

    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDto getCartItems(Long custId) {

        ShoppingCart shoppingCart = shoppingCartRepository
                .findByCustomer_CustIdAndStatus(custId, CartStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active shopping cart found for customer: " + custId));

        List<CartItemResponseDto> itemDtos = shoppingCart.getItems().stream()
                .map(this::toResponseDto)   // reuses the same mapper from addItemToCart
                .toList();

        BigDecimal total = itemDtos.stream()
                .map(item -> item.getItemCostSnapshot().multiply(BigDecimal.valueOf(item.getItemQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponseDto.builder()
                .cartId(shoppingCart.getCartId())
                .custId(custId)
                .status(shoppingCart.getStatus())
                .items(itemDtos)
                .total(total)
                .lastUpdatedAt(shoppingCart.getLastUpdatedAt())
                .build();
    }

    private CartItemResponseDto updateCart(Optional<ShoppingCart> existingCart, CartItemRequestDto request) {
        // scenario1 existing cart item is getting updated
        // 2 or new item needs to be added

        ShoppingCart shoppingCart = existingCart.get();


           Optional<CartItem> cartItem = shoppingCart.getItems()
                   .stream()
                   .filter(item -> item.getProduct().getItemId().equals(request.getItemId()))
                   .findFirst();

            if(cartItem.isPresent()) {
                int rowsUpdated = productRepository.reserveStock(request.getItemId(), request.getItemQty());
                if (rowsUpdated == 0) {
                    throw new InsufficientStockException(
                            "Item " + request.getItemId() + " does not have enough available stock");
                }
               CartItem updateInItem = cartItem.get();
                updateInItem.setItemQty(updateInItem.getItemQty() + request.getItemQty());
                updateInItem.setItemDetails(request.getItemDetails());
                updateInItem.setReservationExpiresAt(LocalDateTime.now().plusMinutes(RESERVATION_TTL_MINUTES));
                shoppingCartRepository.save(shoppingCart);
                return toResponseDto(updateInItem);
            }
            else{
                return addItemToCart(request);
            }

    }

    private ShoppingCart createNewCartForCustomer(Long custId) {
        Customer customer = customerRepository.findById(custId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + custId));

        ShoppingCart newCart = ShoppingCart.builder()
                .customer(customer)
                .status(CartStatus.ACTIVE)
                .build();

        // Saved here so it has a generated cartId before addItem() is called
        // on it back in the calling method — avoids relying on cascade to
        // assign an id to a brand-new parent in the same flush.
        return shoppingCartRepository.save(newCart);
    }

    private CartItemResponseDto toResponseDto(CartItem item) {
        if (Objects.nonNull(item)) {
            return CartItemResponseDto.builder()
                    .cartItemId(item.getCartItemId())
                    .cartId(item.getCart().getCartId())
                    .itemId(item.getProduct().getItemId())
                    .itemName(item.getProduct().getItemName())
                    .itemQty(item.getItemQty())
                    .itemCostSnapshot(item.getItemCostSnapshot())
                    .itemDetails(item.getItemDetails())
                    .reservationExpiresAt(item.getReservationExpiresAt())
                    .build();
        }
        return CartItemResponseDto.builder().build();
    }
}
