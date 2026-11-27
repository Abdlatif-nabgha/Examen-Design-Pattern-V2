package com.bank.model.state;

import com.bank.model.NeuralNetwork;

public final class TrainingState implements NetworkState {
    @Override
    public String getName() {
        return "Training";
    }

    @Override
    public void train(NeuralNetwork network) {
        throw new IllegalStateException("the network is already training");
    }

    @Override
    public void fit(NeuralNetwork network, Runnable trainingProcess) {
        network.executeFit(trainingProcess);
    }

    @Override
    public double[] predict(NeuralNetwork network, double[] input) {
        throw new IllegalStateException("prediction is unavailable while the network is training");
    }
}
