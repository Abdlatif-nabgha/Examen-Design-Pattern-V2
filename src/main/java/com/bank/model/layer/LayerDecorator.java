package com.bank.model.layer;

import java.util.Objects;

public abstract class LayerDecorator extends Layer {
    private final Layer decoratedLayer;

    protected LayerDecorator(Layer decoratedLayer) {
        super(
                Objects.requireNonNull(decoratedLayer, "decoratedLayer must not be null").getName(),
                decoratedLayer.getNeurons());
        this.decoratedLayer = decoratedLayer;
    }

    protected Layer getDecoratedLayer() {
        return decoratedLayer;
    }

    @Override
    public double[] forward() {
        return decoratedLayer.forward();
    }
}
