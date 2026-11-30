package ma.enset.orderservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.order.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.*;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class OrderAggregate {
    /** Transitions de statut autorisées (machine à états de la commande). */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            OrderStatus.CREATED, EnumSet.of(OrderStatus.ACTIVATED, OrderStatus.ABANDONED),
            OrderStatus.ACTIVATED, EnumSet.of(OrderStatus.IN_PREPARATION, OrderStatus.ABANDONED),
            OrderStatus.IN_PREPARATION, EnumSet.of(OrderStatus.SHIPPED),
            OrderStatus.SHIPPED, EnumSet.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, EnumSet.noneOf(OrderStatus.class),
            OrderStatus.ABANDONED, EnumSet.noneOf(OrderStatus.class)
    );

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineDTO> lines;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand cmd) {
        if (cmd.getCustomerId() == null || cmd.getCustomerId().isBlank())
            throw new IllegalArgumentException("Une commande doit concerner un client");
        if (cmd.getLines() == null || cmd.getLines().isEmpty())
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne");
        cmd.getLines().forEach(l -> {
            if (l.getQuantity() <= 0) throw new IllegalArgumentException("Quantité invalide");
            if (l.getDiscount() < 0 || l.getDiscount() > 100) throw new IllegalArgumentException("Remise invalide");
            if (l.getId() == null) l.setId(UUID.randomUUID().toString());
        });
        apply(new OrderCreatedEvent(cmd.getId(), cmd.getCustomerId(), Instant.now(), cmd.getDeliveryDate(),
                cmd.getDeliveryAddress(), OrderStatus.CREATED, cmd.getLines()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getId();
        this.customerId = event.getCustomerId();
        this.status = event.getStatus();
        this.lines = event.getLines();
    }

    @CommandHandler
    public void handle(ChangeOrderStatusCommand cmd) {
        if (!TRANSITIONS.get(status).contains(cmd.getStatus()))
            throw new IllegalStateException("Transition interdite : " + status + " -> " + cmd.getStatus());
        apply(new OrderStatusChangedEvent(orderId, status, cmd.getStatus()));
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.getNewStatus();
    }
}
