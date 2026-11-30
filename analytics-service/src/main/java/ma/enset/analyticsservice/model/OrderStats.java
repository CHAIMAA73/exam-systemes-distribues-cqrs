package ma.enset.analyticsservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Agrégat calculé par Kafka Streams pour une fenêtre temporelle. */
@Data @NoArgsConstructor @AllArgsConstructor
public class OrderStats {
    private long count;
    private double total;

    public OrderStats add(double amount) {
        this.count++;
        this.total += amount;
        return this;
    }
}
