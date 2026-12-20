package com.roxideal.backend.cart;

public class ProductUnavailableException extends RuntimeException {

    private ProductUnavailableException(String message) {
        super(message);
    }

    public static ProductUnavailableException insufficientStock(int available) {
        return new ProductUnavailableException("Stoc insuficient: sunt disponibile doar " + available + " bucăți");
    }

    public static ProductUnavailableException insufficientStock(String product, int available) {
        return new ProductUnavailableException(
                "Stoc insuficient pentru " + product + ": sunt disponibile doar " + available + " bucăți");
    }

    public static ProductUnavailableException noPrice() {
        return new ProductUnavailableException("Produsul nu are încă un preț");
    }
}
