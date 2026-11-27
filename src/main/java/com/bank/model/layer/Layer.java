package com.bank.model.layer;

import com.bank.model.Neuron;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Layer {
    private final String name;
    private final List<Neuron> neurons;

    protected Layer(String name, List<Neuron> neurons) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        Objects.requireNonNull(neurons, "neurons must not be null");
        if (neurons.isEmpty()) {
            throw new IllegalArgumentException("a layer must contain at least one neuron");
        }
        this.neurons = Collections.unmodifiableList(new ArrayList<>(neurons));
        if (this.neurons.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("neurons must not contain null");
        }
    }

    public String getName() {
        return name;
    }

    public List<Neuron> getNeurons() {
        return neurons;
    }

    public double[] forward() {
        double[] outputs = new double[neurons.size()];
        for (int i = 0; i < neurons.size(); i++) {
            outputs[i] = neurons.get(i).calculateOutput();
        }
        return outputs;
    }

    protected double[] currentOutputs() {
        double[] outputs = new double[neurons.size()];
        for (int i = 0; i < neurons.size(); i++) {
            outputs[i] = neurons.get(i).getOutput();
        }
        return outputs;
    }
}
