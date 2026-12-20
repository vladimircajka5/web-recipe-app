package com.cajkaisinovi.recipes.exception;

public class GeocodingProviderException extends RuntimeException{

    public GeocodingProviderException(String message, Throwable cause) {
        super(message, cause);
    }

    public GeocodingProviderException(String message) {
        super(message);
    }
}
