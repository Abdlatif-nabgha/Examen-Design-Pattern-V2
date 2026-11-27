package com.bank.model.state;

import com.bank.model.NeuralNetwork;

public final class ConstructionState implements NetworkState {
    @Override
    public String getName() {
        return "Construction";
    }

    @Override
    public void train(NeuralNetwork network) {
        network.beginTraining();
    }

    @Override
    public void fit(NeuralNetwork network, Runnable trainingProcess) {
        network.executeFit(trainingProcess);
    }

    @Override
    public double[] predict(NeuralNetwork network, double[] input) {
        throw new IllegalStateException("the network must be trained before prediction");
    }
}
