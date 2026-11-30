package ma.enset.customerservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

/** Modèle de lecture (projection) du client, stocké dans MySQL. */
@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {
    @Id
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;
}
