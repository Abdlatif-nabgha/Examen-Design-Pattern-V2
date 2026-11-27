package com.bank.model.layer;

import com.bank.model.Neuron;

import java.util.List;

public final class OutputLayer extends Layer {
    public OutputLayer(String name, List<Neuron> neurons) {
        super(name, neurons);
    }
}
