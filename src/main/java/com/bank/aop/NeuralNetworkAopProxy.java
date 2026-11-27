package com.bank.aop;

import com.bank.model.NeuralNetwork;
import com.bank.model.NeuralNetworkOperations;
import org.springframework.aop.framework.ProxyFactory;

import java.util.Objects;
import java.util.function.Consumer;

public final class NeuralNetworkAopProxy {
    private NeuralNetworkAopProxy() {
    }

    public static NeuralNetworkOperations create(NeuralNetwork network, Consumer<String> logger) {
        Objects.requireNonNull(network, "network must not be null");
        ProxyFactory proxyFactory = new ProxyFactory();
        proxyFactory.setTarget(network);
        proxyFactory.setInterfaces(NeuralNetworkOperations.class);
        proxyFactory.addAdvice(new LoggingAspect(logger));
        proxyFactory.addAdvice(new SecurityAspect());
        return (NeuralNetworkOperations) proxyFactory.getProxy();
    }
}
