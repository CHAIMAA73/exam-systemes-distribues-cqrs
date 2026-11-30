package ma.enset.commonapi.order;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderLineDTO {
    private String id;
    private String productId;
    private int quantity;
    private double unitPrice;
    /** Remise en pourcentage (ex : 10 = 10 %) */
    private double discount;
}
