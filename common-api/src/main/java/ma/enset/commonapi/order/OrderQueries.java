package ma.enset.commonapi.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public final class OrderQueries {
    private OrderQueries() {}

    @Data @NoArgsConstructor
    public static class GetAllOrdersQuery {}

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class GetOrderByIdQuery { private String id; }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class GetOrdersByCustomerQuery { private String customerId; }
}
