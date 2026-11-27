package com.bank.model;

import com.bank.activation.IdentityActivation;
import com.bank.model.layer.HiddenLayer;
import com.bank.model.layer.InputLayer;
import com.bank.model.layer.OutputLayer;
import com.bank.model.state.ConstructionState;
import com.bank.model.state.TrainedState;
import com.bank.model.state.TrainingState;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NeuralNetworkTest {
    @Test
    void networkStartsInConstructionAndBlocksPredictionUntilTrained() {
        NeuralNetwork network = createNetwork();

        assertEquals(ConstructionState.class, network.getState().getClass());
        assertThrows(IllegalStateException.class, () -> network.predict(new double[]{2.0}));

        network.train();
        assertEquals(TrainingState.class, network.getState().getClass());
        assertThrows(IllegalStateException.class, () -> network.predict(new double[]{2.0}));

        network.fit(() -> {
        });
        assertEquals(TrainedState.class, network.getState().getClass());
        assertArrayEquals(new double[]{3.5}, network.predict(new double[]{2.0}), 1e-12);
    }

    @Test
    void fitNotifiesObserversForTrainingAndCompletion() {
        NeuralNetwork network = createNetwork();
        List<String> transitions = new ArrayList<>();
        network.addObserver((subject, previous, current) ->
                transitions.add(previous.getName() + "->" + current.getName()));

        network.fit(() -> {
        });

        assertEquals(List.of("Construction->Training", "Training->Trained"), transitions);
    }

    @Test
    void failedFitRestoresPreviousStateAndRethrowsFailure() {
        NeuralNetwork network = createNetwork();
        IllegalStateException failure = new IllegalStateException("training failed");

        assertThrows(IllegalStateException.class, () -> network.fit(() -> {
            throw failure;
        }));

        assertEquals(ConstructionState.class, network.getState().getClass());
        assertThrows(IllegalStateException.class, () -> network.predict(new double[]{2.0}));
    }

    private NeuralNetwork createNetwork() {
        Neuron input = new Neuron(0.0, new IdentityActivation());
        Neuron hidden = new Neuron(1.0, new IdentityActivation());
        Neuron output = new Neuron(0.5, new IdentityActivation());
        new Connection(input, hidden, 1.0);
        new Connection(hidden, output, 1.0);
        return new NeuralNetwork(List.of(
                new InputLayer("input", List.of(input)),
                new HiddenLayer("hidden", List.of(hidden)),
                new OutputLayer("output", List.of(output))
        ));
    }
}
