package com.example.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.model.AstroResponse;
import com.example.model.Astronaut;
import com.example.model.Result;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AstroDataService {

	// http://open-notify.org/Open-Notify-API/People-In-Space/
	private static final String API_URL = "http://api.open-notify.org/astros.json";

	private final ObjectMapper objMapper = new ObjectMapper();

	public Result fetchAndProcessData() {

		try (var client = HttpClient.newHttpClient()) {
			var request = HttpRequest.newBuilder().uri(URI.create(API_URL)).header("Accept", "application/json")
					.build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() != 200) {
				return new Result.Failure("HTTP error: " + response.statusCode());
			}
			AstroResponse astroResponse = objMapper.readValue(response.body(), AstroResponse.class);

			Map<String, List<String>> astronautsByCraft = 
					astroResponse.people().stream().collect(
							Collectors.groupingBy(Astronaut::craft, Collectors.mapping(Astronaut::name, Collectors.toList())));

			return new Result.Success(astronautsByCraft);
			
		} catch (Exception ex) {
			return new Result.Failure("Error processing data: " + ex.getMessage());

		}
	}


	public void printResults(Map<String, List<String>> astronautsByCraft) {
		System.out.println("Astronauts currently in space:");
		astronautsByCraft.forEach((craft, austronauts) -> {
			System.out.println(craft + ":");
			austronauts.forEach(name -> System.out.println(" -" + name));
		});
	}

	public static void main(String[] args) {
		var processor = new AstroDataService();
		Result result = processor.fetchAndProcessData();
		switch (result) {
			case Result.Success success -> processor.printResults(success.astronautsByCraft());
			case Result.Failure failure -> System.out.println("Error: " + failure.error());
		}
	}
}
