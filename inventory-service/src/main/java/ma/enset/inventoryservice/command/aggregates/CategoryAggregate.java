package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.inventory.CategoryCreatedEvent;
import ma.enset.commonapi.inventory.CreateCategoryCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@NoArgsConstructor
public class CategoryAggregate {
    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand cmd) {
        if (cmd.getName() == null || cmd.getName().isBlank())
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        apply(new CategoryCreatedEvent(cmd.getId(), cmd.getName(), cmd.getDescription()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.categoryId = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
    }
}
