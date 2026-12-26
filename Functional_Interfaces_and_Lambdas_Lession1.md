# Functional Programing in java
# Lession 1: Functional Interfaces & Lambdas

This tutorial follows the examples in `functional-style-programing/src/main/java/com/example/lesson1`. It builds from a small functional interface to anonymous-class and lambda implementations, explains how the compiler and JVM use a lambda, and finishes by composing operations.

## 1. Define a functional interface

A functional interface has exactly one abstract method. That method describes the behavior that a lambda will implement:

```java
@FunctionalInterface
interface BinaryIntOperator {
    int compute(int a, int b);
}
```

`compute` accepts two `int` values and returns an `int`. The `@FunctionalInterface` annotation is optional, but useful: it asks the compiler to verify that the interface still has exactly one abstract method. If someone adds a second abstract method, compilation fails instead of silently invalidating the interface's intended use with lambdas.

The interface can still have `static` and `default` methods. They are not additional abstract methods because they already have implementations:

```java
@FunctionalInterface
interface BinaryIntOperator {
    int compute(int a, int b);

    static void sayHello() {
        System.out.println("Hello from BinaryIntOperator!");
    }

    default int multiply(int a, int b) {
        return a * b;
    }
}
```

- Call `BinaryIntOperator.sayHello()` on the interface itself; a static method is not invoked through a functional-interface instance.
- The default `multiply` implementation is inherited by instances unless an implementation overrides it.
- A second abstract method would make this interface unsuitable as a lambda target.

The abstraction separates the **operation's shape**—two integers in, one integer out—from each particular operation's implementation.

## 2. Call a static interface method

The example's `main` method begins with:

```java
BinaryIntOperator.sayHello();
```

This call does not need a `BinaryIntOperator` object. Static interface methods belong to the interface, just like static methods on a class.

## 3. Implement the interface with an anonymous class

Before using a lambda, the code demonstrates the traditional explicit implementation:

```java
BinaryIntOperator addition = new BinaryIntOperator() {
    @Override
    public int compute(int a, int b) {
        return a + b;
    }
};

System.out.println("Sum in anonymous class: " + addition.compute(5, 3));
```

The anonymous class creates an implementation of `BinaryIntOperator` at the point where it is needed. Its `compute` method defines the addition behavior; calling `addition.compute(5, 3)` returns `8`.

This form is explicit and can be useful when an implementation needs multiple methods or substantial state. For a one-method interface with a small body, the class syntax adds structure that does not add much meaning. Lambdas provide a shorter way to express that same single behavior.

## 4. Replace the anonymous class with lambdas

Each lambda below implements the same `compute(int, int)` method. The variable's declared type, `BinaryIntOperator`, is the **target type**: it tells Java which functional-interface method the lambda must implement.

### Block body with explicit parameter types

```java
BinaryIntOperator add = (int a, int b) -> {
    return a + b;
};
```

The block body can contain multiple statements. Because it is a block, a value-returning lambda needs an explicit `return`.

### Block body for multiplication

```java
BinaryIntOperator multiply = (int a, int b) -> {
    return a * b;
};
```

This is useful if the body needs local variables, validation, or several steps. For a single expression, Java lets us shorten it.

### Expression body with typed parameters

```java
BinaryIntOperator subtract = (int a, int b) -> a - b;
```

An expression body returns its value implicitly, so there is no `return` keyword or block.

### Expression body with inferred parameter types

```java
BinaryIntOperator divide = (a, b) -> a / b;
```

The compiler infers both parameter types as `int` from the target type's `compute` method. When Java can infer all lambda parameter types, omit the types consistently rather than mixing typed and untyped parameters.

The four forms differ in syntax, not in the contract they implement. The interface type gives every variable the same callable shape; each lambda supplies a different behavior.

## 5. Invoke the behavior through the interface

The example invokes each operation through `compute`:

```java
System.out.println("Results of operations using lambda expressions using a=5 and b=3:");
System.out.println("Sum: " + add.compute(5, 3));
System.out.println("Product: " + multiply.compute(5, 3));
System.out.println("Subtract: " + subtract.compute(5, 3));
System.out.println("Divide: " + divide.compute(6, 3));
```

Expected results:

```text
Sum: 8
Product: 15
Subtract: 2
Divide: 2
```

The division example uses `6` and `3` so the result is exact. Since the interface uses `int`, division is integer division: for example, `5 / 3` evaluates to `1`, not approximately `1.67`. Dividing by zero throws `ArithmeticException`; this simple interface does not define a separate error-handling policy.

The caller does not need to know whether `add` is backed by an anonymous class, a lambda, or a named class. It relies on the interface contract and invokes `compute`.

## 6. Understand target typing and lambda execution

Consider the compact example:

```java
BinaryIntOperator add = (a, b) -> a + b;
int result = add.compute(5, 3);
```

### At compile time

The compiler:

1. Uses the declared type `BinaryIntOperator` as the lambda's target type.
2. Identifies `compute(int, int)` as the interface's single abstract method.
3. Checks that the lambda accepts two integers and produces an integer.
4. Compiles the lambda implementation. Java commonly uses `invokedynamic` and a method handle to arrange lambda instances; developers should rely on the language-level behavior rather than a particular generated implementation strategy.

Without a target functional-interface type (or another context that supplies one), Java cannot determine which method signature an untyped lambda such as `(a, b) -> a + b` should implement.

### At runtime

The expression provides a value implementing `BinaryIntOperator`. When `add.compute(5, 3)` is called, normal interface dispatch invokes the implementation associated with that lambda, which returns `8`.

It is useful to think of the lambda as an object that carries behavior, but avoid assuming that every lambda expression must create a brand-new object on every evaluation. The Java language does not promise a specific allocation or caching strategy.

### The key separation

The interface defines **what can be called**; the lambda defines **what that call does for this instance**. This lets the same calling code work with different behaviors without branching on operation names or depending on concrete implementation classes.

## 7. Compose two operations

The final example combines addition and multiplication:

```java
BinaryIntOperator addThenMultiply =
        (a, b) -> multiply.compute(add.compute(a, b), b);

System.out.println("Add then Multiply: " + addThenMultiply.compute(5, 3));
```

For inputs `a = 5` and `b = 3`:

1. `add.compute(5, 3)` produces `8`.
2. That result becomes the first argument to `multiply.compute`, while `b` remains the second argument.
3. `multiply.compute(8, 3)` produces `24`.

So the composed operation computes `(a + b) * b`.

This illustrates **composition**: build a larger behavior from smaller behaviors rather than repeating their implementation. It also keeps reuse visible: the composite calls the existing `add` and `multiply` values.

Note that this `multiply` variable is the lambda declared in `main`. It is separate from the interface's default `multiply` method. If the intent were to use that default method, the code would need an interface instance on which to call it.

The composition is specific to this example's chosen argument flow. It is not a general composition utility for all binary operators; a reusable API would need to define how outputs and inputs are connected.

## 8. When this pattern is useful

Functional interfaces are useful when code needs to accept a small unit of behavior as a value—for example, a calculation, comparator, callback, or transformation. A well-named interface such as `BinaryIntOperator` can make a domain-specific contract clearer than a generic callback.

Benefits:

- **Substitution:** implementations can be exchanged while callers use one contract.
- **Small, focused behavior:** each lambda can express one operation without a named class.
- **Composition:** operations can be combined to build more complex behavior.
- **Compile-time checking:** target typing verifies parameter and return compatibility.

Limitations and design considerations:

- A lambda is only concise when its behavior is small; complex logic is often clearer in a named method or class.
- The interface's `int` signature fixes the input and output types. It cannot directly represent decimals, nullable values, or checked exceptions.
- The sample division can fail for a zero divisor, and integer division discards the fractional part. Production code should specify its intended numeric and error behavior.
- Keep a single abstract method. Adding more behavior is fine as `default` or `static` methods, but a second abstract method removes lambda compatibility.
- Use standard interfaces such as `IntBinaryOperator` when they express the contract clearly and a custom domain-specific name is not needed.

## Complete example

The following is a compact, compilable version of the lesson:

```java
package com.example.lesson1;

@FunctionalInterface
interface BinaryIntOperator {
    int compute(int a, int b);

    static void sayHello() {
        System.out.println("Hello from BinaryIntOperator!");
    }

    default int multiply(int a, int b) {
        return a * b;
    }
}

public class Simple {

    public static void main(String[] args) {
        BinaryIntOperator.sayHello();

        BinaryIntOperator addition = new BinaryIntOperator() {
            @Override
            public int compute(int a, int b) {
                return a + b;
            }
        };
        System.out.println("Sum in anonymous class: " + addition.compute(5, 3));

        BinaryIntOperator add = (int a, int b) -> {
            return a + b;
        };
        BinaryIntOperator multiply = (int a, int b) -> a * b;
        BinaryIntOperator subtract = (int a, int b) -> a - b;
        BinaryIntOperator divide = (a, b) -> a / b;

        System.out.println("Sum: " + add.compute(5, 3));
        System.out.println("Product: " + multiply.compute(5, 3));
        System.out.println("Subtract: " + subtract.compute(5, 3));
        System.out.println("Divide: " + divide.compute(6, 3));

        BinaryIntOperator addThenMultiply =
                (a, b) -> multiply.compute(add.compute(a, b), b);
        System.out.println("Add then Multiply: " + addThenMultiply.compute(5, 3));
    }
}
```

## Takeaways

1. A functional interface has one abstract method and can be a lambda target.
2. The target type supplies the lambda's method signature.
3. An anonymous class and a lambda can provide the same behavior, with different amounts of syntax.
4. Callers can invoke behavior through the interface without knowing its implementation form.
5. Composition combines existing behaviors; here `(a + b) * b` is built from addition and multiplication.

Continue with [Lesson 2: Higher-Order Functions](./Higher_Order_Functions.md) to see how a method can accept a lambda as an argument.
