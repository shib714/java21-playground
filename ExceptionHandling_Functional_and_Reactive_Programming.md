# Exception Handling in Functional and Reactive Programming

This guide follows the examples in the `com.example.exceptionhandling` package in order. It starts with a direct API call, shows how the same operation can be used with loops and streams, and then introduces a small `TryRemote<T>` result type that represents either a value or an exception as in reactive programing.

> **Scope note:** Despite the package comments and this guide's title, the current examples use blocking I/O and Java Streams. They demonstrate functional-style error handling, not asynchronous or reactive-stream processing.

The central design question throughout the tutorial is: **where should a failure go?** A caller can stop by throwing, handle it immediately, convert it to display text, or preserve it as a typed outcome for a later decision. Each approach is useful in some context; the goal is to make the decision deliberate rather than hide an error in a string or catch it too early.

## 0. Project setup

The examples are in the `functional-style-programing` Maven module. The code uses Java 21 (including pattern matching in a `switch` expression), Jackson to read the JSON response, and JUnit 5 for the `TryRemote` tests.

The module declares these dependencies:

```xml
<dependencies>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

The parent POM manages their versions. The JUnit dependency is test-scoped; Jackson is needed by the application code.

## 1. Make the remote call and extract the response field

`Simple.getFlightStatus` builds a URL from an airport's IATA code, opens the response stream, parses the response as JSON, and returns its textual `status` property:

```java
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public static String getFlightStatus(String iata) {
    try {
        var uri = URI.create("https://groundstopnow.com/api/status?iata="
                + URLEncoder.encode(iata, StandardCharsets.UTF_8));

        try (var scanner = new Scanner(uri.toURL().openStream(), StandardCharsets.UTF_8)) {
            var response = scanner.nextLine();
            var json = new ObjectMapper().readTree(response);
            var status = json.get("status");

            if (status == null || !status.isTextual()) {
                throw new IllegalStateException(
                        "Response is missing a string 'status' property");
            }
            return status.asText();
        }
    } catch (Exception ex) {
        throw new RuntimeException(ex);
    }
}
```

The JSON field is part of the response body; it is distinct from the HTTP status code. For example, a response containing `"status":"delay"` makes this method return `"delay"`.

The code constructs a `URI` and then calls `toURL()` because this example still uses `URL.openStream()` to read the response. `URLEncoder` encodes the query parameter so special characters in `iata` cannot accidentally change the query structure. UTF-8 is specified both for query encoding and for reading the response, rather than relying on the machine's default charset.

The `Scanner` is closed automatically by try-with-resources. The method currently reads only the first line, which assumes the API returns the JSON on one line. The outer catch converts network, parsing, and validation exceptions into `RuntimeException`. `URI` is a better way to represent and validate a URI than constructing a `URL` directly; for a larger application, Java's `HttpClient` would provide a clearer HTTP request/response API and make status-code handling explicit.

### Reasoning about this boundary

The remote call is an effect: it depends on a network, a server, and external data, so it can fail for reasons outside the method's control. The method has one simple success contract—return a status string—and must decide what to do when that contract cannot be met.

This version chooses to throw. That is a reasonable choice when the caller can decide whether to retry, show an error, or stop. It also keeps the return type honest: a returned `String` is a status, not an error message pretending to be one. The cost is that every caller must account for the exception.

The broad `catch (Exception)` also wraps the validation exception and any runtime exception. This gives failures a common outer type, but can add layers to the cause chain and can make diagnostics less direct. It intentionally does not catch `Error` (for example, `OutOfMemoryError`), which generally should not be treated as an ordinary remote-call failure. The implementation is still blocking, and it does not represent retry, timeout, cancellation, or HTTP-status policy.

## 2. Handle each airport imperatively

The first approach is a loop with a `try`/`catch` for every airport:

```java
for (var iataCode : iataCodes) {
    try {
        var flightStatus = getFlightStatus(iataCode);
        System.out.println("Flight status for " + iataCode + ": " + flightStatus);
    } catch (Exception ex) {
        System.out.println(ex.getMessage());
    }
}
```

This is straightforward, but the error-handling code is mixed into the loop's main work.

### Benefit and limitation

The important benefit is the **recovery scope**: the `try`/`catch` is inside the loop, so one airport's failure is handled and the next airport is still attempted. The decision is visible at the point where the application has enough context to choose a response.

This is often the clearest option for a short batch job. As the body grows, however, repeated `try`/`catch` blocks can obscure the work being performed. If the `try` were moved outside the loop, a failure would instead exit the loop and prevent later airport codes from being processed; the placement is a behavioral choice, not just formatting.

## 3. Use a stream with inline exception handling

A direct stream conversion still needs a `try`/`catch` inside the lambda because `getFlightStatus` wraps failures by throwing:

```java
iataCodes.stream()
        .map(iataCode -> {
            try {
                return getFlightStatus(iataCode);
            } catch (Exception ex) {
                return ex.getMessage();
            }
        })
        .forEach(System.out::println);
```

This keeps the stream pipeline, but it makes the mapping lambda longer and returns a `String` for both successful statuses and errors. The caller cannot distinguish those outcomes by type.

### Why the inline version feels awkward

`Stream.map` accepts a `Function<T, R>`, whose method does not declare checked exceptions. When an operation can fail, the lambda therefore has to catch the exception itself or call a helper that has already converted the failure into a value. Here the catch block is repeated inside the transformation, making the pipeline harder to scan.

More importantly, both branches now have the same type: `String`. A normal status such as `"delay"` and an exception message are indistinguishable to the next stage. A later caller cannot reliably retry only failures, count them, or make a different decision without parsing display text. This technique is acceptable when the only goal is quick console output, but it is a poor boundary for reusable application logic.

## 4. Extract the error handling into a helper

The next step moves the `try`/`catch` to a reusable method:

```java
private static String getFlightStatusSafely(String iataCode) {
    try {
        return getFlightStatus(iataCode);
    } catch (Exception ex) {
        return "Failed to retrieve status for "
                + iataCode + ": " + ex.getMessage();
    }
}
```

The stream can now use a method reference:

```java
iataCodes.stream()
        .map(Simple::getFlightStatusSafely)
        .forEach(System.out::println);
```

This is more readable and centralizes the fallback message. It still represents both success and failure as strings, however, so downstream code must interpret the text to tell them apart.

### What extraction improves—and what it does not

The method reference separates *how one code is handled* from *how the collection is traversed*. It also gives all callers the same message format. This is a useful small refactoring when error text is the intended output.

The helper changes presentation, not the underlying model: it still collapses two outcomes into one `String` type. That may be enough at a user-interface or logging boundary, but it loses information for business logic. For example, the caller cannot tell whether a returned string is a valid status or a failure without relying on a string prefix. Prefer to keep an error typed until the layer that actually needs to display it.

## 5. Represent success and failure as data

`TryRemote<T>` models the outcome explicitly. Its sealed declaration limits implementations to `Success` and `Failure`. `of` runs a `Callable`; it returns a `Success` for a value and a `Failure` if the callable throws an `Exception`. `map` transforms successful values and carries failures forward.

```java
package com.example.exceptionhandling;

import java.util.Objects;
import java.util.concurrent.Callable;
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
```

Important behavior:

- A null `Callable` or mapper is rejected immediately by `Objects.requireNonNull`.
- `of` captures `Exception` subclasses, including runtime exceptions, but does not capture `Error` subclasses.
- If mapping a success throws an exception, `of` captures it as a new `Failure`.
- Mapping a failure does not invoke the mapper; it returns a failure containing the same throwable.

### Why make failure a value?

`TryRemote<T>` is a small **sum type**: a value is either a `Success<T>` containing a `T`, or a `Failure<T>` containing a `Throwable`. The sealed declaration makes the alternatives explicit and lets Java check a pattern `switch` for exhaustiveness. Unlike the earlier `String` fallback, this representation preserves the difference between a real status and an error.

Conceptually, `map` follows this rule:

```text
Success(value) --apply mapper--> Success(mapped value)
                            \--> Failure(mapping exception)
Failure(error) --skip mapper--> Failure(same error)
```

This rule is useful for composing operations: each step can focus on transforming a valid value, while a failure travels forward until a layer chooses how to handle it. A failure is not silently discarded and the mapper is not run on a nonexistent result.

There are tradeoffs in this particular implementation:

- `TryRemote.of` is **eager**: it calls `code.call()` before returning. It captures an exception; it does not schedule work, make it asynchronous, or defer it until subscription.
- It catches `Exception`, not every `Throwable`. That captures checked and runtime exceptions while allowing serious JVM errors to propagate.
- It does not offer `flatMap`, recovery, retry, or cancellation. A mapper that itself returns `TryRemote<R>` would produce a nested result unless a flattening operation were added.
- `getResult()` and `getError()` are partial accessors: one is invalid for each variant and throws. The caller must know the variant before choosing one. The switch later in this guide does that check; a larger API could instead expose `fold`, `ifSuccess`/`ifFailure`, or optional accessors.
- A `Failure` currently accepts a null throwable, even though a failure without a cause is usually not useful. A production implementation should reject null at construction.

## 6. Define the two result variants

`Success<T>` stores the successful value:

```java
package com.example.exceptionhandling;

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
```

`Failure<T>` stores the throwable:

```java
package com.example.exceptionhandling;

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
```

The accessor that does not apply to a variant throws. Callers should first determine whether a result is `Success` or `Failure`, as the stream example below does.

The `T` on both classes is important: it ties a success to its actual result type and permits a failure to stand in for a result of any `T`. For example, `TryRemote<String>` may be either a `Success<String>` or a `Failure<String>`; the latter does not contain a string, but it still represents the outcome of an operation expected to produce one.

The error accessors are intentionally not symmetric values. Asking a success for an error or a failure for a result is a programmer mistake, so the classes throw rather than return `null`. The exact exception type/message is part of the current implementation and should be made consistent with the tests (see the test note below).

## 7. Wrap the operation and process its outcomes in a stream

`tryGetFlightStatus` adapts the existing method to the result type:

```java
public static TryRemote<String> tryGetFlightStatus(String iata) {
    return TryRemote.of(() -> getFlightStatus(iata));
}
```

The active pipeline in `Simple.main` first maps each code to a `TryRemote<String>`. The second `map` uses a Java 21 switch expression to turn either variant into printable text:

```java
iataCodes.stream()
        .map(Simple::tryGetFlightStatus)
        .map(result -> switch (result) {
            case Success<?> data -> data.getResult();
            case Failure<?> error -> error.getError().getMessage();
        })
        .forEach(System.out::println);
```

The `Success` branch yields the status string. The `Failure` branch yields the exception message. Unlike the earlier helper, the intermediate `TryRemote` value keeps success and failure distinct until the pipeline chooses how to display them.

Although this uses a stream pipeline, each API request still blocks while it runs. A reactive implementation would need an asynchronous HTTP client and a reactive type/pipeline; neither is present here.

### Follow the two different `map` calls

These two calls have different owners and roles:

1. `Stream.map(Simple::tryGetFlightStatus)` transforms each airport code into a `TryRemote<String>`. It does not unwrap the result.
2. The following `Stream.map(result -> switch (result) { ... })` inspects that result and converts it to a display `String`.

The `TryRemote.map` method defined earlier is **not** called in this pipeline. It would be used to transform a successful value while keeping the result wrapped, for example:

```java
TryRemote<Integer> statusLength =
        Simple.tryGetFlightStatus("TEB").map(String::length);
```

If `tryGetFlightStatus` produces a failure, `String::length` is skipped and the same failure is returned. If it succeeds, the status text is transformed and the result remains a `TryRemote<Integer>`. This is the key distinction: stream `map` transforms elements in a collection pipeline; `TryRemote.map` transforms only the success branch of one result.

The final switch intentionally turns the typed result into a plain string because `System.out.println` is the presentation boundary. If later stages need to make decisions, keep the value as `TryRemote` for longer and only unwrap it when those decisions are complete.

### Is this reactive?

No. A Java `Stream` describes a sequence of values and, in this code, processes them synchronously. `getFlightStatus` performs blocking network I/O; the next item is not started until the current call returns. Wrapping that call in `TryRemote` changes how its outcome is represented, not how or when the work runs.

Reactive systems add a different set of concerns: asynchronous execution, event or data flow over time, demand/backpressure, and cancellation. A reactive type such as a publisher can represent a result that will arrive later and provide operators for asynchronous composition. Merely using lambdas, `map`, or a custom `Try` type does not provide those properties. If the goal is only clearer synchronous error handling, the current result type may be sufficient; if the goal is scalable non-blocking I/O, the transport and execution model must also change.

## 8. Test the result type

`TryRemoteTest` checks three important cases:

1. A successful `of` result can be mapped to a new value.
2. Mapping a failure preserves its original throwable.
3. An exception thrown by the mapper becomes a failure.

Run the focused tests from the repository root:

```powershell
mvn -pl functional-style-programing -Dtest=TryRemoteTest test
```

### Current implementation/test mismatch

The current `Failure.getResult()` throws `RuntimeException("Invalid invocation")`, while `TryRemoteTest.mapCapturesMapperException` expects `IllegalStateException`. Since `RuntimeException` is not an `IllegalStateException`, that assertion will fail. Align them by changing `Failure.getResult()` to throw `IllegalStateException`, or by changing the test to expect `RuntimeException`. Choosing `IllegalStateException` more clearly describes an attempt to read a value from a failed result.

Tests should cover both the *value* and the *control-flow contract*: a mapper runs for success, does not run for failure, and an exception from the mapper becomes a failure. The current three tests cover mapping success, preserving a failure, and capturing a mapper exception. Once the accessor exception mismatch is corrected, consider adding a test that makes the "mapper is not invoked on failure" rule explicit.

## Choosing an approach

| Approach | Use it when | Main benefit | Main limitation |
| --- | --- | --- | --- |
| Imperative loop with `try`/`catch` | The workflow is small and per-item recovery is important | Control flow and recovery scope are obvious | Repeated handling can clutter larger loops |
| `try`/`catch` inside a stream lambda | The operation is tiny and the result is immediately displayed | Keeps the whole operation in one short pipeline | Lambda becomes noisy; errors and values share a type |
| Extracted safe helper returning `String` | The only required outcome is formatted output | Reuses one error message and simplifies the stream | Loses the typed distinction between success and failure |
| `TryRemote<T>` | Later code needs to preserve, transform, or inspect failure as data | Makes the two outcomes explicit and composes through `map` | This implementation is eager, minimal, and requires careful unwrapping |
| Reactive publisher | Work must be non-blocking or composed asynchronously | Models deferred/asynchronous results and flow control | Requires a reactive runtime and an asynchronous source; not provided by `TryRemote` |

No single row is universally best. Start from the caller's next decision: if it only prints a result, a string may be enough; if it must branch, retry, aggregate, or preserve the cause, retain a typed failure.

## Summary of the progression

1. Fetch and parse a remote response.
2. Catch failures at each loop iteration.
3. Move the loop into a stream, initially handling exceptions inside the lambda.
4. Extract that handling into a reusable helper.
5. Replace string-based success/error signaling with the typed `TryRemote<T>` result.
6. Map successful values while preserving or capturing failures.
7. Decide how to display each outcome at the edge of the stream pipeline.

## Further reading

For complementary conceptual context, see [Exception Handling in Functional and Reactive Programming by Venkat Subramaniam](https://www.youtube.com/watch?v=1qdANLdLddk). This guide uses the package's code to build its own step-by-step explanation rather than reproducing the video's transcript.
