package dev.jcm.arbor.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class Variable<T> implements ReadOnlyVariable<T> {

    private final List<Consumer<? super T>> listeners = new ArrayList<>();
    private T value;
    private boolean changed;

    public Variable(T initial) {
        this.value = initial;
    }

    @Override
    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        if (Objects.equals(this.value, value)) return;
        this.value = value;
        changed = true;
        for (Consumer<? super T> listener : List.copyOf(listeners)) {
            listener.accept(value);
        }
    }

    /**
     * True once each change. Use this if you poll continuously.
     */
    public boolean consumeChange() {
        boolean result = changed;
        changed = false;
        return result;
    }

    @Override
    public Runnable addListener(Consumer<? super T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    public void removeListener(Consumer<? super T> listener) {
        listeners.remove(listener);
    }
}