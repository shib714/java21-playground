package com.example.exceptionhandling;

/**
 * Success
 */
public final class Success<T> implements TryRemote<T> {
    
    private final T result;
    
    public Success(T result) {
        this.result = result;
    }
    @Override
    public T getResult() {
        return result;
    }

    @Override
    public Throwable getError() {
        throw new RuntimeException("A successful result has no error");
    }

}
