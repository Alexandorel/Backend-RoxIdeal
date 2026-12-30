package com.roxideal.backend.image;

public class InvalidImageException extends RuntimeException {
    public InvalidImageException() {
        super("Fișierul nu este o imagine JPG, PNG sau WEBP.");
    }
}
