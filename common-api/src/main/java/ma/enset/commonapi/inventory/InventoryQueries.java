package ma.enset.commonapi.inventory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public final class InventoryQueries {
    private InventoryQueries() {}

    @Data @NoArgsConstructor
    public static class GetAllCategoriesQuery {}

    @Data @NoArgsConstructor
    public static class GetAllProductsQuery {}

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class GetProductByIdQuery { private String id; }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class GetProductsByCategoryQuery { private String categoryId; }
}
