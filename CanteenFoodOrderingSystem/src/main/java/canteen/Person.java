package canteen;

public abstract class Person {
    private int id;
    private String name;
    private String contact;

    protected Person(int id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }

    public abstract String getRole();
}
