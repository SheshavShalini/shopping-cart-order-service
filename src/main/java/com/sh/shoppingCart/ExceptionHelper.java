package com.sh.shoppingCart;

import com.sh.shoppingCart.exception.InsufficientStockException;
import com.sh.shoppingCart.exception.ResourceNotFoundException;

public class ExceptionHelper {

    public static ResourceNotFoundException resourceNotFoundException(String message) {
        return new ResourceNotFoundException(message);
    }
    public static void throwInsufficientStockException(String message) {
        throw new InsufficientStockException(message);
    }


}
