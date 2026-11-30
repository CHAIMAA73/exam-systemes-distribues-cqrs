package ma.enset.inventoryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.commonapi.inventory.*;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@Transactional
public class InventoryEventHandler {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryEventHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @ResetHandler
    public void reset() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(Category.builder()
                .id(event.getId()).name(event.getName()).description(event.getDescription()).build());
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        Category category = event.getCategoryId() == null ? null
                : categoryRepository.findById(event.getCategoryId()).orElse(null);
        productRepository.save(Product.builder()
                .id(event.getId()).name(event.getName()).price(event.getPrice())
                .quantity(event.getQuantity()).state(event.getState()).category(category).build());
    }

    @EventHandler
    public void on(ProductStockDecreasedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setQuantity(event.getNewQuantity());
        productRepository.save(product);
        log.info("Stock du produit {} : {} (commande {})", product.getName(), event.getNewQuantity(), event.getOrderId());
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setState(event.getState());
        productRepository.save(product);
    }
}
