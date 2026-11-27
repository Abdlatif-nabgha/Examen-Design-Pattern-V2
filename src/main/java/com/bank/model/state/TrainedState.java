package com.bank.model.state;

import com.bank.model.NeuralNetwork;

public final class TrainedState implements NetworkState {
    @Override
    public String getName() {
        return "Trained";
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
        return network.forward(input);
    }
}
