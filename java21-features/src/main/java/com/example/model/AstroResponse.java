package com.example.model;

import java.util.List;

public record AstroResponse(List<Astronaut> people, int number, String message) {}