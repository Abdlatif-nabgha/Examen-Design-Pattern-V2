package com.bank.security;

public final class AccessDeniedException extends SecurityException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
