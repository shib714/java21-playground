package com.example.exceptionhandling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TryRemoteTest {

    @Test
    void ofStoresSuccessfulResultAndMapTransformsIt() {
        TryRemote<String> result = TryRemote.of(() -> "flight delayed");

        TryRemote<Integer> length = result.map(String::length);

        assertEquals(14, length.getResult());
    }

    @Test
    void mapPreservesFailure() {
        var cause = new IllegalArgumentException("bad airport code");
        TryRemote<String> failed = TryRemote.of(() -> {
            throw cause;
        });

        TryRemote<Integer> mapped = failed.map(String::length);

        assertSame(cause, mapped.getError());
    }

    @Test
    void mapCapturesMapperException() {
        var cause = new IllegalStateException("conversion failed");

        TryRemote<String> result = TryRemote.<Integer>of(() -> 1)
                .map(value -> {
                    throw cause;
                });

        assertSame(cause, result.getError());
        var exception = assertThrows(RuntimeException.class, result::getResult);
        assertEquals("Invalid invocation", exception.getMessage());
    }
}
