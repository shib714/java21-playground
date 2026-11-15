package com.example.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.example.model.AstroResponse;
import com.example.model.Astronaut;
import com.example.model.Result;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AstroDataService {

	private static final Logger logger = Logger.getLogger(AstroDataService.class.getName());

	// http://open-notify.org/Open-Notify-API/People-In-Space/
	private static final String API_URL = "http://api.open-notify.org/astros.json";

	private final HttpClient httpClient ;

	private final ObjectMapper objMapper ;

	public AstroDataService(HttpClient httpClient, ObjectMapper objMapper) {
		this.httpClient = httpClient;
		this.objMapper = objMapper;
	}

	public Result fetchAndProcessData() {
		logger.info("Fetching astro data from API...");
		try {
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(API_URL))
					.GET()
					.build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

			if(response.statusCode() != 200) {	
				logger.info(() -> "Failed to fetch data. HTTP status code: " + response.statusCode());			
				return new Result.Failure("Failed to fetch data. HTTP status code: " + response.statusCode());
			}
			AstroResponse astroResponse = objMapper.readValue(response.body(), AstroResponse.class);
			logger.info("Data fetched successfully.");
			Map<String, List<String>> astronautsByCraft = astroResponse.people().stream()
						.collect(Collectors.groupingBy(Astronaut::craft,
								Collectors.mapping(Astronaut::name, Collectors.toList())));
				return new Result.Success(astronautsByCraft);
			 
		} catch (IOException | InterruptedException e) {
			return new Result.Failure("Exception occurred: " + e.getMessage());
		}
	}


	public void printResults(Map<String, List<String>> astronautsByCraft) {
		System.out.println("Astronauts currently in space:");
		astronautsByCraft.forEach((craft, austronauts) -> {
			System.out.println(craft + ":");
			austronauts.forEach(name -> System.out.println(" -" + name));
		});
	}

	// public static void main(String[] args) {
	// 	var processor = new AstroDataService();
	// 	Result result = processor.fetchAndProcessData();
	// 	switch (result) {
	// 		case Result.Success success -> processor.printResults(success.astronautsByCraft());
	// 		case Result.Failure failure -> System.out.println("Error: " + failure.error());
	// 	}
	// }
}
