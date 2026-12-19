# Strategy Pattern in Java

The **Strategy Pattern** is a behavioral design pattern that lets you define a family of algorithms, encapsulate each one in a separate class, and make them interchangeable at runtime.

Instead of writing many `if-else` or `switch` statements, you delegate behavior to a strategy object.

### Problem Example

Suppose you're building a payment system:

```java
if(paymentType.equals("CREDIT_CARD")) {
    // Process credit card payment
} else if(paymentType.equals("PAYPAL")) {
    // Process PayPal payment
} else if(paymentType.equals("UPI")) {
    // Process UPI payment
}
```

As new payment methods are added, the code becomes harder to maintain.

The Strategy Pattern solves this by moving each payment algorithm into its own class.

---

## UML Structure

```text
           Strategy
              ↑
              |
   -----------------------
   |          |          |
CreditCard  PayPal      UPI
 Strategy   Strategy   Strategy

              ↑
              |
          Context
         (ShoppingCart)
```

---

## Step 1: Define the Strategy Interface

```java
public interface PaymentStrategy {
    void pay(double amount);
}
```

---

## Step 2: Create Concrete Strategies

### Credit Card Payment

```java
public class CreditCardPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using Credit Card");
    }
}
```

### PayPal Payment

```java
public class PayPalPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using PayPal");
    }
}
```

### UPI Payment

```java
public class UpiPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " using UPI");
    }
}
```

---

## Step 3: Create the Context

The context uses a strategy but doesn't know its implementation details.

```java
public class ShoppingCart {

    private PaymentStrategy paymentStrategy;

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }
}
```

---

## Step 4: Use the Strategies

```java
public class Main {

    public static void main(String[] args) {

        ShoppingCart cart = new ShoppingCart();

        cart.setPaymentStrategy(new CreditCardPayment());
        cart.checkout(100);

        cart.setPaymentStrategy(new PayPalPayment());
        cart.checkout(200);

        cart.setPaymentStrategy(new UpiPayment());
        cart.checkout(300);
    }
}
```

### Output

```text
Paid $100.0 using Credit Card
Paid $200.0 using PayPal
Paid $300.0 using UPI
```

---

## Modern Java Example Using Lambdas

Because strategies are often single-method interfaces, Java 8+ lets us use lambdas.

### Functional Strategy

```java
@FunctionalInterface
public interface PaymentStrategy {
    void pay(double amount);
}
```

### Client Code

```java
public class Main {

    public static void main(String[] args) {

        PaymentStrategy creditCard =
                amount -> System.out.println("Paid $" + amount + " using Credit Card");

        PaymentStrategy paypal =
                amount -> System.out.println("Paid $" + amount + " using PayPal");

        PaymentStrategy upi =
                amount -> System.out.println("Paid $" + amount + " using UPI");

        creditCard.pay(100);
        paypal.pay(200);
        upi.pay(300);
    }
}
```

This is exactly the idea that Venkat Subramaniam often highlights: **lambdas make Strategy Pattern much simpler because the strategy becomes just a function.**

---

## Real-World Java Examples

The Strategy Pattern appears throughout the JDK:

### Comparator

```java
List<String> names = List.of("John", "Bob", "Alexander");

names.stream()
     .sorted(Comparator.comparing(String::length))
     .forEach(System.out::println);
```

Here, `Comparator` is the strategy.

Different sorting behaviors:

```java
Comparator<String> byLength =
        Comparator.comparing(String::length);

Comparator<String> alphabetical =
        Comparator.naturalOrder();
```

The sorting algorithm remains the same; only the comparison strategy changes.

---

### Collections.sort()

```java
Collections.sort(list, comparator);
```

The sorting algorithm is fixed, but the comparison logic is supplied as a strategy.

---

## Benefits

✅ Eliminates large `if-else` chains

✅ Follows Open/Closed Principle (add new strategies without modifying existing code)

✅ Promotes composition over inheritance

✅ Makes algorithms interchangeable at runtime

✅ Works beautifully with Java lambdas and functional interfaces

---

### Key Idea

**Context** = the object that needs a behavior.

**Strategy** = the behavior/algorithm.

**Concrete Strategy** = different implementations of that behavior.

With Java 8+, the Strategy Pattern often turns into simply passing a lambda:

```java
public void process(Predicate<String> validationStrategy) {
    // use strategy
}
```

In modern Java, interfaces like `Comparator`, `Predicate`, `Function`, `Consumer`, and `Supplier` are all common examples of the Strategy Pattern implemented through functional interfaces and lambda expressions.
