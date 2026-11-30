package ma.enset.customerservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.commonapi.customer.CustomerCreatedEvent;
import ma.enset.commonapi.customer.CustomerUpdatedEvent;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection : met à jour la base de lecture à partir des événements du domaine. */
@Component
@Slf4j
@Transactional
public class CustomerEventHandler {
    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @ResetHandler
    public void reset() {
        customerRepository.deleteAll();
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("CustomerCreatedEvent reçu : {}", event.getId());
        customerRepository.save(Customer.builder()
                .id(event.getId()).name(event.getName()).address(event.getAddress())
                .email(event.getEmail()).phone(event.getPhone()).build());
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        Customer customer = customerRepository.findById(event.getId()).orElseThrow();
        customer.setName(event.getName());
        customer.setAddress(event.getAddress());
        customer.setEmail(event.getEmail());
        customer.setPhone(event.getPhone());
        customerRepository.save(customer);
    }
}
