package com.example.exceptionhandling;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

//Exception Handling in Functional and Reactive Programming
public class Simple {

    // Let's say we have a method that retrieves the flight status for a given
    // airport code (IATA code) from an external API. The method may throw
    // exceptions if the API call fails or if the response is not as expected.
    public static String getFlightStatus(String iata) {
        try {
            // var url = "https://soa.smext.faa.gov/asws/api/airport/status/" + iata;

            var uri = URI.create("https://groundstopnow.com/api/status?iata="
                    + URLEncoder.encode(iata, StandardCharsets.UTF_8));

            try (var scanner = new Scanner(uri.toURL().openStream(), StandardCharsets.UTF_8)) {
                var response = scanner.nextLine();
                var json = new ObjectMapper().readTree(response);
                var status = json.get("status");

                if (status == null || !status.isTextual()) {
                    throw new IllegalStateException("Response is missing a string 'status' property");
                }
                return status.asText();
                // way too lazy to do the real work to get the data
            }
        } catch (JsonProcessingException | IllegalStateException ex) {
            throw new RuntimeException(ex);
        }
    }

    public static void main(String[] args) {
        var iataCodes = List.of("TEB", "ASE", "PHL", "TAS", "SAT", "RSW");
        // imperative style
        // for (var iataCode : iataCodes) {
        //     try {
        //         var flightStatus = getFlightStatus(iataCode);
        //         System.out.println("Flight status for " + iataCode + ": " + flightStatus);
        //     } catch (Exception ex) {
        //         System.out.println(ex.getMessage());
        //     }
        // }

        // functional style
        // code is valid Java however, there are a
        // few things worth considering, particularly regarding exception handling in
        // functional programming.

        // The try-catch block makes the lambda verbose and mixes error handling with
        // the transformation logic.
        // iataCodes.stream()
        //         .map(iataCode -> {
        //             try {
        //                 return getFlightStatus(iataCode);
        //             } catch (Exception ex) {
        //                 return ex.getMessage();
        //             }
        //         })
        //         .forEach(System.out::println);

        // Improvement: Extract the exception handling like in the static nethod
        // getFlightStatusSafely
        // as below. This separates the error handling from the transformation
        // logic, making the code cleaner and easier to read.

        // And then use it in the stream
        // This approach improves readability and maintainability by separating the
        // error handling from the main logic of the stream. It also allows for more
        // consistent error handling across different parts of the codebase, as the same
        // method can be reused wherever flight status retrieval is needed.
        // iataCodes.stream()
        //         .map(Simple::getFlightStatusSafely)
        //         .forEach(System.out::println);

        // usage in the stream:
        iataCodes.stream()
                .map(Simple::tryGetFlightStatus)
                .map(result -> switch (result) {
                    case Success<?> data -> data.getResult();
                    case Failure<?> error -> error.getError().getMessage();
                })
                .forEach(System.out::println);
                    
    }

    private static String getFlightStatusSafely(String iataCode) {
        try {
            return getFlightStatus(iataCode);
        } catch (Exception ex) {
            return "Failed to retrieve status for "
                    + iataCode + ": " + ex.getMessage();
        }
    }

    // Another approach is to use a functional interface that can handle exceptions,
    // like reactive programming libraries do. For example, you could define a
    // custom functional interface that allows for checked exceptions, and then use
    // it in your stream operations. This way, you can define a method that takes a
    // lambda expression and handles exceptions in a more functional style.
    // such as a custom functional interface that allows for checked exceptions.
    // This way, you can define a method that takes a lambda expression and handles
    // exceptions in a more functional style.

    // here is how you might define such an interface and use it in your stream
    // operations:
    // Treat error as a form of data
    // 1. Create a functional interface that allows for checked exceptions:

    public static TryRemote<String> tryGetFlightStatus(String iata) {
        return TryRemote.of(() -> getFlightStatus(iata));
    }

}
