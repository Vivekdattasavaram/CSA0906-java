package canteen;

import java.sql.*;
import java.util.*;

public class FoodDAO {

    public List<FoodItem> getAll() throws SQLException {
        List<FoodItem> list = new ArrayList<>();
        String sql = "SELECT food_id,name,category,price,stock,available FROM food_items ORDER BY food_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new FoodItem(rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getDouble(4), rs.getInt(5), rs.getBoolean(6)));
            }
        }
        return list;
    }

    public int insert(FoodItem f) throws SQLException {
        String sql = "INSERT INTO food_items(name,category,price,stock,available) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getCategory());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getStock());
            ps.setBoolean(5, f.isAvailable());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void update(FoodItem f) throws SQLException {
        String sql = "UPDATE food_items SET name=?,category=?,price=?,stock=?,available=? WHERE food_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getCategory());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getStock());
            ps.setBoolean(5, f.isAvailable());
            ps.setInt(6, f.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM food_items WHERE food_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
