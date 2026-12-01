package com.xbank.ms.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class HealthEndpointTests {

	@LocalServerPort
	private int port;

	private RestClient client() {
		return RestClient.builder()
				.baseUrl("http://localhost:" + port)
				.defaultStatusHandler(HttpStatusCode::isError, (request, response) -> { })
				.build();
	}

	@Test
	void healthReturnsUp() {
		var response = client().get().uri("/actuator/health").retrieve().toEntity(String.class);

		assertThat(response.getStatusCode().value()).isEqualTo(200);
		assertThat(response.getBody()).contains("\"status\":\"UP\"");
	}

	@Test
	void otherActuatorEndpointsAreNotExposed() {
		var response = client().get().uri("/actuator/env").retrieve().toEntity(String.class);

		assertThat(response.getStatusCode().value()).isEqualTo(404);
	}

}
