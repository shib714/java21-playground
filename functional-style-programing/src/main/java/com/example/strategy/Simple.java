package com.example.strategy;

import java.util.List;
import java.util.function.Predicate;

public class Simple {

    public static void main(String[] args) {

        // Problem: find the sum of numbers
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);

        System.out.println("Sum of  numbers: " + totalValue(numbers, number -> true));
        System.out.println("Sum of even numbers: " + totalValue(numbers, number -> number % 2 == 0));
        System.out.println("Sum of odd numbers: " + totalValue(numbers, number -> number % 2 != 0));
    }

    //Initially we write
    public static int totalValue(List<Integer> numbers) {
        int sum = 0;
        for (int number : numbers) {
            sum += number;
        }
        return sum;
    }

    //we modify it using strategy pattern in functional style
    //this enables us to pass different strategies for filtering the numbers
    //the calling code can decide what strategy to use based on the requirement
    public static int totalValue(List<Integer> numbers, Predicate<Integer> strategy) {
        int sum = 0;
        for (int number : numbers) {
            if (strategy.test(number)) {
                sum += number;
            }           
        }
        return sum;
    }
}
