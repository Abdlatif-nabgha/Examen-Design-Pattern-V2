package com.bank.model.layer;

import com.bank.model.Neuron;

import java.util.List;

public final class HiddenLayer extends Layer {
    public HiddenLayer(String name, List<Neuron> neurons) {
        super(name, neurons);
    }
}
