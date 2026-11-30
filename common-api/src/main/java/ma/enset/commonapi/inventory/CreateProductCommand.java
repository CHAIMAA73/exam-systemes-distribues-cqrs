package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

@Getter @NoArgsConstructor
public class CreateProductCommand extends BaseCommand<String> {
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    public CreateProductCommand(String id, String name, double price, int quantity, ProductState state, String categoryId) {
        super(id);
        this.name = name; this.price = price; this.quantity = quantity; this.state = state; this.categoryId = categoryId;
    }
}
