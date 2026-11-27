package com.bank.activation;

public final class IdentityActivation implements ActivationFunction {
    @Override
    public double activate(double value) {
        return value;
    }
}
