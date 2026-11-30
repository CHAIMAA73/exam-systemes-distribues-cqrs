package ma.enset.customerservice.query.controllers;

import ma.enset.commonapi.customer.CustomerQueries.GetAllCustomersQuery;
import ma.enset.commonapi.customer.CustomerQueries.GetCustomerByIdQuery;
import ma.enset.customerservice.query.entities.Customer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/query/customers")
public class CustomerQueryController {
    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<Customer> customers() {
        return queryGateway.query(new GetAllCustomersQuery(),
                ResponseTypes.multipleInstancesOf(Customer.class)).join();
    }

    @GetMapping("/{id}")
    public Customer customer(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id),
                ResponseTypes.instanceOf(Customer.class)).join();
    }
}
