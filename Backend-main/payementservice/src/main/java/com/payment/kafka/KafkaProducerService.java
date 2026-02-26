package com.payment.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String PAYMENT_COMPLETED_TOPIC = "payment-completed-topic";

    public void sendPaymentCompletedEvent(Long paymentId, String rideId, Long userId, 
                                          String driverId, Double amount, String status) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("paymentId", paymentId);
            event.put("rideId", rideId);
            event.put("userId", userId);
            event.put("driverId", driverId);
            event.put("amount", amount);
            event.put("status", status);
            event.put("timestamp", System.currentTimeMillis());

            kafkaTemplate.send(PAYMENT_COMPLETED_TOPIC, event);
            log.info("✅ Payment completed event sent to Kafka: paymentId={}, rideId={}, driverId={}, amount={}", 
                    paymentId, rideId, driverId, amount);
        } catch (Exception e) {
            log.error("❌ Failed to send payment completed event to Kafka: {}", e.getMessage(), e);
        }
    }
}
