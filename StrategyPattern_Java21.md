# Strategy Pattern in Java 21

The **Strategy Pattern** is a behavioral design pattern that defines a family of algorithms, encapsulates each one, and makes them interchangeable. A **context** delegates a task to a **strategy** instead of implementing every variation itself.

All examples below use **standard Java 21** APIs and syntax. No preview features or third-party dependencies are required.

## The problem: conditional payment logic

Without a strategy, a payment method might contain growing conditional logic:

```java
if (paymentType.equals("CREDIT_CARD")) {
    // Credit-card processing
} else if (paymentType.equals("PAYPAL")) {
    // PayPal processing
} else if (paymentType.equals("UPI")) {
    // UPI processing
}
```

Adding a payment type requires changing this block. With Strategy, each payment behavior implements a common interface, while the shopping cart uses whichever implementation it receives.

## Structure

```text
ShoppingCart (Context)
    |
    | uses
    v
PaymentStrategy (Interface)
    ^             ^             ^
    |             |             |
CreditCard     PayPal         Upi
Payment        Payment        Payment
```

## Example 1: Strategy using classes

The following is a **complete, runnable Java 21 example**. Save it as `Main.java`. To keep the demonstration in one file, only `Main` is `public`; in a larger Maven project, you can move the other types into their own files.

```java
import java.util.Objects;

@FunctionalInterface
interface PaymentStrategy {
    void pay(double amount);
}

final class CreditCardPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using Credit Card");
    }
}

final class PayPalPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using PayPal");
    }
}

final class UpiPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using UPI");
    }
}

final class ShoppingCart {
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

public class Main {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart(new CreditCardPayment());
        cart.checkout(100);

        cart.setPaymentStrategy(new PayPalPayment());
        cart.checkout(200);

        cart.setPaymentStrategy(new UpiPayment());
        cart.checkout(300);
    }
}
```

**Output**

```text
Paid $100.0 using Credit Card
Paid $200.0 using PayPal
Paid $300.0 using UPI
```

### How it works

1. **Strategy:** `PaymentStrategy` defines the operation `pay`.
2. **Concrete strategies:** `CreditCardPayment`, `PayPalPayment`, and `UpiPayment` implement different behaviors.
3. **Context:** `ShoppingCart` delegates checkout to the selected `PaymentStrategy`.
4. **Client:** `Main` supplies and replaces the strategy at runtime.

> **Production note:** `double` is used only to keep the pattern easy to see. For real monetary values, prefer `BigDecimal` (with an appropriate currency and rounding policy). Real payment systems also need validation, error handling, and secure integrations.

## Example 2: Modern Strategy with lambdas

Because `PaymentStrategy` has exactly one abstract method, it is a **functional interface**. In Java 21, a lambda can implement it without creating a separate class.

This next example is independent of Example 1. Save it in its own `Main.java` (or use a separate package).

```java
import java.util.Objects;

@FunctionalInterface
interface PaymentStrategy {
    void pay(double amount);
}

final class ShoppingCart {
    private PaymentStrategy paymentStrategy;

    public ShoppingCart(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy);
    }

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy);
    }

    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }
}

public class Main {
    public static void main(String[] args) {
        PaymentStrategy creditCard = amount ->
                System.out.println("Paid $" + amount + " using Credit Card");

        PaymentStrategy payPal = amount ->
                System.out.println("Paid $" + amount + " using PayPal");

        PaymentStrategy upi = amount ->
                System.out.println("Paid $" + amount + " using UPI");

        ShoppingCart cart = new ShoppingCart(creditCard);
        cart.checkout(100);

        cart.setPaymentStrategy(payPal);
        cart.checkout(200);

        cart.setPaymentStrategy(upi);
        cart.checkout(300);
    }
}
```

The output is the same as Example 1. The **Strategy Pattern hasn't changed**: the context still depends on an interface, but lambdas make simple strategies much shorter.

## Example 3: Strategy in the Java 21 standard library

`Comparator<T>` is a familiar **functional-interface strategy**: a sorting operation accepts different comparison rules.

This is a complete `Main.java`:

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<String> names = List.of("John", "Bob", "Alexander");

        Comparator<String> byLength =
                Comparator.comparingInt(String::length);

        Comparator<String> alphabetical =
                Comparator.naturalOrder();

        System.out.println(names.stream().sorted(byLength).toList());
        System.out.println(names.stream().sorted(alphabetical).toList());

        // In-place sorting requires a mutable list:
        List<String> mutableNames = new ArrayList<>(names);
        mutableNames.sort(byLength);
        System.out.println(mutableNames);
    }
}
```

**Output**

```text
[Bob, John, Alexander]
[Alexander, Bob, John]
[Bob, John, Alexander]
```

### Why this is Strategy

- **Context:** `Stream.sorted(...)` or `List.sort(...)` performs the sort.
- **Strategy:** `Comparator<String>` decides how two values are ordered.
- **Concrete strategies:** `byLength` and `alphabetical` supply interchangeable rules.
- **Java 21 detail:** `List.of(...)` creates an unmodifiable list, so sort a mutable copy if you want to reorder a list in place. `stream().sorted(...).toList()` does not modify the source list.

You may also see the older sorting API:

```java
// For a mutable list named mutableNames:
java.util.Collections.sort(mutableNames, byLength);
```

It accepts the same comparator strategy.

## Example 4: Passing a strategy directly with `Predicate`

Java's built-in functional interfaces can represent strategies directly. For example, a `Predicate<String>` can supply a validation rule:

```java
import java.util.function.Predicate;

public class Main {
    static boolean isValid(String value, Predicate<String> validationStrategy) {
        return validationStrategy.test(value);
    }

    public static void main(String[] args) {
        Predicate<String> notBlank = value -> !value.isBlank();
        Predicate<String> atLeastEightChars = value -> value.length() >= 8;

        System.out.println(isValid("hello", notBlank));
        System.out.println(isValid("hello", atLeastEightChars));
    }
}
```

**Output**

```text
true
false
```

Other useful built-in functional interfaces include `Function<T, R>`, `Consumer<T>`, and `Supplier<T>`, depending on the behavior being varied.

## Benefits and tradeoffs

**Benefits**

- Replaces complex conditional branches with interchangeable behaviors.
- Encourages composition rather than subclassing the context.
- Makes strategies easy to unit test independently.
- Lets callers change behavior at runtime.
- Fits naturally with lambdas and method references in Java 21.

**Tradeoffs**

- A class per strategy can be excessive for trivial behaviors; lambdas may be clearer.
- Some part of the application still needs to decide *which* strategy to select.
- Don't use the pattern when there's only one behavior and no realistic reason to vary it.

## Run the examples with Java 21

From **PowerShell** in the folder containing your chosen `Main.java`:

```powershell
java -version
javac --release 21 Main.java
java Main
```

Each example that declares `public class Main` is standalone. Run them **one at a time**, in separate directories, or rename their classes before combining them into one project.

## Key takeaway

> **The Strategy Pattern separates what an object does from how a particular behavior is implemented.**

In Java 21, use classes when strategies have meaningful state or complexity, and consider lambdas or method references when the strategy is a small function.

## References

- [Java SE 21 `Comparator` API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html)
- [Java SE 21 API documentation](https://docs.oracle.com/en/java/javase/21/docs/api/)
