package com.example;

import java.util.function.Function;

/**
 * Functional composition: is a technique in functional programming where you
 * combine two or more functions to create a new function. In Java, you can
 * achieve this using the `andThen` and `compose` methods provided by the
 * `Function` interface. The `andThen` method allows you to apply one function
 * after another, while the `compose` method allows you to apply one function
 * before another.
 * 
 * Applying Functional Programming by Venkat Subramaniam
 * 
 * Vedio link: https://www.youtube.com/watch?v=2B4Zt4hBG9Y&t=266s
 */
public class Main {

    public static <T> void print(int number, String message, Function<Integer, T> function) {
        System.out.println(number + " " + message + " " + function.apply(number));
    }

    public static void main(String[] args) {
        Function<Integer, Integer> increment = number -> number + 1;
        Function<Integer, Integer> doubleValue = number -> number * 2;

        print(5, "Incremented value: ", increment);
        print(5, "Doubled value: ", doubleValue);

        /**
         * increamentAndDoubled
         * --> | increament | -->
         * --> | doubleValue | -->
         * 
         * increamentAndDoubled is a function that takes an integer and returns the
         * result of incrementing it and then doubling it; chaining the increment and
         * doubleValue functions using the
         * andThen method called function composition.
         */
        print(6, "Increamented and doubled by composition: ", increment.andThen(doubleValue));
    }
}