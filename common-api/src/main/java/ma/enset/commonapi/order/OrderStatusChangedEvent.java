package ma.enset.commonapi.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

@Getter @NoArgsConstructor
public class OrderStatusChangedEvent extends BaseEvent<String> {
    private OrderStatus oldStatus;
    private OrderStatus newStatus;

    public OrderStatusChangedEvent(String id, OrderStatus oldStatus, OrderStatus newStatus) {
        super(id);
        this.oldStatus = oldStatus; this.newStatus = newStatus;
    }
}
