package com.example.functions;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import com.example.functions.interfaces.Calculator;
import com.example.functions.interfaces.Square;
import com.example.functions.interfaces.Vehicle;
import com.example.functions.methodReference.MathOperation;

public class Simple1 {

    public static void main(String[] args) {
        // Create a Vehicle/car instance using an anonymous class
        // Vehicle car = new Vehicle() {
        // @Override
        // public void start() {
        // System.out.println("A car started using anonymous class!");
        // }
        // };
        // car.start();

        // // Create a Vehicle/Bike instance using a anonymous class
        // Vehicle bike = new Vehicle() {
        // @Override
        // public void start() {
        // System.out.println("A bike started using anonymous class!");
        // }
        // };
        // bike.start();

        // Create a Vehicle/Car instance using a lambda expression
        Vehicle car = () -> System.out.println("A car started using lambda expression!");
        car.start();

        // Create a Vehicle/Bike instance using a lambda expression
        Vehicle bike = () -> System.out.println("A bike started using lambda expression!");
        bike.start();

        Square square = x -> x * x;
        /**
         * Functional interface implementation ; Lazy evaluation: The lambda
         * expression is not executed until the calculate method is called as below,
         * allowing for
         * deferred computation.
         */
        int result = square.calculate(5);
        System.out.println("The square of 5 is: " + result);

        // Similarly
        Calculator calculator = (a, b) -> {
            int sum = a + b;
            System.out.println("Result: " + sum);
            return sum;
        };
        calculator.add(5, 10);

        /**
         * Predicate is mainly used for testing a condition and returning a boolean
         * value. It is often used in filtering, searching, and validating data.
         */
        Predicate<Integer> isEven = num -> num % 2 == 0;
        System.out.println("Is 4 even? " + isEven.test(4));

        /**
         * Function is mainly used for transforming one type of object into another.
         */
        Function<Integer, Integer> increment = number -> number + 1;
        System.out.println("Increment of 5 is: " + increment.apply(5));

        /**
         * `
         * Consumer is mainly used for performing an action on an object without
         * returning any value. It is often used for side effects, such as printing,
         * logging, or modifying external state.
         */
        Consumer<String> printMessage = message -> System.out.println("Message: " + message);
        printMessage.accept("Hello, World!");

        // A REAL WORLD EXAMPLE OF USING CONSUMER INTERFACE
        Consumer<Order> sendConfirmation = order -> System.out.printf("Confirmation sent to %s%n",
                order.customerEmail());

        Consumer<Order> writeAuditLog = order -> System.out.printf("Audit log: order %s completed%n", order.id());

        // Run both actions, in order, for each completed order; function composition.
        // andThen combines two consumers so both actions run on the same order, in
        // sequence
        Consumer<Order> afterCompletion = sendConfirmation.andThen(writeAuditLog);

        Order order = new Order("ORD-1042", "alex@example.com", 79.99);
        completeOrder(order, afterCompletion);

    }

    record Order(String id, String customerEmail, double total) {
    }

    // we pass the afterCompletion consumer to the completeOrder method, which will
    // execute the actions in order.
    static void completeOrder(Order order, Consumer<Order> afterCompletion) {
        System.out.printf("Order %s completed: $%.2f%n", order.id(), order.total());
        afterCompletion.accept(order);

        /**
         * 
         * METHOD REFERENCE
         * 
         * Rules: The method reference can be used only when the method signature
         * matches the functional interface's abstract method signature. The number and
         * type of parameters must match, and the return type must be compatible.
         * 
         * 1.There should have to be a single method in the functional interface.
         * 2. The method reference can be used only when the method signature matches
         * the functional interface's abstract method signature. The number and type of
         * parameters must match, and the return type must be compatible.
         * 
         */

        // Normal way of using the Calculator interface
        Calculator c = (a, b) -> MathOperation.sum(a, b);
        System.out.println("Result of addition using method reference: " + c.add(10, 20));
        // Using method reference to refer to the static method add of MathOperation
        // class
        Calculator c1 = MathOperation::sum;
        System.out.println("Result of addition using method reference: " + c1.add(10, 20));

    }

}
