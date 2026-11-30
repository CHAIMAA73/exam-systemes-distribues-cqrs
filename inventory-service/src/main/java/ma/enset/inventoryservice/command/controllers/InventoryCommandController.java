package ma.enset.inventoryservice.command.controllers;

import ma.enset.commonapi.inventory.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands")
public class InventoryCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public InventoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/categories/create")
    public CompletableFuture<String> createCategory(@RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(),
                request.getName(), request.getDescription()));
    }

    @PostMapping("/products/create")
    public CompletableFuture<String> createProduct(@RequestBody ProductRequestDTO request) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(),
                request.getName(), request.getPrice(), request.getQuantity(), request.getState(), request.getCategoryId()));
    }

    @PutMapping("/products/{id}/state/{state}")
    public CompletableFuture<Void> changeState(@PathVariable String id, @PathVariable ProductState state) {
        return commandGateway.send(new ChangeProductStateCommand(id, state));
    }

    @GetMapping("/eventStore/{id}")
    public Stream<?> eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
