package com.xbank.ms.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LocalPortTests {

	@Value("${server.port}")
	private int serverPort;

	@Test
	void localEnvironmentListensOn9001() {
		assertThat(serverPort).isEqualTo(9001);
	}

}
