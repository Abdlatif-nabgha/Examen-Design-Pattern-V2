package com.bank.model.layer;

import com.bank.model.Neuron;

import java.util.List;

public final class InputLayer extends Layer {
    public InputLayer(String name, List<Neuron> neurons) {
        super(name, neurons);
    }

    public void setInput(double[] input) {
        if (input == null || input.length != getNeurons().size()) {
            throw new IllegalArgumentException("input size must match the input layer");
        }
        for (int i = 0; i < input.length; i++) {
            getNeurons().get(i).setOutput(input[i]);
        }
    }

    @Override
    public double[] forward() {
        return currentOutputs();
    }
}
