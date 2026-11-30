package ma.enset.commonapi.inventory;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class CategoryRequestDTO {
    private String name;
    private String description;
}
