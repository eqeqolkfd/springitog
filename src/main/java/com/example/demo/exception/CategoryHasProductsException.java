package com.example.demo.exception;

public class CategoryHasProductsException extends RuntimeException {
    public CategoryHasProductsException(Long categoryId) {
        super("Нельзя удалить категорию с ID " + categoryId + ", так как в ней есть продукты");
    }
}



