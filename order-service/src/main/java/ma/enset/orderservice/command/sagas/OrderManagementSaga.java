package ma.enset.orderservice.command.sagas;

import lombok.extern.slf4j.Slf4j;
import ma.enset.commonapi.inventory.DecreaseProductStockCommand;
import ma.enset.commonapi.order.ChangeOrderStatusCommand;
import ma.enset.commonapi.order.OrderCreatedEvent;
import ma.enset.commonapi.order.OrderLineDTO;
import ma.enset.commonapi.order.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Saga d'orchestration : à la création d'une commande, réserve le stock de chaque produit
 * dans Inventory-Service (via le bus de commandes d'Axon Server), puis active ou abandonne la commande.
 */
@Saga
@Slf4j
public class OrderManagementSaga {
    @Autowired
    private transient CommandGateway commandGateway;

    @StartSaga
    @EndSaga
    @SagaEventHandler(associationProperty = "id")
    public void on(OrderCreatedEvent event) {
        log.info("Saga démarrée pour la commande {}", event.getId());
        try {
            for (OrderLineDTO line : event.getLines()) {
                commandGateway.sendAndWait(new DecreaseProductStockCommand(line.getProductId(), line.getQuantity(), event.getId()));
            }
            commandGateway.send(new ChangeOrderStatusCommand(event.getId(), OrderStatus.ACTIVATED));
        } catch (Exception e) {
            log.warn("Réservation de stock impossible pour la commande {} : {}", event.getId(), e.getMessage());
            commandGateway.send(new ChangeOrderStatusCommand(event.getId(), OrderStatus.ABANDONED));
        }
        SagaLifecycle.end();
    }
}
