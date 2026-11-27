package com.bank.observer;

import com.bank.model.NeuralNetwork;
import com.bank.model.state.NetworkState;

@FunctionalInterface
public interface StateObserver {
    void onStateChanged(NeuralNetwork network, NetworkState previous, NetworkState current);
}
