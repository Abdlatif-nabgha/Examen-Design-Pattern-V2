package com.bank.activation;

public final class SigmoidActivation implements ActivationFunction {
    @Override
    public double activate(double value) {
        return 1.0 / (1.0 + Math.exp(-value));
    }
}
