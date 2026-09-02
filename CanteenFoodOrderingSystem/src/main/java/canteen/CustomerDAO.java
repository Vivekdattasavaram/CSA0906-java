package canteen;

import java.sql.*;

public class CustomerDAO {
    public int insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers(name,contact,role) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getContact());
            ps.setString(3, customer.getRole());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Customer findById(int id) throws SQLException {
        String sql = "SELECT customer_id,name,contact,role FROM customers WHERE customer_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Customer(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4));
            }
        }
        return null;
    }
}
