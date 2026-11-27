package com.bank.aop;

import com.bank.activation.IdentityActivation;
import com.bank.model.Connection;
import com.bank.model.NeuralNetwork;
import com.bank.model.NeuralNetworkOperations;
import com.bank.model.Neuron;
import com.bank.model.layer.InputLayer;
import com.bank.model.layer.OutputLayer;
import com.bank.security.AccessDeniedException;
import com.bank.security.SecurityContext;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NeuralNetworkAopTest {
    @Test
    void securityAspectRejectsSensitiveCallsWithoutRequiredRole() {
        NeuralNetworkOperations operations = NeuralNetworkAopProxy.create(createNetwork(), message -> {
        });

        assertThrows(AccessDeniedException.class, operations::train);
        assertThrows(AccessDeniedException.class, () -> operations.predict(new double[]{2.0}));
    }

    @Test
    void authorizedCallsAreLoggedAndCanTrainAndPredict() {
        List<String> messages = new ArrayList<>();
        NeuralNetworkOperations operations = NeuralNetworkAopProxy.create(createNetwork(), messages::add);

        try (SecurityContext.Scope ignored = SecurityContext.withRoles("TRAINER")) {
            operations.fit(() -> {
            });
        }
        try (SecurityContext.Scope ignored = SecurityContext.withRoles("PREDICTOR")) {
            assertArrayEquals(new double[]{2.0}, operations.predict(new double[]{2.0}), 1e-12);
        }

        assertEquals(
                List.of("ENTER fit", "EXIT fit", "ENTER predict", "EXIT predict"),
                messages);
    }

    @Test
    void deniedCallsAreAlsoLoggedAndPropagateTheDenial() {
        List<String> messages = new ArrayList<>();
        NeuralNetworkOperations operations = NeuralNetworkAopProxy.create(createNetwork(), messages::add);

        assertThrows(AccessDeniedException.class, operations::train);

        assertEquals(List.of("ENTER train", "ERROR train: AccessDeniedException"), messages);
    }

    private NeuralNetwork createNetwork() {
        Neuron input = new Neuron(0.0, new IdentityActivation());
        Neuron output = new Neuron(0.0, new IdentityActivation());
        new Connection(input, output, 1.0);
        return new NeuralNetwork(List.of(
                new InputLayer("input", List.of(input)),
                new OutputLayer("output", List.of(output))
        ));
    }
}
