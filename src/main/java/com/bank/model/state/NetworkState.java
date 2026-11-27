package com.bank.model.state;

import com.bank.model.NeuralNetwork;

public interface NetworkState {
    String getName();

    void train(NeuralNetwork network);

    void fit(NeuralNetwork network, Runnable trainingProcess);

    double[] predict(NeuralNetwork network, double[] input);
}
