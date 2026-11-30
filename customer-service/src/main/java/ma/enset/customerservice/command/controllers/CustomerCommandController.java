package ma.enset.customerservice.command.controllers;

import ma.enset.commonapi.customer.CreateCustomerCommand;
import ma.enset.commonapi.customer.CustomerRequestDTO;
import ma.enset.commonapi.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.getName(), request.getAddress(), request.getEmail(), request.getPhone()));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id, request.getName(), request.getAddress(), request.getEmail(), request.getPhone()));
    }

    /** Consultation de l'Event Store : historique de tous les événements d'un client. */
    @GetMapping("/eventStore/{id}")
    public Stream<?> eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
