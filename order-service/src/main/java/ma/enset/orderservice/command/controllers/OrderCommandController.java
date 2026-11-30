package ma.enset.orderservice.command.controllers;

import ma.enset.commonapi.order.ChangeOrderStatusCommand;
import ma.enset.commonapi.order.CreateOrderCommand;
import ma.enset.commonapi.order.OrderRequestDTO;
import ma.enset.commonapi.order.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody OrderRequestDTO request) {
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(),
                request.getCustomerId(), request.getDeliveryDate(), request.getDeliveryAddress(), request.getLines()));
    }

    @PutMapping("/{id}/status/{status}")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @PathVariable OrderStatus status) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, status));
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
