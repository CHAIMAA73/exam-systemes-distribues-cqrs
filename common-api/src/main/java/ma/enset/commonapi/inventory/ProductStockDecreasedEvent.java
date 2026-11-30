package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

@Getter @NoArgsConstructor
public class ProductStockDecreasedEvent extends BaseEvent<String> {
    private int quantity;
    private int newQuantity;
    private String orderId;

    public ProductStockDecreasedEvent(String id, int quantity, int newQuantity, String orderId) {
        super(id);
        this.quantity = quantity; this.newQuantity = newQuantity; this.orderId = orderId;
    }
}
