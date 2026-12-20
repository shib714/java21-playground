# Checked vs. Unchecked Exceptions in Java 21

Shib, in Java 21, the recommended approach is to **choose checked or unchecked exceptions based on whether the caller is expected to handle the failure**, rather than simply choosing whichever requires less code.

A useful guideline from *Effective Java* is:

- **Checked exceptions:** For conditions from which the caller can reasonably recover.
- **Unchecked exceptions:** For programming errors, invalid arguments, or failures that callers are not normally expected to recover from.

Source: [Understanding Checked vs Unchecked Exceptions in Java](https://www.javathinking.com/blog/understanding-checked-vs-unchecked-exceptions-in-java/)

Let's look at practical examples based on your Java 21 playground.

## 1. Checked exceptions

Use checked exceptions when you want the caller to explicitly handle or propagate a possible failure.

### Example

```java
public String getFlightStatus(String iataCode) throws IOException {

    if (iataCode == null || iataCode.isBlank()) {
        throw new IOException("Airport code is missing");
    }

    return "Flight status for " + iataCode;
}
```

The caller must either catch or declare the exception.

```java
try {
    String status = getFlightStatus("JFK");
    System.out.println(status);

} catch (IOException ex) {
    System.err.println(ex.getMessage());
}
```

**Important:** Although this example compiles, `IllegalArgumentException` would be more appropriate for a missing airport code. `IOException` should describe an actual input/output failure.

### When to use checked exceptions

Examples include:

- File reading failures
- Network communication failures
- Database operations that expose `SQLException`
- Recoverable business conditions that callers are required to consider

---

## 2. Unchecked exceptions

Unchecked exceptions extend `RuntimeException`.

They do not require a `throws` declaration.

### Example

```java
public String getFlightStatus(String iataCode) {

    if (iataCode == null || iataCode.isBlank()) {
        throw new IllegalArgumentException(
            "Airport code cannot be null or blank"
        );
    }

    return "Flight status for " + iataCode;
}
```

The caller can invoke the method without explicitly catching the exception.

```java
String status = getFlightStatus("JFK");
System.out.println(status);
```

If an exception occurs, it propagates until something handles it.

### When to use unchecked exceptions

Examples include:

- `IllegalArgumentException`: Invalid method arguments
- `IllegalStateException`: Invalid object state
- `UnsupportedOperationException`: Unsupported operation
- Custom runtime exceptions representing application failures

---

## 3. What about custom exceptions?

This is where exception design becomes particularly interesting.

Suppose you're developing an application that retrieves airport status information.

You might define a custom unchecked exception.

```java
public class FlightStatusException extends RuntimeException {

    public FlightStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

Then use it inside your service:

```java
public String getFlightStatus(String iataCode) {

    try {
        return fetchFlightStatus(iataCode);

    } catch (IOException ex) {
        throw new FlightStatusException(
            "Unable to retrieve status for " + iataCode,
            ex
        );
    }
}
```

Here, `fetchFlightStatus()` represents an existing method that performs the HTTP call and declares `IOException`.

Notice that we preserve the original exception using:

```java
super(message, cause);
```

This is important because it retains the underlying cause for troubleshooting.

Source: [Exception Best Practices: Patterns and Anti-Patterns in Java](https://geekworkbench.com/blog/technical/java-exception-best-practices/)

---

## 4. Should you always convert checked exceptions to unchecked?

**No. This is an important distinction.**

Consider these methods:

### Option A: Propagate the checked exception

```java
public String getFlightStatus(String code)
        throws IOException, InterruptedException {

    HttpResponse<String> response =
        client.send(request, HttpResponse.BodyHandlers.ofString());

    return response.body();
}
```

This makes the possible failures explicit to callers.

### Option B: Convert to an unchecked exception

```java
public String getFlightStatus(String code) {

    try {
        HttpResponse<String> response =
            client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();

    } catch (IOException ex) {
        throw new FlightStatusException(
            "HTTP request failed for " + code, ex
        );

    } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();

        throw new FlightStatusException(
            "HTTP request interrupted for " + code, ex
        );
    }
}
```

The examples assume `client` and `request` are already initialized.

Notice this line:

```java
Thread.currentThread().interrupt();
```

It restores the thread's interrupted status before propagating the exception.

This is particularly important when working with `HttpClient.send()`, which declares `IOException` and `InterruptedException`.

Source: [Oracle Java HttpClient documentation](https://docs.oracle.com/en/java/javase/19/docs/api/java.net.http/java/net/http/HttpClient.html)

---

## 5. What I recommend for your Java 21 playground

Because you're experimenting with streams, method references, and exception handling, consider the following:

| Scenario | Recommendation |
|---|---|
| Invalid method argument | `IllegalArgumentException` |
| Invalid object state | `IllegalStateException` |
| File or network failure | Propagate `IOException` when appropriate |
| Application-specific failure | Custom exception |
| Caller must explicitly handle failure | Checked exception |
| Caller isn't expected to handle failure | Unchecked exception |
| Wrapping an exception | Always preserve the cause |

### Example with your Stream API

You could define:

```java
private static String getFlightStatusSafely(String iataCode) {

    try {
        return getFlightStatus(iataCode);

    } catch (FlightStatusException ex) {
        return "Failed: " + ex.getMessage();
    }
}
```

Then:

```java
iataCodes.stream()
    .map(FlightService::getFlightStatusSafely)
    .forEach(System.out::println);
```

This allows individual airport failures to be handled without terminating the entire stream.

---

## 6. My preferred exception-handling principles

For modern Java development, I'd follow these six practices:

1. **Use specific exception types.** Avoid declaring `throws Exception` unless there is a compelling reason.
2. **Don't catch exceptions unnecessarily.** Let them propagate when the current method cannot meaningfully handle them.
3. **Preserve original causes.** Pass the original exception when wrapping it.
4. **Don't use exceptions for normal control flow.** Use ordinary return values when a condition is expected.
5. **Don't wrap everything in `RuntimeException`.** Choose a meaningful exception type.
6. **Handle exceptions at the appropriate boundary.** This may be the service caller, REST controller, or application entry point.

These practices help keep error handling meaningful and maintainable.

Source: [Exception Best Practices: Patterns and Anti-Patterns in Java](https://geekworkbench.com/blog/technical/java-exception-best-practices/)

---

## One more thing worth exploring

Since you're learning functional programming in Java 21, there's an interesting design question:

**Should a method throw an exception at all, or should it return an object representing either success or failure?**

For example:

```java
sealed interface Result<T> {

    record Success<T>(T value) implements Result<T> {}

    record Failure<T>(String message) implements Result<T> {}
}
```

With Java 21 records, sealed interfaces, and pattern matching, you can represent expected failures explicitly without relying on exceptions.

**My recommendation:** For your playground, learn both approaches. Use exceptions for exceptional failures and consider `Result<T>` when failure is an expected outcome that callers need to inspect.
