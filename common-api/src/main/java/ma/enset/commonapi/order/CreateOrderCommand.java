package ma.enset.commonapi.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

import java.time.LocalDate;
import java.util.List;

@Getter @NoArgsConstructor
public class CreateOrderCommand extends BaseCommand<String> {
    private String customerId;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private List<OrderLineDTO> lines;

    public CreateOrderCommand(String id, String customerId, LocalDate deliveryDate, String deliveryAddress, List<OrderLineDTO> lines) {
        super(id);
        this.customerId = customerId; this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress; this.lines = lines;
    }
}
