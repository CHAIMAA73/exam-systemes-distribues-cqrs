package ma.enset.commonapi.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

@Getter @NoArgsConstructor
public class ChangeOrderStatusCommand extends BaseCommand<String> {
    private OrderStatus status;

    public ChangeOrderStatusCommand(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }
}
