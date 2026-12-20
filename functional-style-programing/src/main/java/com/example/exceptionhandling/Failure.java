package com.example.exceptionhandling;

import java.util.Objects;

/**
 * Failure
 */
public final class Failure<T> implements TryRemote<T> {

    private final Throwable throwable;

    public Failure(Throwable throwable) {
        this.throwable = throwable;
    }

    @Override
    public T getResult() {
        throw new RuntimeException("Invalid invocation");
    }

    @Override
    public Throwable getError() {
        return throwable;
    }

}
