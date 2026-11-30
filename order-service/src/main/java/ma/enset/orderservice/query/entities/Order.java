package ma.enset.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.commonapi.order.OrderStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    private String id;
    private String customerId;
    private Instant orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private double total;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @JoinColumn(name = "order_id")
    @Builder.Default
    private List<OrderLine> lines = new ArrayList<>();
}
