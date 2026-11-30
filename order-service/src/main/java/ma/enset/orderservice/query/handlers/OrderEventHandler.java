package ma.enset.orderservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.commonapi.order.OrderCreatedEvent;
import ma.enset.commonapi.order.OrderStatusChangedEvent;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@Transactional
public class OrderEventHandler {
    private final OrderRepository orderRepository;

    public OrderEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @ResetHandler
    public void reset() {
        orderRepository.deleteAll();
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        Order order = Order.builder()
                .id(event.getId()).customerId(event.getCustomerId())
                .orderDate(event.getOrderDate()).deliveryDate(event.getDeliveryDate())
                .deliveryAddress(event.getDeliveryAddress()).status(event.getStatus())
                .total(event.total()).build();
        event.getLines().forEach(l -> order.getLines().add(OrderLine.builder()
                .id(l.getId()).productId(l.getProductId()).quantity(l.getQuantity())
                .unitPrice(l.getUnitPrice()).discount(l.getDiscount()).build()));
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        Order order = orderRepository.findById(event.getId()).orElseThrow();
        order.setStatus(event.getNewStatus());
        orderRepository.save(order);
        log.info("Commande {} : {} -> {}", event.getId(), event.getOldStatus(), event.getNewStatus());
    }
}
