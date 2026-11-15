package com.example.playground;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.model.AstroResponse;
import com.example.model.Astronaut;
import com.example.model.Result;
import com.example.service.AstroDataService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class AstroDataServiceTest {

	private Logger logger = Logger.getLogger(AstroDataServiceTest.class.getName());

	@Mock
	private HttpClient httpClient;

	@Mock
	private ObjectMapper objectMapper;

	@Mock
	private HttpResponse<String> httpResponse;

	@InjectMocks
	private AstroDataService astroService;

	@Test
	@DisplayName("Success")
	void shouldReturnSuccessWhenApiReturnsValidData() throws Exception {
		logger.info("Running test: shouldReturnSuccessWhenApiReturnsValidData");
		// Arrange
		AstroResponse astroResponse = new AstroResponse(List.of(
				new Astronaut("John", "ISS"),
				new Astronaut("Jane", "ISS")), 2,
				"success");

		when(httpClient.send(
				any(HttpRequest.class),
				ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(httpResponse);

		when(httpResponse.statusCode()).thenReturn(200);
		when(httpResponse.body()).thenReturn("{json}");

		when(objectMapper.readValue(
				eq("{json}"),
				eq(AstroResponse.class)))
				.thenReturn(astroResponse);

		// Act
		Result result = astroService.fetchAndProcessData();

		// Assert
		assertInstanceOf(Result.Success.class, result);

		Result.Success success = (Result.Success) result;

		Map<String, List<String>> expected = Map.of("ISS", List.of("John", "Jane"));

		assertEquals(expected, success.astronautsByCraft());
		logger.info("Test passed: shouldReturnSuccessWhenApiReturnsValidData");
	}
	//
	//@Disabled
	@Test()
	@DisplayName("Non-200 Response")
	void shouldReturnFailureWhenApiReturnsErrorStatus() throws Exception {

	    // Arrange
	    when(httpClient.send(
	            any(HttpRequest.class),
	            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
	            .thenReturn(httpResponse);

	    when(httpResponse.statusCode())
	            .thenReturn(500);

	    // Act
	    Result result = astroService.fetchAndProcessData();

	    // Assert
	    assertInstanceOf(Result.Failure.class, result);

	    Result.Failure failure = (Result.Failure) result;

	    assertEquals(
	            "Failed to fetch data. HTTP status code: 500",
	            failure.error());
	}

	@Test
	@DisplayName("HttpClient Throws Exception")
	void shouldReturnFailureWhenHttpClientThrowsException()
	        throws Exception {

	    // Arrange
	    when(httpClient.send(
	            any(HttpRequest.class),
	            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
	            .thenThrow(new IOException("Connection failed"));

	    // Act
	    Result result = astroService.fetchAndProcessData();

	    // Assert
	    assertInstanceOf(Result.Failure.class, result);

	    Result.Failure failure = (Result.Failure) result;

	    assertTrue(
	            failure.error()
	                   .contains("Connection failed"));
	}
	
	@Test
	@DisplayName("JSON Parsing Fails")
	void shouldReturnFailureWhenJsonParsingFails()
	        throws Exception {

	    // Arrange
	    when(httpClient.send(
	            any(HttpRequest.class),
	            ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
	            .thenReturn(httpResponse);

	    when(httpResponse.statusCode()).thenReturn(200);
	    when(httpResponse.body()).thenReturn("{invalid-json}");

	    when(objectMapper.readValue(
	            anyString(),
	            eq(AstroResponse.class)))
	            .thenThrow(new JsonProcessingException("Invalid JSON") {});

	    // Act
	    Result result = astroService.fetchAndProcessData();

	    // Assert
	    assertInstanceOf(Result.Failure.class, result);

	    Result.Failure failure = (Result.Failure) result;

	    assertTrue(
	            failure.error()
	                   .contains("Invalid JSON"));
	}

}
