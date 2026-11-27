# Neural Network Design Patterns

A Java project demonstrating design patterns through a small, feed-forward neural network model.

## Requirements

- Java 25
- Maven 3.9+

## Run the tests

```bash
mvn test
```

## Architecture

Production code is under `src/main/java/com/bank`:

| Package | Responsibility |
|---|---|
| `activation` | Interchangeable activation strategies and the legacy activation adapter |
| `model` | Neural network, neurons, connections, and the operations interface |
| `model.layer` | Input, hidden, and output layers, plus the logging decorator |
| `model.state` | Construction, training, and trained network states |
| `observer` | Observer interface for network state transitions |
| `aop` | Spring AOP logging and role-based authorization |
| `security` | Role annotations, thread-local security context, and access-denied exception |

The network starts in `Construction`. Calling `train()` starts the `Training` state. Calling `fit(Runnable)` runs the supplied training operation, then transitions to `Trained`; if it fails, the previous state is restored. Prediction is available only in the `Trained` state.

Connections are explicit: connect neurons with `new Connection(source, destination, weight)`. Weights must be finite values between `0.0` and `1.0`. Layers are not automatically wired by the network constructor.

## Design patterns

- **Strategy:** `ActivationFunction`, with `IdentityActivation` and `SigmoidActivation`.
- **Adapter:** `LegacyActivationAdapter` adapts `LegacyActivationFunction`.
- **State:** `ConstructionState`, `TrainingState`, and `TrainedState`.
- **Observer:** `StateObserver` receives notifications when the network changes state.
- **Decorator:** `LoggingLayerDecorator` adds output logging to a layer.
- **AOP:** `LoggingAspect` logs operation calls and failures; `SecurityAspect` checks role requirements.

See [`docs/diagramme-classes.puml`](docs/diagramme-classes.puml) for the UML diagram and [`docs/rapport-examen.md`](docs/rapport-examen.md) for the design report. A PDF version is available at [`docs/rapport-examen.pdf`](docs/rapport-examen.pdf).

## Using the secured AOP proxy

Use the proxy returned by `NeuralNetworkAopProxy.create(...)` as the application entry point. Calling the network directly bypasses the AOP interceptors.

```java
NeuralNetworkOperations operations =
    NeuralNetworkAopProxy.create(network, System.out::println);

try (SecurityContext.Scope ignored = SecurityContext.withRoles("TRAINER")) {
    operations.fit(() -> {
        // Supply a training operation here.
    });
}

try (SecurityContext.Scope ignored = SecurityContext.withRoles("PREDICTOR")) {
    double[] output = operations.predict(input);
}
```

`TRAINER` is required for `train()` and `fit()`; `PREDICTOR` is required for `predict()`. The in-memory role context is a teaching example, not production authentication.

## Current limitations

`fit(Runnable)` provides the training lifecycle but does not implement a learning algorithm. Connection weights are currently fixed; backpropagation and weight updates are not included.
