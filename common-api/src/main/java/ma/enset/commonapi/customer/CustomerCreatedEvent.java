package ma.enset.commonapi.customer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseEvent;

@Getter @NoArgsConstructor
public class CustomerCreatedEvent extends BaseEvent<String> {
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerCreatedEvent(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name; this.address = address; this.email = email; this.phone = phone;
    }
}
