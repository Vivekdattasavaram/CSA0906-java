package canteen;

public class Customer extends Person {
    private String role;

    public Customer(int id, String name, String contact, String role) {
        super(id, name, contact);
        this.role = role;
    }

    @Override
    public String getRole() {
        return role;
    }
}
