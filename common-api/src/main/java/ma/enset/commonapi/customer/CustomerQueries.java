package ma.enset.commonapi.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Requêtes (Query side) du micro-service Customer-Service. */
public final class CustomerQueries {
    private CustomerQueries() {}

    @Data @NoArgsConstructor
    public static class GetAllCustomersQuery {}

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class GetCustomerByIdQuery { private String id; }
}
