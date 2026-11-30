package ma.enset.commonapi.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

@Getter @NoArgsConstructor
public class CategoryCreatedEvent extends BaseEvent<String> {
    private String name;
    private String description;

    public CategoryCreatedEvent(String id, String name, String description) {
        super(id);
        this.name = name; this.description = description;
    }
}
