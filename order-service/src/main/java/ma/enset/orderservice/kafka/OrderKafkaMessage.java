package ma.enset.orderservice.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Message publié dans le topic Kafka « orders-events » pour l'analyse temps réel. */
@Data @NoArgsConstructor @AllArgsConstructor
public class OrderKafkaMessage {
    private String orderId;
    private String customerId;
    private double total;
    private long timestamp;
}
