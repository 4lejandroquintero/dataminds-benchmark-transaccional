package co.edu.uniminuto.dataminds.reactive;

import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.dto.TransactionRequest;
import co.edu.uniminuto.dataminds.reactive.infrastructure.adapter.in.web.dto.TransactionResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReactiveIngestionIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_transaccional_db")
            .withUsername("test_user")
            .withPassword("test_pass")
            .withInitScript("schema-test.sql");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.1"));

    @DynamicPropertySource
    static void registerDynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format("r2dbc:postgresql://%s:%d/%s",
                postgres.getHost(), postgres.getFirstMappedPort(), postgres.getDatabaseName()));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldIngestAndRetrieveTransactionEndToEnd() {
        TransactionRequest request = new TransactionRequest(
                "TX-INT-2026-001",
                "1002003001",
                "9008007002",
                new BigDecimal("180000.00"),
                "COP"
        );

        TransactionResponse created = webTestClient.post()
                .uri("/api/v1/transactions")
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TransactionResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();
        assertThat(created.externalReference()).isEqualTo("TX-INT-2026-001");
        assertThat(created.status()).isEqualTo("PROCESSED");
        assertThat(created.originArchitecture()).isEqualTo("GRUPO_B_REAC");

        webTestClient.get()
                .uri("/api/v1/transactions/{id}", created.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.externalReference").isEqualTo("TX-INT-2026-001");
    }
}
