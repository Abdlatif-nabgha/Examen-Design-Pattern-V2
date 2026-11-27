package com.bank.security;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class SecurityContext {
    private static final ThreadLocal<Set<String>> CURRENT_ROLES = new ThreadLocal<>();

    private SecurityContext() {
    }

    public static Scope withRoles(String... roles) {
        if (roles == null || Arrays.stream(roles).anyMatch(role -> role == null || role.isBlank())) {
            throw new IllegalArgumentException("roles must not be null or blank");
        }
        Set<String> previousRoles = CURRENT_ROLES.get();
        Set<String> newRoles = Arrays.stream(roles).collect(Collectors.toUnmodifiableSet());
        CURRENT_ROLES.set(newRoles);
        return new Scope(previousRoles);
    }

    public static boolean hasRole(String role) {
        Set<String> roles = CURRENT_ROLES.get();
        return roles != null && roles.contains(role);
    }

    public static final class Scope implements AutoCloseable {
        private final Set<String> previousRoles;
        private boolean closed;

        private Scope(Set<String> previousRoles) {
            this.previousRoles = previousRoles;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            if (previousRoles == null) {
                CURRENT_ROLES.remove();
            } else {
                CURRENT_ROLES.set(previousRoles);
            }
            closed = true;
        }
    }
}
