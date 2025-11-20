package com.example.sustainability.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;

@Component
@Primary
@ConditionalOnProperty(name = "gcp.pubsub.enabled", havingValue = "true")
public class GooglePubSubEventPublisher implements EventPublisher {

	private static final Logger log = LoggerFactory.getLogger(GooglePubSubEventPublisher.class);

	private final HttpClient httpClient = HttpClient.newHttpClient();
	private final ObjectMapper objectMapper;
	private final String projectId;
	private GoogleCredentials credentials;

	public GooglePubSubEventPublisher(ObjectMapper objectMapper,
	                                   @Value("${gcp.pubsub.project-id}") String projectId) {
		this.objectMapper = objectMapper;
		this.projectId = projectId;
	}

	@PostConstruct
	public void initCredentials() {
		try {
			this.credentials = GoogleCredentials.getApplicationDefault()
					.createScoped(Collections.singleton("https://www.googleapis.com/auth/pubsub"));
			this.credentials.refreshIfExpired();
		} catch (IOException e) {
			log.warn("Unable to initialize Google credentials, Pub/Sub will stay silent: {}", e.getMessage());
		}
	}

	@Override
	public void publish(String topic, Object payload) {
		if (credentials == null) {
			return;
		}

		try {
			AccessToken token = credentials.getAccessToken();
			if (token == null) {
				credentials.refreshIfExpired();
				token = credentials.getAccessToken();
			}

			String jsonPayload = objectMapper.writeValueAsString(
					Map.of("messages", Collections.singletonList(
							Map.of("data", Base64.getEncoder().encodeToString(
									objectMapper.writeValueAsBytes(payload)))
					)));

			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create("https://pubsub.googleapis.com/v1/projects/" + projectId +
							"/topics/" + topic + ":publish"))
					.timeout(Duration.ofSeconds(4))
					.header("Authorization", "Bearer " + token.getTokenValue())
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
					.build();

			httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding());

		} catch (IOException e) {
			log.warn("Unable to serialize Pub/Sub payload: {}", e.getMessage());
		}
	}
}

