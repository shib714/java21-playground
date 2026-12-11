package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class Simple {

    public static void main(String[] args) {

        List<Person> people = List.of(
                new Person("John", Gender.MALE),
                new Person("Alice", Gender.FEMALE),
                new Person("Bob", Gender.MALE),
                new Person("Eve", Gender.FEMALE),
                new Person("Charlie", Gender.MALE),
                new Person("Diana", Gender.FEMALE)
        );

        // PROBLEM: Filter and find all male persons
        //IMPERATIVE STYLE
        System.out.println("\nIMPERATIVE STYLE");
        List<Person> malePersons = new ArrayList<>();
        for (Person person : people) {
            if (person.gender() == Gender.MALE) {
                malePersons.add(person);
            }
        }
        malePersons.forEach(person -> System.out.println(person));

        //DECLARATIVE STYLE
        System.out.println("\nDECLARATIVE STYLE");
        List<Person> malePersons2 = people.stream()
                .filter(person -> person.gender() == Gender.MALE)
                .collect(Collectors.toList());
        malePersons2.forEach(System.out::println);
    }

}
