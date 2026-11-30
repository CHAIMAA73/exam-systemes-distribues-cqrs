package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

@Getter @NoArgsConstructor
public class CreateCategoryCommand extends BaseCommand<String> {
    private String name;
    private String description;

    public CreateCategoryCommand(String id, String name, String description) {
        super(id);
        this.name = name; this.description = description;
    }
}
