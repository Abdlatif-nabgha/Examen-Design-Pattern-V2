package com.bank.activation;

import com.bank.model.Connection;
import com.bank.model.Neuron;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActivationFunctionTest {
    @Test
    void calculatesWeightedSumAndAppliesActivationStrategy() {
        Neuron input = new Neuron(0.0, new IdentityActivation());
        input.setOutput(2.0);
        Neuron neuron = new Neuron(0.5, new IdentityActivation());
        new Connection(input, neuron, 0.25);

        assertEquals(1.0, neuron.calculateOutput(), 1e-12);
    }

    @Test
    void activationStrategyCanBeReplacedAtRuntime() {
        Neuron neuron = new Neuron(1.0, new IdentityActivation());
        neuron.setActivationFunction(new SigmoidActivation());

        assertEquals(1.0 / (1.0 + Math.exp(-1.0)), neuron.calculateOutput(), 1e-12);
    }

    @Test
    void adapterDelegatesToLegacyActivation() {
        ActivationFunction adapter = new LegacyActivationAdapter(value -> value * 2.0);

        assertEquals(6.0, adapter.activate(3.0));
    }

    @Test
    void connectionRejectsWeightsOutsideRequiredRange() {
        Neuron source = new Neuron(0.0, new IdentityActivation());
        Neuron destination = new Neuron(0.0, new IdentityActivation());

        assertThrows(IllegalArgumentException.class, () -> new Connection(source, destination, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new Connection(source, destination, 1.1));
    }
}
