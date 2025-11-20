package com.example.sustainability.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gcp.pubsub.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpEventPublisher implements EventPublisher {

	private static final Logger log = LoggerFactory.getLogger(NoOpEventPublisher.class);

	@Override
	public void publish(String topic, Object payload) {
		log.debug("Event publishing disabled. topic={} payload={}", topic, payload);
	}
}

