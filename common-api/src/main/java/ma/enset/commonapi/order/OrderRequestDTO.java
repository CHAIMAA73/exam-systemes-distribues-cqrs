package ma.enset.commonapi.order;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequestDTO {
    private String customerId;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private List<OrderLineDTO> lines;
}
