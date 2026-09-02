package canteen;

public class FoodItem {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private boolean available;

    public FoodItem(int id, String name, String category, double price, int stock, boolean available) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.available = available;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isAvailable() { return available; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return id + " - " + name + " - ₹" + price + " (Stock: " + stock + ")";
    }
}
