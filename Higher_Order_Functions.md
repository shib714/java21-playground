# Functional Programming in Java
## Lesson 2: Higher-Order Functions

This lesson builds on the functional interface and lambda examples from [Lesson 1](./Functional_Interfaces_and_Lambdas_Lession1.md). It focuses on the `apply` method in [`LambdaAsArgument.java`](./functional-style-programing/src/main/java/com/example/lesson1/LambdaAsArgument.java) and explains how passing behavior as an argument makes a method higher-order.

## 1. Starting point: a function-shaped interface

The method needs a type to describe the behavior it accepts. `BinaryIntOperator` is a functional interface: its single abstract method takes two integers and returns an integer.

```java
@FunctionalInterface
public interface BinaryIntOperator {
    int compute(int a, int b);
}
```

In Java, a lambda is not passed around as an untyped function. It is used where a functional-interface type is expected. Here that type is `BinaryIntOperator`, and `compute` defines the lambda's input and output types.

## 2. The `apply` method

The example defines this helper:

```java
private static int apply(BinaryIntOperator bio, int a, int b) {
    return bio.compute(a, b);
}
```

The first parameter, `bio`, is an instance of a functional interface. It represents behavior supplied by the caller. The other parameters are ordinary data: the two numbers the behavior should operate on.

This makes `apply` a **higher-order method**: it accepts behavior as an argument, then invokes that behavior. A higher-order function can accept another function, return a function, or do both; this example demonstrates the first case.

Read the method from the inside out:

1. `bio` promises that it can perform `compute(int, int)`.
2. `bio.compute(a, b)` asks the supplied behavior to process the two values.
3. `apply` returns the resulting integer to its caller.

The method does not know whether `bio` adds, multiplies, divides, or performs another compatible operation. That choice is left to the caller.

## 3. Pass a named lambda

The first usage creates a division behavior and stores it in a variable:

```java
BinaryIntOperator div = (arg1, arg2) -> arg1 / arg2;

int a = 10;
int b = 2;
int result = apply(div, a, b);
System.out.println("Result 1: " + result);
```

The call works in stages:

1. The lambda is assigned to `div`, whose declared type is `BinaryIntOperator`.
2. The reference `div` and the values `10` and `2` are passed to `apply`.
3. `apply` calls `bio.compute(10, 2)`.
4. The division lambda runs and returns `5`.

The output is:

```text
Result 1: 5
```

Using a named variable is useful when the behavior is reused, deserves a descriptive name, or makes a complicated call easier to read.

## 4. Pass a lambda inline

The second usage provides a multiplication lambda directly at the call site:

```java
int result2 = apply((arg1, arg2) -> arg1 * arg2, a, b);
System.out.println("Result 2: " + result2);
```

The compiler knows the first argument to `apply` must be a `BinaryIntOperator`. That parameter supplies the lambda's **target type**, so Java infers that `arg1` and `arg2` are `int` values and verifies the result is also an `int`. The multiplication returns `20`.

Inline lambdas are convenient when the behavior is short and used once. If a lambda grows, is reused, or needs a meaningful name, assign it to a variable or extract it into a method.

## 5. What is separated?

The caller supplies **what operation** to perform. `apply` supplies **how the operation is invoked** with two inputs.

Without this separation, code might implement a separate method for each operation:

```java
static int divide(int a, int b) {
    return a / b;
}

static int multiply(int a, int b) {
    return a * b;
}
```

Those methods are perfectly appropriate when their names and fixed behavior are useful. A higher-order method is useful when several operations should pass through the same shared workflow. For example, that workflow could validate inputs, log the operation, measure elapsed time, or enforce a common policy before or after invoking the behavior.

In this lesson, `apply` only forwards the call, so its practical benefit is small. Its simplicity makes the higher-order-function concept visible; in production code, a wrapper is more compelling when it centralizes meaningful behavior or allows the operation to vary at runtime.

## 6. Benefits and limitations

### Benefits

- **Behavior is a value:** the caller can select or construct an operation and pass it to another method.
- **Reuse of common workflow:** one method can invoke many operations using the same surrounding logic.
- **Clear separation of responsibility:** the caller chooses the calculation; the higher-order method controls when and with which arguments it runs.
- **Flexible call sites:** named lambdas are reusable and descriptive; inline lambdas are concise for one-off behavior.
- **Testability:** code that accepts behavior can be exercised with a simple deterministic implementation.

### Limitations

- **The type still matters:** `BinaryIntOperator` accepts two `int` values and returns an `int`. It cannot accept a string transformation or produce a decimal without using another functional-interface type.
- **Exceptions are not handled automatically:** if the supplied behavior throws, `apply` propagates that exception. Division by zero, for example, throws `ArithmeticException`.
- **It is synchronous:** accepting a lambda does not make the operation asynchronous, deferred, parallel, or reactive. `apply` invokes it immediately on the calling thread.
- **Abstraction can be unnecessary:** if a method only forwards arguments and is never reused or enhanced, directly calling `compute` may be simpler.
- **Lambdas can obscure complex logic:** substantial behavior is often clearer as a named method or class.

## 7. `apply` is not a special Java keyword

The method name `apply` is an ordinary name chosen by the author of `LambdaAsArgument`. It is not inherited from `BinaryIntOperator` and is not required for higher-order methods.

The interface's abstract method is `compute`:

```java
int compute(int a, int b);
```

The helper method accepts a `BinaryIntOperator` and invokes `compute`:

```java
private static int apply(BinaryIntOperator bio, int a, int b) {
    return bio.compute(a, b);
}
```

Other functional interfaces in `java.util.function` use method names such as `apply`, `accept`, `test`, and `get`. Those names belong to those specific interfaces; they do not make a method higher-order by themselves. A method is higher-order because it accepts or returns behavior.

## 8. Complete example

This example corresponds to `LambdaAsArgument.java`:

```java
package com.example.lesson1;

public class LambdaAsArgument {

    public static void main(String[] args) {
        BinaryIntOperator div = (arg1, arg2) -> arg1 / arg2;

        int a = 10;
        int b = 2;

        int result = apply(div, a, b);
        System.out.println("Result 1: " + result);

        int result2 = apply((arg1, arg2) -> arg1 * arg2, a, b);
        System.out.println("Result 2: " + result2);
    }

    private static int apply(BinaryIntOperator bio, int a, int b) {
        return bio.compute(a, b);
    }
}
```

The `BinaryIntOperator` interface must also be present in the same package.

## 9. Takeaways

1. A higher-order method accepts behavior (or returns behavior) in addition to ordinary data.
2. `apply` accepts a `BinaryIntOperator`, so the lambda's target type is known at the call site.
3. The named and inline calls differ in how the behavior is written, not in how `apply` invokes it.
4. Passing behavior is valuable when it separates a variable operation from a shared workflow.
5. The method runs synchronously and propagates exceptions; those policies must be designed separately if the application needs different behavior.
