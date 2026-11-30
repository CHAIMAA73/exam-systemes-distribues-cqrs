package ma.enset.commonapi.customer;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerRequestDTO {
    private String name;
    private String address;
    private String email;
    private String phone;
}
