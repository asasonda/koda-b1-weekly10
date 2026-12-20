package com.koda.kodaweekly9.category.exception;

public class CategoryIdNotFoundException extends RuntimeException {
    public CategoryIdNotFoundException(long id) {
        super("ID "+ id + " was not found");
    }
}
