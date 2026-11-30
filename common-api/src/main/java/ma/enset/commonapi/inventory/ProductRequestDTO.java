package ma.enset.commonapi.inventory;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequestDTO {
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;
}
