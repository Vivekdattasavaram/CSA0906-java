package canteen;

public class OrderLine {
    private FoodItem item;
    private int quantity;

    public OrderLine(FoodItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public FoodItem getItem() { return item; }
    public int getQuantity() { return quantity; }

    public double getSubtotal() {
        return item.getPrice() * quantity;
    }
}
