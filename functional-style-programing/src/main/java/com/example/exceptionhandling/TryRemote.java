package com.example.exceptionhandling;

import java.util.concurrent.Callable;
import java.util.Objects;
import java.util.function.Function;

public sealed interface TryRemote<T> permits Success, Failure {

    T getResult();

    Throwable getError();

    static <T> TryRemote<T> of(Callable<? extends T> code) {
        Objects.requireNonNull(code, "code");
        try {
            return new Success<>(code.call());
        } catch (Exception exception) {
            return new Failure<>(exception);
        }
    }

    default <R> TryRemote<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        if (this instanceof Success<?>) {
            return of(() -> mapper.apply(getResult()));
        }
        return new Failure<>(getError());
    }
}
