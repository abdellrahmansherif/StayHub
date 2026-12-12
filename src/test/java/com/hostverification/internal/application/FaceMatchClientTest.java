package com.hostverification.internal.application;

import com.common.exception.BadRequestException;
import com.hostverification.internal.domain.FaceMatchResult;
import com.hostverification.internal.web.dto.FaceMatchResponse;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FaceMatchClientTest {

    private HttpServer server;
    private FaceMatchClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        client = new FaceMatchClient(baseUrl);
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    @DisplayName("match() posts multipart files and deserializes FaceMatchResponse")
    void matchesSuccessfully() {
        server.createContext("/face-match", exchange -> {
            byte[] json = "{\"similarity\":0.94,\"similarity_percent\":94.0,\"threshold\":0.8,\"result\":\"MATCH\",\"execution_time_seconds\":0.42}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(json);
            }
        });

        MockMultipartFile idFront = new MockMultipartFile("id_front", "id.jpg", "image/jpeg", new byte[]{1, 2});
        MockMultipartFile selfie = new MockMultipartFile("selfie_photo", "selfie.jpg", "image/jpeg", new byte[]{3, 4});

        FaceMatchResponse response = client.match(idFront, selfie);

        assertThat(response.result()).isEqualTo(FaceMatchResult.MATCH);
        assertThat(response.similarity()).isEqualTo(0.94);
        assertThat(response.similarityPercent()).isEqualTo(94.0);
    }

    @Test
    @DisplayName("match() throws BadRequestException on 4xx response from AI service")
    void throwsBadRequestOn4xx() {
        server.createContext("/face-match", exchange -> {
            byte[] body = "{\"error\":\"no face\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(400, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        });

        MockMultipartFile idFront = new MockMultipartFile("id_front", "id.jpg", "image/jpeg", new byte[]{1, 2});
        MockMultipartFile selfie = new MockMultipartFile("selfie_photo", "selfie.jpg", "image/jpeg", new byte[]{3, 4});

        assertThatThrownBy(() -> client.match(idFront, selfie))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("No face detected in one of the images");
    }

    @Test
    @DisplayName("match() throws BadRequestException when file bytes cannot be read")
    void throwsBadRequestOnUnreadableFile() throws IOException {
        MultipartFile badFile = mock(MultipartFile.class);
        when(badFile.getBytes()).thenThrow(new IOException("broken stream"));
        MockMultipartFile selfie = new MockMultipartFile("selfie_photo", "selfie.jpg", "image/jpeg", new byte[]{3, 4});

        assertThatThrownBy(() -> client.match(badFile, selfie))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot read uploaded file");
    }
}
