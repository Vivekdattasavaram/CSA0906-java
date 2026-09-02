package canteen;

public class Bill {
    private final Order order;

    public Bill(Order order) {
        this.order = order;
    }

    public double getTotal() {
        return order.calculateTotal();
    }

    public String printBill() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== CANTEEN BILL ==========\n");
        sb.append("Order ID: ").append(order.getId()).append("\n");
        sb.append("Customer: ").append(order.getCustomer().getName()).append("\n");
        sb.append("----------------------------------\n");
        for (OrderLine line : order.getLines()) {
            sb.append(String.format("%-20s %3d  ₹%.2f%n",
                    line.getItem().getName(), line.getQuantity(), line.getSubtotal()));
        }
        sb.append("----------------------------------\n");
        sb.append(String.format("TOTAL: ₹%.2f%n", getTotal()));
        sb.append("Status: ").append(order.getStatus()).append("\n");
        sb.append("==================================\n");
        return sb.toString();
    }
}
