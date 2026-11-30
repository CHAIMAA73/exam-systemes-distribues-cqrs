package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

/** Envoyée par la saga de commande pour réserver le stock d'un produit. */
@Getter @NoArgsConstructor
public class DecreaseProductStockCommand extends BaseCommand<String> {
    private int quantity;
    private String orderId;

    public DecreaseProductStockCommand(String productId, int quantity, String orderId) {
        super(productId);
        this.quantity = quantity; this.orderId = orderId;
    }
}
