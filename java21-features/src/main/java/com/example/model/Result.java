package com.example.model;

import java.util.List;
import java.util.Map;

//Sealed interface for processing results
public sealed interface Result {
	record Success(Map<String, List<String>> astronautsByCraft) implements Result {}
	record Failure(String error) implements Result {}
}

