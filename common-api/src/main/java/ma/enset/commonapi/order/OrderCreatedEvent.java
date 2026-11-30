package ma.enset.commonapi.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter @NoArgsConstructor
public class OrderCreatedEvent extends BaseEvent<String> {
    private String customerId;
    private Instant orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineDTO> lines;

    public OrderCreatedEvent(String id, String customerId, Instant orderDate, LocalDate deliveryDate,
                             String deliveryAddress, OrderStatus status, List<OrderLineDTO> lines) {
        super(id);
        this.customerId = customerId; this.orderDate = orderDate; this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress; this.status = status; this.lines = lines;
    }

    /** Montant total de la commande (remises incluses). */
    public double total() {
        return lines == null ? 0 : lines.stream()
                .mapToDouble(l -> l.getQuantity() * l.getUnitPrice() * (1 - l.getDiscount() / 100.0))
                .sum();
    }
}
