package ma.enset.customerservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.customer.CreateCustomerCommand;
import ma.enset.commonapi.customer.CustomerCreatedEvent;
import ma.enset.commonapi.customer.CustomerUpdatedEvent;
import ma.enset.commonapi.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Agrégat Client (partie Command).
 * L'état n'est jamais persisté directement : il est reconstruit à partir des événements (Event Sourcing).
 */
@Aggregate
@NoArgsConstructor
public class CustomerAggregate {
    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand cmd) {
        validate(cmd.getName(), cmd.getEmail());
        apply(new CustomerCreatedEvent(cmd.getId(), cmd.getName(), cmd.getAddress(), cmd.getEmail(), cmd.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.getId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand cmd) {
        validate(cmd.getName(), cmd.getEmail());
        apply(new CustomerUpdatedEvent(cmd.getId(), cmd.getName(), cmd.getAddress(), cmd.getEmail(), cmd.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    private void validate(String name, String email) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Adresse mail invalide");
    }
}
