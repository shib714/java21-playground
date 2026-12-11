package com.example.functions.interfaces;

import java.util.List;
import java.util.function.Consumer;

public class SimpleConsumer {


    public static void main(String[] args) {
        // Create a SimpleConsumer instance using annoymas class
        Consumer<String> consumer = new Consumer<>() {
            @Override
            public void accept(String s) {
                System.out.println(s);
            }
        };
        //usage
        consumer.accept("Hello from SimpleConsumer using anonymous class!");

        // Create a SimpleConsumer instance using lambda expression
        Consumer<String> consumerLambda =  System.out::println;
        //usage
        consumerLambda.accept("Hello from SimpleConsumer using lambda expression!");


        //another example of using Consumer interface with lambda expression
        List<String> names = List.of("John", "Alice", "Bob", "Eve");
        names.forEach(name -> System.out.println(name));
        //or using method reference
        names.forEach(System.out::println);

    }

}
