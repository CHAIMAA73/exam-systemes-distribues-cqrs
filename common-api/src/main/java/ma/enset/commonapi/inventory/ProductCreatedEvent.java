package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

@Getter @NoArgsConstructor
public class ProductCreatedEvent extends BaseEvent<String> {
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    public ProductCreatedEvent(String id, String name, double price, int quantity, ProductState state, String categoryId) {
        super(id);
        this.name = name; this.price = price; this.quantity = quantity; this.state = state; this.categoryId = categoryId;
    }
}
