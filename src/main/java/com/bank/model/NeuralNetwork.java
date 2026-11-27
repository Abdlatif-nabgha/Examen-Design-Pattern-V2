package com.bank.model;

import com.bank.model.layer.InputLayer;
import com.bank.model.layer.Layer;
import com.bank.model.state.ConstructionState;
import com.bank.model.state.NetworkState;
import com.bank.model.state.TrainedState;
import com.bank.model.state.TrainingState;
import com.bank.observer.StateObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class NeuralNetwork implements NeuralNetworkOperations {
    private final List<Layer> layers;
    private final List<StateObserver> observers = new CopyOnWriteArrayList<>();
    private volatile NetworkState state = new ConstructionState();
    private NetworkState stateBeforeTraining;

    public NeuralNetwork(List<Layer> layers) {
        Objects.requireNonNull(layers, "layers must not be null");
        if (layers.size() < 2) {
            throw new IllegalArgumentException("a network needs an input layer and at least one output layer");
        }
        List<Layer> copiedLayers = new ArrayList<>(layers);
        if (copiedLayers.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("layers must not contain null");
        }
        if (!(copiedLayers.get(0) instanceof InputLayer)) {
            throw new IllegalArgumentException("the first layer must be an input layer");
        }
        if (copiedLayers.stream().skip(1).anyMatch(InputLayer.class::isInstance)) {
            throw new IllegalArgumentException("only the first layer can be an input layer");
        }
        this.layers = Collections.unmodifiableList(copiedLayers);
    }

    public List<Layer> getLayers() {
        return layers;
    }

    public NetworkState getState() {
        return state;
    }

    public void addObserver(StateObserver observer) {
        observers.add(Objects.requireNonNull(observer, "observer must not be null"));
    }

    public void removeObserver(StateObserver observer) {
        observers.remove(observer);
    }

    public void train() {
        state.train(this);
    }

    public void fit(Runnable trainingProcess) {
        state.fit(this, Objects.requireNonNull(trainingProcess, "trainingProcess must not be null"));
    }

    public double[] predict(double[] input) {
        Objects.requireNonNull(input, "input must not be null");
        return state.predict(this, input);
    }

    public synchronized void beginTraining() {
        if (!(state instanceof TrainingState)) {
            stateBeforeTraining = state;
            transitionTo(new TrainingState());
        }
    }

    public synchronized void executeFit(Runnable trainingProcess) {
        Objects.requireNonNull(trainingProcess, "trainingProcess must not be null");
        if (!(state instanceof TrainingState)) {
            stateBeforeTraining = state;
            transitionTo(new TrainingState());
        }
        try {
            trainingProcess.run();
        } catch (RuntimeException | Error failure) {
            transitionTo(stateBeforeTraining);
            stateBeforeTraining = null;
            throw failure;
        }
        transitionTo(new TrainedState());
        stateBeforeTraining = null;
    }

    public synchronized void transitionTo(NetworkState newState) {
        Objects.requireNonNull(newState, "newState must not be null");
        NetworkState previous = state;
        if (previous.getClass() == newState.getClass()) {
            return;
        }
        boolean validTransition = previous instanceof ConstructionState && newState instanceof TrainingState
                || previous instanceof TrainedState && newState instanceof TrainingState
                || previous instanceof TrainingState
                && (newState instanceof TrainedState || newState instanceof ConstructionState);
        if (!validTransition) {
            throw new IllegalStateException(
                    "invalid network state transition: " + previous.getName() + " -> " + newState.getName());
        }
        state = newState;
        for (StateObserver observer : observers) {
            observer.onStateChanged(this, previous, newState);
        }
    }

    public double[] forward(double[] input) {
        if (!(state instanceof TrainedState)) {
            throw new IllegalStateException("the network must be trained before prediction");
        }
        InputLayer inputLayer = (InputLayer) layers.get(0);
        inputLayer.setInput(input);
        double[] output = inputLayer.forward();
        for (int i = 1; i < layers.size(); i++) {
            output = layers.get(i).forward();
        }
        return output;
    }
}
