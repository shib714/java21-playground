
A method reference is shorthand for a lambda that calls an existing method. It **doesn’t call the method immediately**; it supplies an implementation for a functional interface’s abstract method.

### The rules

1. **There must be a functional-interface target.**  
   A functional interface has exactly one abstract method, after inherited methods are considered. It may also have `default` or `static` methods. The target type tells Java what the method reference needs to implement.

2. **The method’s parameters must fit the target method’s parameters.**  
   They don’t have to be textually identical—Java can apply normal method-invocation conversions and infer types. For an *unbound instance method reference*, the first target parameter becomes the receiver object.

3. **The return types must be compatible.**  
   If the target expects a value, the referenced method must return a compatible value. If the target returns `void`, the referenced method can return `void` or a value that is simply discarded.

4. **Overloads must be resolvable.**  
   If several methods match, the target type and parameter types must let the compiler choose one.

### Common forms

```java
// Static method: (int, int) -> int
Calculator add = MathOperation::add;
// Equivalent: (a, b) -> MathOperation.add(a, b)

// Bound instance method: String -> void
Consumer<String> print = System.out::println;
// Equivalent: s -> System.out.println(s)

// Unbound instance method: String -> String
Function<String, String> uppercase = String::toUpperCase;
// Equivalent: s -> s.toUpperCase()

// Constructor: char[] -> String
Function<char[], String> createString = String::new;
```

The earlier expression `s -> System.out::println` doesn’t work because the outer lambda’s body is another method reference, not a call to `println`. Use either `System.out::println` directly or `s -> System.out.println(s)`.
