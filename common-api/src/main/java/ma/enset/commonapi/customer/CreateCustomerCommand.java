package ma.enset.commonapi.customer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.common.BaseCommand;

@Getter @NoArgsConstructor
public class CreateCustomerCommand extends BaseCommand<String> {
    private String name;
    private String address;
    private String email;
    private String phone;

    public CreateCustomerCommand(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name; this.address = address; this.email = email; this.phone = phone;
    }
}
