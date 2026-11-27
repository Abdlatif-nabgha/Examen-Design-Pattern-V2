package com.bank.model.layer;

import com.bank.activation.IdentityActivation;
import com.bank.model.Neuron;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LayerDecoratorTest {
    @Test
    void loggingDecoratorPreservesOutputAndAddsLogging() {
        Neuron neuron = new Neuron(2.0, new IdentityActivation());
        Layer layer = new OutputLayer("output", List.of(neuron));
        List<String> messages = new ArrayList<>();
        Layer decorated = new LoggingLayerDecorator(layer, messages::add);

        assertArrayEquals(new double[]{2.0}, decorated.forward(), 1e-12);
        assertEquals(List.of("Layer output outputs: [2.0]"), messages);
        assertEquals(layer.getNeurons(), decorated.getNeurons());
    }
}
