package com.user.kafka;

import com.user.dto.UserRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.user-registered:user-registered-topic}")
    private String userRegisteredTopic;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegisteredEvent(UserRegisteredEvent event) {
        try {
            logger.info("Publishing user registered event for userId: {}", event.getUserId());
            kafkaTemplate.send(userRegisteredTopic, event);
            logger.info("Successfully published user registered event to topic: {}", userRegisteredTopic);
        } catch (Exception e) {
            logger.error("Failed to publish user registered event for userId: {}", event.getUserId(), e);
        }
    }
}
