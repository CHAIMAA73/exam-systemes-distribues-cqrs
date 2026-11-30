package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

@Getter @NoArgsConstructor
public class ChangeProductStateCommand extends BaseCommand<String> {
    private ProductState state;

    public ChangeProductStateCommand(String id, ProductState state) {
        super(id);
        this.state = state;
    }
}
