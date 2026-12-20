# Strategy Pattern in Java 21 (with JUnit 5 Tests)

The **Strategy Pattern** defines interchangeable behaviors behind a common interface. A **context** holds a strategy and delegates work to it, rather than using a large `if/else` chain.

This guide uses **Java 21, Maven, and JUnit Jupiter (JUnit 5)**. The examples test observable behavior rather than implementation details. No Mockito dependency is required.

## 1. Problem and design

A growing chain of payment choices is hard to extend:

```java
if (paymentType.equals("CREDIT_CARD")) {
    // credit card logic
} else if (paymentType.equals("PAYPAL")) {
    // PayPal logic
} else if (paymentType.equals("UPI")) {
    // UPI logic
}
```

Strategy separates *which behavior is chosen* from *how it works*:

```text
Client --> ShoppingCart (Context) --> PaymentStrategy (Strategy)
                                           ^    ^    ^
                                           |    |    |
                                      Credit  PayPal  Upi
                                      Card
```

## 2. Maven layout

Use these paths inside a **single Maven module** in your Java 21 playground:

```text
src/
  main/java/com/example/strategy/
    PaymentStrategy.java
    CreditCardPayment.java
    PayPalPayment.java
    UpiPayment.java
    ShoppingCart.java
    ValidationService.java
  test/java/com/example/strategy/
    PaymentStrategyTest.java
    LambdaStrategyTest.java
    ComparatorStrategyTest.java
    ValidationStrategyTest.java
```

For an existing Maven POM, add only the missing properties, dependency, and plugin. **Do not replace unrelated configuration.**

```xml
<properties>
    <maven.compiler.release>21</maven.compiler.release>
</properties>

<dependencies>
    <!-- Merge this into your existing dependencies section. -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.13.1</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <!-- Merge this into your existing build/plugins section. -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.5.3</version>
        </plugin>
    </plugins>
</build>
```

The XML above contains **POM fragments**, not a standalone `pom.xml`. Keep only one `<dependencies>` and one `<build>` element in the final POM. If your parent POM already manages these versions, you can use its managed versions.

## 3. Class-based payment strategies

### `src/main/java/com/example/strategy/PaymentStrategy.java`

```java
package com.example.strategy;

@FunctionalInterface
public interface PaymentStrategy {
    void pay(double amount);
}
```

### `src/main/java/com/example/strategy/CreditCardPayment.java`

```java
package com.example.strategy;

public final class CreditCardPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using Credit Card");
    }
}
```

### `src/main/java/com/example/strategy/PayPalPayment.java`

```java
package com.example.strategy;

public final class PayPalPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using PayPal");
    }
}
```

### `src/main/java/com/example/strategy/UpiPayment.java`

```java
package com.example.strategy;

public final class UpiPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using UPI");
    }
}
```

### `src/main/java/com/example/strategy/ShoppingCart.java`

```java
package com.example.strategy;

import java.util.Objects;

public final class ShoppingCart {
    private PaymentStrategy paymentStrategy;

    public ShoppingCart(PaymentStrategy paymentStrategy) {
        setPaymentStrategy(paymentStrategy);
    }

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy);
    }

    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }
}
```

A client can choose a strategy at creation and change it at runtime:

```java
ShoppingCart cart = new ShoppingCart(new CreditCardPayment());
cart.checkout(100);
cart.setPaymentStrategy(new PayPalPayment());
cart.checkout(200);
cart.setPaymentStrategy(new UpiPayment());
cart.checkout(300);
```

Expected console output:

```text
Paid $100.0 using Credit Card
Paid $200.0 using PayPal
Paid $300.0 using UPI
```

### JUnit tests for class strategies

**`src/test/java/com/example/strategy/PaymentStrategyTest.java`**

```java
package com.example.strategy;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentStrategyTest {

    @Test
    void eachConcreteStrategyPrintsItsPaymentMethod() {
        List<PaymentStrategy> strategies = List.of(
                new CreditCardPayment(), new PayPalPayment(), new UpiPayment());
        List<String> expected = List.of(
                "Paid $100.0 using Credit Card",
                "Paid $100.0 using PayPal",
                "Paid $100.0 using UPI");

        for (int i = 0; i < strategies.size(); i++) {
            PaymentStrategy strategy = strategies.get(i);
            assertEquals(expected.get(i), captureOutput(() -> strategy.pay(100)));
        }
    }

    @Test
    void cartDelegatesToTheSelectedStrategy() {
        var paidAmounts = new java.util.ArrayList<Double>();
        PaymentStrategy recordingStrategy = paidAmounts::add;
        ShoppingCart cart = new ShoppingCart(recordingStrategy);

        cart.checkout(10);
        cart.checkout(20);

        assertEquals(List.of(10.0, 20.0), paidAmounts);
    }

    @Test
    void cartCanSwapStrategiesAtRuntime() {
        var first = new java.util.ArrayList<Double>();
        var second = new java.util.ArrayList<Double>();
        ShoppingCart cart = new ShoppingCart(first::add);

        cart.checkout(10);
        cart.setPaymentStrategy(second::add);
        cart.checkout(20);

        assertEquals(List.of(10.0), first);
        assertEquals(List.of(20.0), second);
    }

    @Test
    void cartRejectsNullStrategies() {
        assertThrows(NullPointerException.class, () -> new ShoppingCart(null));
        ShoppingCart cart = new ShoppingCart(amount -> {});
        assertThrows(NullPointerException.class, () -> cart.setPaymentStrategy(null));
    }

    private static String captureOutput(Runnable action) {
        // System.out is global state: don't run this helper concurrently with
        // other tests that redirect System.out.
        PrintStream original = System.out;
        var buffer = new ByteArrayOutputStream();
        try (var replacement = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            try {
                System.setOut(replacement);
                action.run();
            } finally {
                System.setOut(original);
            }
        }
        return buffer.toString(StandardCharsets.UTF_8).strip();
    }
}
```

**What these tests verify:** concrete strategy output, delegation, runtime switching, and rejection of a null strategy. The simple `System.out` capture is intentionally limited to this teaching example; production code should inject a collaborator instead of testing console output where possible.

> **Money note:** `double` matches the introductory example. For production payments, prefer `BigDecimal` and an explicit currency/rounding policy. This sample deliberately does not represent a real payment integration.

## 4. Lambda-based Strategy

The same `PaymentStrategy` interface is a functional interface, so you can replace small classes with lambdas:

```java
PaymentStrategy creditCard = amount ->
        System.out.println("Paid $" + amount + " using Credit Card");
PaymentStrategy payPal = amount ->
        System.out.println("Paid $" + amount + " using PayPal");

ShoppingCart cart = new ShoppingCart(creditCard);
cart.checkout(100);
cart.setPaymentStrategy(payPal);
cart.checkout(200);
```

### Lambda strategy tests

**`src/test/java/com/example/strategy/LambdaStrategyTest.java`**

```java
package com.example.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LambdaStrategyTest {

    @Test
    void lambdaStrategyReceivesCheckoutAmount() {
        List<Double> calls = new ArrayList<>();
        ShoppingCart cart = new ShoppingCart(calls::add);

        cart.checkout(42.5);

        assertEquals(List.of(42.5), calls);
    }

    @Test
    void switchingLambdaChangesBehavior() {
        List<String> calls = new ArrayList<>();
        PaymentStrategy first = amount -> calls.add("first:" + amount);
        PaymentStrategy second = amount -> calls.add("second:" + amount);
        ShoppingCart cart = new ShoppingCart(first);

        cart.checkout(5);
        cart.setPaymentStrategy(second);
        cart.checkout(6);

        assertEquals(List.of("first:5.0", "second:6.0"), calls);
    }
}
```

These tests prove that lambdas are interchangeable strategy implementations, not just standalone functions.

## 5. `Comparator`: Strategy from the JDK

A comparator controls **how** elements are sorted. `Stream.sorted` and `List.sort` depend on the comparator interface, not on a hardcoded comparison rule.

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

List<String> names = List.of("John", "Bob", "Alexander");
Comparator<String> byLength = Comparator.comparingInt(String::length);
Comparator<String> alphabetical = Comparator.naturalOrder();

System.out.println(names.stream().sorted(byLength).toList());
System.out.println(names.stream().sorted(alphabetical).toList());

List<String> mutableNames = new ArrayList<>(names);
mutableNames.sort(byLength);
```

### Comparator tests

**`src/test/java/com/example/strategy/ComparatorStrategyTest.java`**

```java
package com.example.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class ComparatorStrategyTest {

    private final List<String> names = List.of("John", "Bob", "Alexander");

    @Test
    void sortsByLengthUsingComparatorStrategy() {
        var byLength = Comparator.comparingInt(String::length);
        assertEquals(List.of("Bob", "John", "Alexander"),
                names.stream().sorted(byLength).toList());
    }

    @Test
    void sortsAlphabeticallyUsingDifferentStrategy() {
        assertEquals(List.of("Alexander", "Bob", "John"),
                names.stream().sorted(Comparator.naturalOrder()).toList());
    }

    @Test
    void mutableCopyCanBeSortedInPlaceWithoutChangingSource() {
        var mutableNames = new ArrayList<>(names);
        mutableNames.sort(Comparator.comparingInt(String::length));

        assertEquals(List.of("Bob", "John", "Alexander"), mutableNames);
        assertEquals(List.of("John", "Bob", "Alexander"), names);
    }

    @Test
    void listOfCannotBeSortedInPlace() {
        assertThrows(UnsupportedOperationException.class,
                () -> names.sort(Comparator.naturalOrder()));
    }
}
```

The last test highlights a Java collection detail: `List.of(...)` is unmodifiable. Use a mutable copy to sort in place, or sort a stream without modifying its source.

## 6. `Predicate`: validation as a Strategy

### `src/main/java/com/example/strategy/ValidationService.java`

```java
package com.example.strategy;

import java.util.Objects;
import java.util.function.Predicate;

public final class ValidationService {
    public boolean isValid(String value, Predicate<String> strategy) {
        Objects.requireNonNull(strategy);
        return strategy.test(value);
    }
}
```

Example use:

```java
ValidationService validator = new ValidationService();
System.out.println(validator.isValid("hello", value -> !value.isBlank()));
System.out.println(validator.isValid("hello", value -> value.length() >= 8));
// true
// false
```

### Predicate strategy tests

**`src/test/java/com/example/strategy/ValidationStrategyTest.java`**

```java
package com.example.strategy;

import static org.junit.jupiter.api.Assertions.*;

import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class ValidationStrategyTest {

    private final ValidationService validator = new ValidationService();
    private final Predicate<String> notBlank = value -> !value.isBlank();
    private final Predicate<String> atLeastEight = value -> value.length() >= 8;

    @Test
    void notBlankStrategyAcceptsTextAndRejectsWhitespace() {
        assertTrue(validator.isValid("hello", notBlank));
        assertFalse(validator.isValid("   ", notBlank));
    }

    @Test
    void lengthStrategyChecksMinimumLength() {
        assertFalse(validator.isValid("hello", atLeastEight));
        assertTrue(validator.isValid("abcdefgh", atLeastEight));
    }

    @Test
    void predicatesCanBeComposed() {
        Predicate<String> combined = notBlank.and(atLeastEight);
        assertTrue(validator.isValid("password", combined));
        assertFalse(validator.isValid("short", combined));
    }

    @Test
    void nullStrategyIsRejected() {
        assertThrows(NullPointerException.class,
                () -> validator.isValid("hello", null));
    }
}
```

`Predicate<T>`, `Function<T,R>`, `Consumer<T>`, and `Supplier<T>` can all be used to express small, interchangeable behaviors when their signatures fit your use case.

## 7. Run the tests on Windows

From **PowerShell**, change into the **Maven module directory containing `pom.xml`**, then run:

```powershell
java -version
mvn -version
mvn clean test
```

To run a single test class:

```powershell
mvn -Dtest=PaymentStrategyTest test
```

Ensure `java -version` and the Java version shown by `mvn -version` point to the intended JDK 21 toolchain. The tests **have not been executed here**; the commands above are how to verify them in your project.

## 8. What to remember

| Role | This guide |
|---|---|
| Strategy | `PaymentStrategy`, `Comparator<String>`, or `Predicate<String>` |
| Concrete strategy | A payment class, lambda, or comparator implementation |
| Context | `ShoppingCart`, a sorting operation, or `ValidationService` |
| Client | Code that supplies or changes the strategy |

**Advantages:** easy replacement, focused tests, composition over inheritance, and reduced branching. **Tradeoffs:** additional classes/interfaces, indirection, and the need to select a strategy somewhere in the application.

**Key takeaway:** Strategy makes the behavior configurable while keeping the context independent of the particular algorithm. In Java 21, class implementations and lambdas are both useful ways to express that design.

## References

- [JUnit 5 User Guide](https://docs.junit.org/5.13.1/user-guide/)
- [Java 21 `Comparator` API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html)
