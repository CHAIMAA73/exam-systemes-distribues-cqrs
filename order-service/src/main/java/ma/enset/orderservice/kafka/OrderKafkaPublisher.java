package ma.enset.orderservice.kafka;

import lombok.extern.slf4j.Slf4j;
import ma.enset.commonapi.order.OrderCreatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Pont Axon -> Kafka : chaque OrderCreatedEvent du store Axon est republié dans Kafka
 * afin d'être traité en temps réel par le micro-service Analytics (Kafka Streams).
 * Groupe de traitement dédié : indépendant de la projection MySQL.
 */
@Component
@ProcessingGroup("kafka-publisher")
@Slf4j
public class OrderKafkaPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public OrderKafkaPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                               @Value("${app.kafka.orders-topic:orders-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @EventHandler
    public void on(OrderCreatedEvent event, @Timestamp Instant timestamp) {
        OrderKafkaMessage message = new OrderKafkaMessage(event.getId(), event.getCustomerId(), event.total(), timestamp.toEpochMilli());
        kafkaTemplate.send(topic, event.getId(), message);
        log.info("Commande {} publiée dans Kafka (total = {})", event.getId(), message.getTotal());
    }
}
