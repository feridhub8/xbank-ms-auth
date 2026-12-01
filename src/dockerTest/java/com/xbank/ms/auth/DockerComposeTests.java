package com.xbank.ms.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Starts docker-compose.yml (prod) and docker-compose.dev.yml (dev) and checks the containers from the host.
 * Requires Docker, the xbank_network network, and free host ports 9101 and 9201.
 */
@Testcontainers
class DockerComposeTests {

	@Container
	static final ComposeContainer compose = new ComposeContainer(new File("docker-compose.yml"), new File("docker-compose.dev.yml"))
			.withBuild(true)
			.waitingFor("ms-auth-dev", Wait.forHealthcheck().withStartupTimeout(Duration.ofMinutes(3)))
			.waitingFor("ms-auth", Wait.forHealthcheck().withStartupTimeout(Duration.ofMinutes(3)));

	private static String health(int hostPort) {
		return RestClient.create("http://localhost:" + hostPort).get().uri("/actuator/health").retrieve().body(String.class);
	}

	private static String logs(String service) {
		return compose.getContainerByServiceName(service).orElseThrow().getLogs();
	}

	@Test
	void devContainerIsHealthyOnHostPort9101() {
		assertThat(health(9101)).contains("\"status\":\"UP\"");
	}

	@Test
	void prodContainerIsHealthyOnHostPort9201() {
		assertThat(health(9201)).contains("\"status\":\"UP\"");
	}

	@Test
	void devContainerRunsDevProfile() {
		assertThat(logs("ms-auth-dev")).contains("The following 1 profile is active: \"dev\"");
	}

	@Test
	void prodContainerRunsProdProfile() {
		assertThat(logs("ms-auth")).contains("The following 1 profile is active: \"prod\"");
	}

}
