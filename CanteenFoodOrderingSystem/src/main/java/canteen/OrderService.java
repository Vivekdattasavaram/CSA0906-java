package canteen;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class OrderService {
    private final Map<Integer, FoodItem> cache = new HashMap<>();
    private final Set<Integer> activeOrders = new HashSet<>();

    public synchronized void refreshFoodCache() throws SQLException {
        cache.clear();
        for (FoodItem f : new FoodDAO().getAll()) cache.put(f.getId(), f);
    }

    // Synchronization prevents two concurrent orders from consuming the same stock.
    public synchronized int placeOrder(Customer customer, List<OrderLine> lines)
            throws SQLException, AppException {

        if (lines == null || lines.isEmpty()) throw new AppException("Order must contain at least one item.");

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                // Lock selected rows until this transaction completes.
                Map<Integer, Integer> quantities = new HashMap<>();
                for (OrderLine line : lines) {
                    if (line.getQuantity() <= 0) throw new AppException("Quantity must be greater than zero.");
                    quantities.merge(line.getItem().getId(), line.getQuantity(), Integer::sum);
                }

                Map<Integer, FoodItem> current = new HashMap<>();
                for (Integer id : quantities.keySet()) {
                    String q = "SELECT food_id,name,category,price,stock,available FROM food_items WHERE food_id=? FOR UPDATE";
                    try (PreparedStatement ps = c.prepareStatement(q)) {
                        ps.setInt(1, id);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new AppException("Food item not found: " + id);
                            FoodItem f = new FoodItem(rs.getInt(1),rs.getString(2),rs.getString(3),
                                    rs.getDouble(4),rs.getInt(5),rs.getBoolean(6));
                            if (!f.isAvailable()) throw new AppException(f.getName() + " is unavailable.");
                            if (f.getStock() < quantities.get(id))
                                throw new InsufficientStockException("Insufficient stock for " + f.getName());
                            current.put(id, f);
                        }
                    }
                }

                double total = 0;
                for (OrderLine line : lines) total += current.get(line.getItem().getId()).getPrice() * line.getQuantity();

                String orderSql = "INSERT INTO orders(customer_id,status,total) VALUES(?,?,?)";
                int orderId;
                try (PreparedStatement ps = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, customer.getId());
                    ps.setString(2, "PLACED");
                    ps.setDouble(3, total);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Could not create order.");
                        orderId = rs.getInt(1);
                    }
                }

                String itemSql = "INSERT INTO order_items(order_id,food_id,quantity,unit_price,subtotal) VALUES(?,?,?,?,?)";
                String stockSql = "UPDATE food_items SET stock=stock-?, available=CASE WHEN stock-? <= 0 THEN FALSE ELSE available END WHERE food_id=?";

                try (PreparedStatement itemPs = c.prepareStatement(itemSql);
                     PreparedStatement stockPs = c.prepareStatement(stockSql)) {
                    for (OrderLine line : lines) {
                        FoodItem f = current.get(line.getItem().getId());
                        int qty = line.getQuantity();
                        itemPs.setInt(1, orderId);
                        itemPs.setInt(2, f.getId());
                        itemPs.setInt(3, qty);
                        itemPs.setDouble(4, f.getPrice());
                        itemPs.setDouble(5, f.getPrice() * qty);
                        itemPs.addBatch();

                        stockPs.setInt(1, qty);
                        stockPs.setInt(2, qty);
                        stockPs.setInt(3, f.getId());
                        stockPs.addBatch();
                    }
                    itemPs.executeBatch();
                    stockPs.executeBatch();
                }

                c.commit();
                activeOrders.add(orderId);
                return orderId;
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof AppException ae) throw ae;
                if (ex instanceof SQLException se) throw se;
                throw new SQLException(ex);
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public void processOrdersConcurrently(List<Runnable> jobs) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(2, Math.min(4, jobs.size())));
        for (Runnable job : jobs) pool.submit(job);
        pool.shutdown();
    }

    public Map<Integer, FoodItem> getCache() {
        return new HashMap<>(cache);
    }

    public Set<Integer> getActiveOrders() {
        return new HashSet<>(activeOrders);
    }
}
