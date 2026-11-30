package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.inventory.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class ProductAggregate {
    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    @CommandHandler
    public ProductAggregate(CreateProductCommand cmd) {
        if (cmd.getPrice() <= 0) throw new IllegalArgumentException("Le prix doit être positif");
        if (cmd.getQuantity() < 0) throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductState state = cmd.getState() != null ? cmd.getState()
                : (cmd.getQuantity() > 0 ? ProductState.DISPONIBLE : ProductState.RUPTURE);
        apply(new ProductCreatedEvent(cmd.getId(), cmd.getName(), cmd.getPrice(), cmd.getQuantity(), state, cmd.getCategoryId()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.getId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.state = event.getState();
        this.categoryId = event.getCategoryId();
    }

    /** Réservation de stock demandée par la saga de commande (Order-Service). */
    @CommandHandler
    public void handle(DecreaseProductStockCommand cmd) {
        if (state != ProductState.DISPONIBLE)
            throw new IllegalStateException("Produit " + name + " non disponible (état : " + state + ")");
        if (cmd.getQuantity() > quantity)
            throw new IllegalStateException("Stock insuffisant pour " + name + " : " + quantity + " < " + cmd.getQuantity());
        int newQuantity = quantity - cmd.getQuantity();
        apply(new ProductStockDecreasedEvent(productId, cmd.getQuantity(), newQuantity, cmd.getOrderId()));
        if (newQuantity == 0) apply(new ProductStateChangedEvent(productId, ProductState.RUPTURE));
    }

    @EventSourcingHandler
    public void on(ProductStockDecreasedEvent event) {
        this.quantity = event.getNewQuantity();
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand cmd) {
        if (cmd.getState() == state) return;
        apply(new ProductStateChangedEvent(productId, cmd.getState()));
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.getState();
    }
}
