package com.bank.model.layer;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;

public final class LoggingLayerDecorator extends LayerDecorator {
    private final Consumer<String> logger;

    public LoggingLayerDecorator(Layer decoratedLayer, Consumer<String> logger) {
        super(decoratedLayer);
        this.logger = Objects.requireNonNull(logger, "logger must not be null");
    }

    @Override
    public double[] forward() {
        double[] outputs = super.forward();
        logger.accept("Layer " + getName() + " outputs: " + Arrays.toString(outputs));
        return outputs;
    }
}
