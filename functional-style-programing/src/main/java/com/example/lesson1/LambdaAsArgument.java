package com.example.lesson1;

/**
 * Higher-Order Functions:
 *
 * A higher-order function is a function that accepts one or more
 * functions as arguments, returns a function as its result, or both.
 * In Java, functions are represented through functional interfaces,
 * enabling behavior to be passed between methods.
 *
 * This example demonstrates how lambda expressions can be supplied
 * as arguments to higher-order functions. By accepting functional
 * interface parameters, these methods can execute behavior defined
 * externally rather than implementing it directly.
 *
 * Passing lambdas to higher-order functions is a common technique
 * in Java functional programming. Method references and constructor
 * references can also be passed wherever compatible functional
 * interfaces are expected. The java.util.function package provides
 * predefined functional interfaces that support these patterns.
 */
public class LambdaAsArgument {

    public static void main(String[] args) {

        BinaryIntOperator div = (arg1, arg2) -> arg1 / arg2;

        int a = 11, b = 2;

        // Usage 1:
        int result = apply(div, a, b);
        System.out.println("Result 1: " + result);

        // Usage 2:
        int result2 = apply((arg1, arg2) -> arg1 * arg2, a, b);
        System.out.println("Result 2: " + result2);
    }

    /**
     * Applies a caller-supplied binary operation to two integer operands.
     *
     * <p>This is a higher-order method because it accepts behavior as an argument:
     * {@code bio} implements {@link BinaryIntOperator}, and this method invokes
     * {@link BinaryIntOperator#compute(int, int)} with {@code a} and {@code b}.
     * The operation runs synchronously, and any exception it throws is propagated
     * to the caller.
     *
     * @param bio the operation to apply
     * @param a   the first operand
     * @param b   the second operand
     * @return the result produced by {@code bio}
     * @throws NullPointerException if {@code bio} is {@code null}
     */
    private static int apply(BinaryIntOperator bio, int a, int b) {
        return bio.compute(a, b);
    }
}
