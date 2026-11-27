package com.bank.model;

import com.bank.model.state.NetworkState;
import com.bank.security.RequiresRole;

public interface NeuralNetworkOperations {
    NetworkState getState();

    @RequiresRole("TRAINER")
    void train();

    @RequiresRole("TRAINER")
    void fit(Runnable trainingProcess);

    @RequiresRole("PREDICTOR")
    double[] predict(double[] input);
}
