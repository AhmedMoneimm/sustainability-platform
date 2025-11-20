package com.example.sustainability.service;

public interface EventPublisher {
	void publish(String topic, Object payload);
}

