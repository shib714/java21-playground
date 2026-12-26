package com.example.lesson1;

@FunctionalInterface // optional, can be omitted

// A functional interface is an interface that has exactly one abstract method.
// It can have multiple default or static methods, but only one abstract method.
// Functional interfaces are used as the basis for lambda expressions and method
// references in Java.

// A reference to a functional interface type can be the target for a lambda
// expression assignment, given that the lambda expression takes the same number
// of arguments and returns the same type as the abstract method of the
// functional interface.
interface BinaryIntOperator {
    int compute(int a, int b); // abstract method takes two integers as arguments and returns an integer

    // If we are to write another abstract method, as below, in this interface, we
    // would get a compile error, because a functional interface can only have one
    // abstract method.
    // boolean isPositive(int a, int b) { // ##COMPILE ERROR: A functional interface
    // can only have one abstract method
    // return compute(a, b) > 0;
    //

    // However, we can have static and default methods (as below) in a functional
    // interface.
    static void sayHello() { // Allowed: static method can be called without an instance of the interface
        System.out.println("Hello from BinaryIntOperator!");
    }

    default int multiply(int a, int b) { // default method provides a default implementation for multiplication
        return a * b;
    }
}

public class Simple {

    public static void main(String[] args) {

        BinaryIntOperator.sayHello(); // Calling the static method of the functional interface
        /**
         * EXAMPLE: Using lambda expressions to implement the BinaryIntOperator
         * functional interface.
         *
         * In the example below, each variable (add, multiply, subtract, divide)
         * is declared as the BinaryIntOperator interface type, which serves as
         * the target type for the lambda expression assigned to it.
         *
         * Each lambda expression provides an implementation of the interface's
         * single abstract method, compute(int a, int b). It accepts two integers
         * and returns an int representing the result of the corresponding
         * arithmetic operation: addition, subtraction, multiplication, or division.
         * 
         * There are threes important concepts to note here:
         * 1. Functional interface : BinaryIntOperator is a functional interface, it has
         * exactly one
         * abstract method.
         * 
         * 2. Target typing: When we write: BinaryIntOperator add = (int a, int b) -> {
         * return a + b; }; The compiler uses the declared type BinaryIntOperator to
         * determine the target type of the lambda expression.
         * 
         * 3. Lambda implementation: The lambda expression (int a, int b) -> { return a
         * + b; } provides the implementation of the compute method defined in the
         * BinaryIntOperator interface. The parameters a and b correspond to the
         * parameters of the compute method, and the body of the lambda expression
         * defines the operation to be performed (in this case, addition).
         * 
         */

        // Functional interface implementation using anonymous class
        // This is the traditional way of implementing an interface before Java 8
        // introduced lambda expressions.
        BinaryIntOperator addition = new BinaryIntOperator() {
            @Override
            public int compute(int a, int b) {
                return a + b;
            }
        };

        // Usage
        System.out.println("Sum in anonymous class: " + addition.compute(5, 3));

        // 1. Converting the anonymous class to a lambda expression, body is an explicit
        // block with a return statement
        BinaryIntOperator add = (int a, int b) -> {
            return a + b;
        };
        // 2. typed parameters, body is an expression, no return statement needed
        BinaryIntOperator multiply = (int a, int b) -> {
            return a * b;
        };
        // 3. typed parameters, no parentheses, body is an expression, no return
        // statement needed
        BinaryIntOperator subtract = (int a, int b) -> a - b;
        // 3. parameters are not typed, compiler infers the types, body is an
        // expression, no return statement needed
        BinaryIntOperator divide = (a, b) -> a / b;

        // Usage of the implemented BinaryIntOperator interface
        System.out.println("Results of operations using lambda expressions using a=5 and b=3:");
        System.out.println("Sum: " + add.compute(5, 3));
        System.out.println("Product: " + multiply.compute(5, 3));
        System.out.println("Subtract: " + subtract.compute(5, 3));
        System.out.println("Divide: " + divide.compute(6, 3));

        // When we call add.compute(5, 3), the compute is assigned in effect to the
        // lambda expression (int a, int b) -> {
        // return a + b; } and is executed with a=5 and b=3, resulting in the sum of 8.
        // Similarly, for multiply.compute(5, 3), the lambda expression (int a, int b)
        // -> { return a * b; } is executed, resulting in the product of 15. The same
        // applies to subtract and divide operations.

        // When we call add.compute(5, 3), the compute method invokes the behavior
        // defined by the lambda expression (int a, int b) -> a + b.
        // The arguments 5 and 3 are passed to the lambda as a and b, respectively,
        // and the expression evaluates to 8.
        //
        // Similarly, multiply.compute(5, 3) invokes the lambda expression
        // (int a, int b) -> a * b, producing 15. The same principle applies
        // to the subtract and divide operations.
        //
        // At the conceptual level, each lambda expression provides an
        // implementation of the single abstract method compute(int a, int b)
        // declared in the BinaryIntOperator functional interface.
        //
        // At compile time, the Java compiler verifies that each lambda expression
        // is compatible with the BinaryIntOperator interface. Specifically,
        // it checks that the lambda's parameter types and return type match
        // the signature of the compute method.
        //
        // At runtime, the JVM creates or obtains an instance implementing
        // BinaryIntOperator, whose compute method executes the behavior
        // defined by the corresponding lambda expression.
        //
        // For example, when add.compute(5, 3) is called, the JVM dispatches
        // the compute method invocation to the implementation associated
        // with the addition lambda, which evaluates 5 + 3 and returns 8.
        //
        // This demonstrates abstraction through functional interfaces:
        // the calling code interacts with the BinaryIntOperator interface
        // and its compute method without needing to know how each operation
        // is implemented.
        //
        // Each lambda encapsulates a specific behavior, allowing different
        // operations to be represented, passed around, and executed through
        // the same functional interface.
        //
        // This is an important aspect of functional programming in Java:
        // treating behavior as a value while separating the code that
        // invokes an operation from the code that defines it.

        // A deeper distinction worth understanding:
        // Consider:
        // @FunctionalInterface
        // interface BinaryIntOperator {
        // int compute(int a, int b);
        // }

        // BinaryIntOperator add = (a, b) -> a + b;

        // int result = add.compute(5, 3);

        // 1. At compile time

        // The compiler:

        // Recognizes BinaryIntOperator as the target functional interface.
        // Identifies compute(int, int) as its single abstract method.
        // Verifies that (a, b) -> a + b is compatible with that method.
        // Generates the necessary bytecode to support the lambda expression, typically
        // using an invokedynamic instruction for lambda creation.

        // 2. At runtime

        // The JVM:

        // Evaluates the lambda expression to obtain an object implementing
        // BinaryIntOperator.
        // Assigns that reference to add.
        // When add.compute(5, 3) is executed, invokes the interface method through the
        // implementation associated with the lambda.
        // Executes the addition and returns 8.

        // 3. At the conceptual level

        // The interface defines what operation can be performed, while the lambda
        // defines how that particular operation behaves.

        // The calling code does not need to know whether compute is implemented using a
        // lambda expression, an anonymous class, or a regular class.

        // Method composition: a powerful concept in functional programming that
        // allows us to combine simple functions to create more complex ones.

        // In this example, we create a new BinaryIntOperator by composing
        // the add and multiply operations into a single operation.
        // The add operation is executed first, and its result becomes the first
        // argument to the multiply operation, while the
        // second argument (b) remains unchanged.
        BinaryIntOperator addThenMultiply = (a, b) -> multiply.compute(add.compute(a, b), b);

        // usage
        System.out.println("Add then Multiply: " + addThenMultiply.compute(5, 3));
    }

}
