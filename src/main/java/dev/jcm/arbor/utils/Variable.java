package dev.jcm.arbor.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

public class Variable<T> implements ReadOnlyVariable<T> {

    private final List<Consumer<? super T>> listeners = new ArrayList<>();
    private final BiPredicate<T, T> same;
    private T value;
    private boolean changed;

    public Variable(T initial) {
        this(initial, Objects::equals);
    }

    public Variable(T initial, BiPredicate<T, T> same) {
        this.value = initial;
        this.same = same;
    }

    @Override
    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        if (same.test(this.value, value)) return;
        this.value = value;
        changed = true;
        for (Consumer<? super T> listener : List.copyOf(listeners)) {
            listener.accept(value);
        }
    }

    @Override
    public Runnable addListener(Consumer<? super T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    /**
     * True once each change. Use this if you poll continuously.
     */
    public boolean consumeChange() {
        boolean result = changed;
        changed = false;
        return result;
    }

    public void removeListener(Consumer<? super T> listener) {
        listeners.remove(listener);
    }
}