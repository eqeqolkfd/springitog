package com.example.demo.exception;

public class ProductHasOrderItemsException extends RuntimeException {
    public ProductHasOrderItemsException(Long productId) {
        super("Нельзя удалить продукт с ID " + productId + ", так как он есть в заказах");
    }
}



