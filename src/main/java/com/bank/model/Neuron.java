package com.bank.model;

import com.bank.activation.ActivationFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Neuron {
    private final double bias;
    private final List<Connection> incomingConnections = new ArrayList<>();
    private ActivationFunction activationFunction;
    private double output;

    public Neuron(double bias, ActivationFunction activationFunction) {
        if (!Double.isFinite(bias)) {
            throw new IllegalArgumentException("bias must be finite");
        }
        this.bias = bias;
        this.activationFunction = Objects.requireNonNull(
                activationFunction, "activationFunction must not be null");
    }

    public double calculateOutput() {
        double sum = bias;
        for (Connection connection : incomingConnections) {
            sum += connection.getWeight() * connection.getSource().getOutput();
        }
        output = activationFunction.activate(sum);
        return output;
    }

    public double getBias() {
        return bias;
    }

    public double getOutput() {
        return output;
    }

    public void setOutput(double output) {
        if (!Double.isFinite(output)) {
            throw new IllegalArgumentException("output must be finite");
        }
        this.output = output;
    }

    public ActivationFunction getActivationFunction() {
        return activationFunction;
    }

    public void setActivationFunction(ActivationFunction activationFunction) {
        this.activationFunction = Objects.requireNonNull(
                activationFunction, "activationFunction must not be null");
    }

    public List<Connection> getIncomingConnections() {
        return Collections.unmodifiableList(incomingConnections);
    }

    void addIncomingConnection(Connection connection) {
        incomingConnections.add(connection);
    }
}
