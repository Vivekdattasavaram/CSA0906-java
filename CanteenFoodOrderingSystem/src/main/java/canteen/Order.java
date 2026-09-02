package canteen;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private Customer customer;
    private List<OrderLine> lines = new ArrayList<>();
    private String status = "PLACED";

    public Order(int id, Customer customer) {
        this.id = id;
        this.customer = customer;
    }

    public int getId() { return id; }
    public Customer getCustomer() { return customer; }
    public List<OrderLine> getLines() { return lines; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void addLine(OrderLine line) { lines.add(line); }

    public double calculateTotal() {
        double total = 0;
        for (OrderLine line : lines) total += line.getSubtotal();
        return total;
    }
}
