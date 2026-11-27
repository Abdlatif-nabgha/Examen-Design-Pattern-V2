package com.bank.activation;

import java.util.Objects;

public final class LegacyActivationAdapter implements ActivationFunction {
    private final LegacyActivationFunction legacyFunction;

    public LegacyActivationAdapter(LegacyActivationFunction legacyFunction) {
        this.legacyFunction = Objects.requireNonNull(legacyFunction, "legacyFunction must not be null");
    }

    @Override
    public double activate(double value) {
        return legacyFunction.calculate(value);
    }
}
