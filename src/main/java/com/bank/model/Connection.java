package com.bank.model;

import java.util.Objects;

public final class Connection {
    private final Neuron source;
    private final Neuron destination;
    private final double weight;

    public Connection(Neuron source, Neuron destination, double weight) {
        this.source = Objects.requireNonNull(source, "source must not be null");
        this.destination = Objects.requireNonNull(destination, "destination must not be null");
        if (!Double.isFinite(weight) || weight < 0.0 || weight > 1.0) {
            throw new IllegalArgumentException("weight must be between 0.0 and 1.0");
        }
        this.weight = weight;
        destination.addIncomingConnection(this);
    }

    public Neuron getSource() {
        return source;
    }

    public Neuron getDestination() {
        return destination;
    }

    public double getWeight() {
        return weight;
    }
}
