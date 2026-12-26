package com.example.lesson1;
// A functional interface is an interface that has exactly one abstract method.
// It can have multiple default or static methods, but only one abstract method.
// Functional interfaces are used as the basis for lambda expressions and method
// references in Java.

// A reference to a functional interface type can be the target for a lambda
// expression assignment, given that the lambda expression takes the same number
// of arguments and returns the same type as the abstract method of the
// functional interface.
@FunctionalInterface
public interface BinaryIntOperator {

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
