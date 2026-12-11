# Java Method References

A method reference is a concise way to provide an existing method or constructor as the implementation of a functional interface. It does not call the method when the reference is created; the method is called later when the functional interface's abstract method is invoked.

The four common method-reference forms are:

1. A reference to a static method
2. A reference to an instance method of a particular object (bound reference)
3. A reference to an instance method of an arbitrary object of a particular type (unbound reference)
4. A reference to a constructor

Array constructor references are a special constructor-reference form.

## Rules for using a method reference

- **It needs a target functional-interface type.** A functional interface has one abstract method after inherited methods are considered. It can also have `default` and `static` methods. The target type supplies the method signature the reference must implement.
- **Parameters must be compatible.** Their count and types must fit the referenced method, allowing normal Java method-invocation conversions such as boxing and unboxing. For an unbound instance reference, the first functional-interface parameter is the receiver object.
- **Return types must be compatible.** A value-returning target needs a compatible result. A `void` target can refer to a `void` method or discard a returned value.
- **Overloads must resolve.** The target type and its parameter types must allow the compiler to select one method or constructor.
- **Checked exceptions must be allowed.** A referenced method cannot throw a checked exception that the functional interface's abstract method does not permit.

## 1. Reference to a static method

**Form:** `ClassName::staticMethod`

The functional-interface parameters correspond to the static method's parameters.

```java
IntBinaryOperator addition = MethodReferenceExamples::add;
// Equivalent lambda:
IntBinaryOperator additionLambda = (left, right) ->
        MethodReferenceExamples.add(left, right);
```

Both `IntBinaryOperator` and `add` take two `int` values and produce an `int`.

## 2. Reference to an instance method of a particular object

**Form:** `object::instanceMethod`

The referenced object is already specified. The functional-interface parameters are passed to that object's method.

```java
Consumer<String> printer = System.out::println;
// Equivalent lambda:
Consumer<String> printerLambda = message -> System.out.println(message);
```

Here, `System.out` is the particular object, and the `String` supplied to `accept` is passed to `println`.

## 3. Reference to an instance method of an arbitrary object

**Form:** `ClassName::instanceMethod`

The object is not specified in the reference. Instead, the first functional-interface parameter becomes the receiver; any remaining parameters are passed to the instance method.

```java
ToIntFunction<String> stringLength = String::length;
// Equivalent lambda:
ToIntFunction<String> stringLengthLambda = text -> text.length();
```

`String.length()` takes no explicit arguments, but this reference still has one functional-interface parameter: the `String` instance on which `length()` is called.

An instance method with an explicit argument can use the same form:

```java
BiFunction<String, String, String> join = String::concat;
// Equivalent lambda:
BiFunction<String, String, String> joinLambda =
        (text, suffix) -> text.concat(suffix);
```

The first `String` is the receiver; the second is passed to `concat`.

## 4. Reference to a constructor

**Form:** `ClassName::new`

The functional-interface parameters are passed to a matching constructor, and the constructed object is the result.

```java
Function<String, User> userFactory = User::new;
// Equivalent lambda:
Function<String, User> userFactoryLambda = name -> new User(name);
```

This example assumes `User` has a constructor that accepts a `String`, such as `record User(String name) {}`. If a class has overloaded constructors, the target functional-interface type helps select the matching one.

## Array constructor reference

**Form:** `ArrayType::new`

The functional-interface parameter supplies the array length.

```java
IntFunction<String[]> stringArrayFactory = String[]::new;
// Equivalent lambda:
IntFunction<String[]> stringArrayFactoryLambda = size -> new String[size];
```

## Complete example

This Java example uses all four common forms and an array constructor reference:

```java
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public class MethodReferenceExamples {
    record User(String name) {}

    private static int add(int left, int right) {
        return left + right;
    }

    public static void main(String[] args) {
        // 1. Static method
        IntBinaryOperator addition = MethodReferenceExamples::add;
        System.out.println(addition.applyAsInt(10, 20));

        // 2. Instance method of a particular object
        Consumer<String> printer = System.out::println;
        printer.accept("Hello");

        // 3. Instance method of an arbitrary String object
        ToIntFunction<String> stringLength = String::length;
        System.out.println(stringLength.applyAsInt("Java"));

        BiFunction<String, String, String> join = String::concat;
        System.out.println(join.apply("Java ", "21"));

        // 4. Constructor
        Function<String, User> userFactory = User::new;
        System.out.println(userFactory.apply("Alex"));

        // Array constructor reference
        IntFunction<String[]> stringArrayFactory = String[]::new;
        System.out.println(stringArrayFactory.apply(3).length);
    }
}
```

## Common mistake

This is not a valid way to call `println`:

```java
Consumer<String> invalid = text -> System.out::println;
```

The lambda body contains a method reference instead of invoking `println`. Use either form below:

```java
Consumer<String> byReference = System.out::println;
Consumer<String> byLambda = text -> System.out.println(text);
```
