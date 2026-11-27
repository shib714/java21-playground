
# OOP vs. DOP: Which One to Choose?

This repository contains examples based on Venkat Subramaniam's presentation,
**["OOP vs. DOP: Which One to Choose?"](https://www.youtube.com/watch?v=jfgheGxw8lc)**.

## Overview

Object-oriented programming gives us polymorphism, inheritance, and extensible
object hierarchies. These tools are valuable, but they are not always the best
fit. Data-oriented programming (DOP) offers an alternative that can make certain
domain problems simpler and easier to understand.

The examples demonstrate how to recognize when a class hierarchy is becoming
unnecessary and how Java features such as sealed types, records, and pattern
matching can support a data-oriented design.

## Example Projects

| Project | Description |
| --- | --- |
| [opp-start](opp-start/) | The starting point: a traditional object-oriented implementation. |
| [opp-ugly-solution](opp-ugly-solution/) | An intermediate solution that illustrates the complexity of forcing OOP onto the problem. |
| [dop-demo](dop-demo/) | The final data-oriented solution. |

Start with `opp-start`, compare it with `opp-ugly-solution`, and then review
`dop-demo` to see how DOP provides a more concise and maintainable approach.

## Additional Module

The [java21-features](java21-features/) module contains examples of Java 21
features used throughout the playground.
