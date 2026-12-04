package dev.jcm.arbor.utils;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Immutable variable interface
 */
public interface ReadOnlyVariable<T> {

    T getValue();

    /**
     * @return a Runnable that removes the listener
     */
    Runnable addListener(Consumer<? super T> listener);

    /**
     * @return A view that applies {@code mapper} to this variable's value whenever it's read.
     */
    default <R> ReadOnlyVariable<R> map(Function<? super T, ? extends R> mapper) {
        ReadOnlyVariable<T> source = this;
        return new ReadOnlyVariable<>() {
            @Override
            public R getValue() {
                return mapper.apply(source.getValue());
            }

            @Override
            public Runnable addListener(Consumer<? super R> listener) {
                return source.addListener(v -> listener.accept(mapper.apply(v)));
            }
        };
    }
}
