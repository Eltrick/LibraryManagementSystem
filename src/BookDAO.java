import java.sql.*;

public class BookDAO {
    public void add(Book b) throws Exception {
        String sql = "INSERT INTO books(title,author,price,quantity) VALUES(?,?,?,?)";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.title);
            ps.setString(2, b.author);
            ps.setDouble(3, b.price);
            ps.setInt(4, b.quantity);
            ps.executeUpdate();
        }
    }

    public void update(Book b) throws Exception {
        String sql = "UPDATE books SET title=?,author=?,price=?,quantity=? WHERE id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.title);
            ps.setString(2, b.author);
            ps.setDouble(3, b.price);
            ps.setInt(4, b.quantity);
            ps.setInt(5, b.id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ResultSet getAll() throws Exception {
        Connection c = DB.getConnection();
        Statement s = c.createStatement();
        return s.executeQuery("SELECT * FROM books");
    }
}
