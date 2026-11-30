package ma.enset.inventoryservice.query.controllers;

import ma.enset.commonapi.inventory.InventoryQueries.*;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/query")
public class InventoryQueryController {
    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.multipleInstancesOf(Category.class)).join();
    }

    @GetMapping("/categories/{id}/products")
    public List<Product> productsByCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.multipleInstancesOf(Product.class)).join();
    }

    @GetMapping("/products")
    public List<Product> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.multipleInstancesOf(Product.class)).join();
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(Product.class)).join();
    }
}
