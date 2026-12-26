# Java Lambda Expressions: Basics Wrap-Up

> Study notes based on the **Wrapup of Lambda Basics** section (34:57–40:04) of the [Java Functional Programming Tutorial](https://www.youtube.com/watch?v=VCnQ4m_1dYs). Examples and best practices are expanded for Java 21.

## 1. What is a lambda expression?

A **lambda expression** is an anonymous (unnamed) function. Unlike a traditional Java method, it does not declare a method name.

A lambda can:

- Accept zero or more arguments.
- Execute an expression or a block of statements.
- Return a value or have a `void` result.
- Be assigned to a functional-interface reference.
- Be passed as an argument to another method.
- Be returned from a method.

Lambdas were introduced in Java 8 and are available in Java 21.

## 2. Basic lambda syntax

```java
(parameters) -> expression
```

Or:

```java
(parameters) -> {
    statements;
}
```

Examples:

```java
(int a, int b) -> a + b
(a, b) -> a + b
n -> n * 2
() -> System.out.println("Hello")
```

**Key rules:**

- `->` separates the parameter list from the body.
- The compiler can often infer parameter types.
- Parentheses around parameters may be omitted for exactly one implicitly typed parameter.
- A single expression can implicitly return its value.
- A block that returns a value needs an explicit `return` statement.

## 3. Lambdas have return types

Like methods, lambdas have a return type or `void`, determined by their target functional interface.

**Implicit return:**

```java
(a, b) -> a * b
```

**Explicit return:**

```java
(a, b) -> {
    return a * b;
}
```

Both forms compute the same result. Prefer the simpler expression form when practical.

## 4. Lambdas and functional interfaces

A lambda needs a **functional interface** as its target type. A functional interface has exactly **one abstract method** (ignoring methods corresponding to public methods of `Object`).

```java
@FunctionalInterface
interface BinaryIntOp {
    int compute(int a, int b);
}
```

The abstract method defines the parameter and return types. The lambda supplies its behavior.

## 5. Assigning lambdas to references

```java
BinaryIntOp add = (a, b) -> a + b;
BinaryIntOp multiply = (a, b) -> a * b;
BinaryIntOp subtract = (a, b) -> a - b;

int result = add.compute(10, 20);
System.out.println(result); // 30
```

The **reference** (`add`) has a name, but the lambda expression remains anonymous.

## 6. Passing lambdas as arguments

```java
static int apply(BinaryIntOp operation, int a, int b) {
    return operation.compute(a, b);
}
```

Pass a previously assigned reference:

```java
BinaryIntOp add = (a, b) -> a + b;
int result = apply(add, 10, 20);
```

Or pass a lambda directly:

```java
int result = apply((a, b) -> a * b, 10, 20);
```

The caller chooses the behavior without changing `apply()`.

## 7. Higher-order functions

A **higher-order function** accepts another function as an argument or returns a function. In Java, functional-interface types enable both patterns.

The `apply(BinaryIntOp operation, int a, int b)` method above is higher-order because it accepts an operation and invokes its `compute()` method.

## 8. Functional-interface types

Java provides reusable interfaces in `java.util.function`, including:

- `Predicate<T>`: takes `T`, returns `boolean`.
- `Function<T, R>`: takes `T`, returns `R`.
- `Consumer<T>`: takes `T`, returns `void`.
- `Supplier<T>`: takes no arguments, returns `T`.
- `BinaryOperator<T>`: takes two `T` values, returns `T`.

You can also define your own, such as `BinaryIntOp`.

`@FunctionalInterface` is optional but recommended: it documents intent and makes the compiler check the single-abstract-method rule.

## 9. Rules for functional interfaces

A functional interface may contain **default, static, and private methods** in addition to its single abstract method.

```java
@FunctionalInterface
interface BinaryIntOp {
    int compute(int a, int b);

    default void display() {
        System.out.println("Binary operation");
    }

    static void info() {
        System.out.println("Functional interface");
    }
}
```

Adding a second independent abstract method would invalidate its functional-interface status.

## 10. Existing interfaces can be functional

`Runnable` is a functional interface because it declares one abstract method, `void run()`.

```java
Runnable task = () -> System.out.println("Running task");
task.run();
```

An interface need not carry the `@FunctionalInterface` annotation to qualify.

## 11. Why use lambdas?

Lambdas help:

- Reduce anonymous-class boilerplate.
- Pass behavior into methods.
- Implement callbacks and event handlers.
- Supply comparison rules for sorting.
- Express operations in stream pipelines.

For example, descending sorting:

```java
import java.util.ArrayList;
import java.util.List;

List<Integer> numbers = new ArrayList<>(List.of(5, 2, 8, 1));
numbers.sort((a, b) -> Integer.compare(b, a));
System.out.println(numbers); // [8, 5, 2, 1]
```

## 12. Best practices

1. Keep lambda bodies short and clear.
2. Prefer expression bodies for simple operations.
3. Use meaningful parameter names.
4. Prefer built-in functional interfaces when they fit.
5. Annotate custom functional interfaces with `@FunctionalInterface`.
6. Use method references where they improve readability.
7. Avoid unnecessary side effects, especially in parallel stream operations.

## Final summary

A **lambda expression** is an anonymous function used to provide the behavior of a functional interface's single abstract method. It can accept arguments, return a result, be assigned to a reference, and be passed to or returned from methods.

| Concept | Role |
|---|---|
| Functional interface | Defines the contract and target type |
| Lambda expression | Supplies the implementation |
| Functional-interface reference | Provides access to the behavior |
| Higher-order function | Accepts or returns functional behavior |

**Key takeaway:** Lambdas make Java code more concise and flexible, particularly when passing behavior into reusable methods and stream operations.

---

*Source: [Java Functional Programming Tutorial, “Wrapup of Lambda Basics,” 34:57–40:04](https://www.youtube.com/watch?v=VCnQ4m_1dYs&t=2097s). This is a rewritten study summary, not a verbatim transcript.*
