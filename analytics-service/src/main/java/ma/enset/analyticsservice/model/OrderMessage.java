package ma.enset.analyticsservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Message reçu du topic « orders-events » (publié par Order-Service). */
@Data @NoArgsConstructor @AllArgsConstructor
public class OrderMessage {
    private String orderId;
    private String customerId;
    private double total;
    private long timestamp;
}
