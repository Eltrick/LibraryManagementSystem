import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class BookstoreCashier extends JFrame {
    private DefaultTableModel bookModel, cartModel;
    private JTable bookTable, cartTable;
    private JTextField searchField;
    private JLabel totalLabel;
    BookDAO dao = new BookDAO();

    public BookstoreCashier() {
        setTitle("Bookstore Management System - Cashier");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadBooks();
    }

    private JButton btn(String t, ActionListener a) {
        JButton b = new JButton(t);
        b.addActionListener(a);
        return b;
    }

    private void search() {
        String keyword = searchField.getText().toLowerCase();
        for (int i = 0; i < bookTable.getRowCount(); i++) {
            for (int j = 0; j < bookTable.getColumnCount(); j++) {
                String val = bookModel.getValueAt(i, j).toString().toLowerCase();
                bookTable.setRowSelectionAllowed(true);
                if (val.contains(keyword)) {
                    bookTable.setRowSelectionInterval(i, i);
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Not found");
    }

    private void initUI() {
        setLayout(new BorderLayout());

        bookModel = new DefaultTableModel(new String[]{"ID","Title","Author","Price","Qty"},0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(bookModel);
        bookTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                addToCart();
            }
        });

        JPanel searchPanel = new JPanel();
        searchField = new JTextField(15);
        searchField.addActionListener(_ -> search());
        searchPanel.add(new JLabel("Search"));
        searchPanel.add(searchField);
        searchPanel.add(btn("Search", _ -> search()));

        add(searchPanel, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Books"));
        left.add(new JScrollPane(bookTable));

        cartModel = new DefaultTableModel(new String[]{"Book ID","Title","Qty","Price","Subtotal"},0);
        cartTable = new JTable(cartModel);

        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Cart / Order"));
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartBottom = new JPanel();
        JButton refresh = new JButton("Refresh");
        JButton addToCart = new JButton("Add to Cart");
        JButton checkout = new JButton("Checkout");
        totalLabel = new JLabel("Total: 0");

        cartBottom.add(refresh);
        cartBottom.add(addToCart);
        cartBottom.add(checkout);
        cartBottom.add(totalLabel);

        right.add(cartBottom, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        left.setPreferredSize(new Dimension(500, 600));

        refresh.addActionListener(_ -> loadBooks());
        addToCart.addActionListener(_ -> addToCart());
        checkout.addActionListener(_ -> checkout());
    }

    private void loadBooks() {
        try {
            bookModel.setRowCount(0);
            ResultSet rs = dao.getAll();
            while (rs.next()) {
                bookModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addToCart() {
        int row = bookTable.getSelectedRow();
        if (row == -1) return;

        int bookId = (int) bookModel.getValueAt(row, 0);
        String title = bookModel.getValueAt(row, 1).toString();
        double price = (double) bookModel.getValueAt(row, 3);
        int stock = (int) bookModel.getValueAt(row, 4);

        if (stock <= 0) {
            JOptionPane.showMessageDialog(this, "Out of stock");
            return;
        }

        String qtyStr = JOptionPane.showInputDialog("Enter quantity:");
        int qty = Integer.parseInt(qtyStr);

        if (qty > stock) {
            JOptionPane.showMessageDialog(this, "Not enough stock");
            return;
        }

        double subtotal = price * qty;

        cartModel.addRow(new Object[]{bookId, title, qty, price, subtotal});
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += (double) cartModel.getValueAt(i, 4);
        }
        totalLabel.setText("Total: " + total);
    }

    private void checkout() {
        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);

            double total = 0;
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                total += (double) cartModel.getValueAt(i, 4);
            }

            PreparedStatement psOrder = c.prepareStatement("INSERT INTO orders(total) VALUES(?)", Statement.RETURN_GENERATED_KEYS);
            psOrder.setDouble(1, total);
            psOrder.executeUpdate();

            ResultSet keys = psOrder.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int bookId = (int) cartModel.getValueAt(i, 0);
                int qty = (int) cartModel.getValueAt(i, 2);
                double price = (double) cartModel.getValueAt(i, 3);

                PreparedStatement psItem = c.prepareStatement(
                        "INSERT INTO order_items(order_id,book_id,quantity,price) VALUES(?,?,?,?)");
                psItem.setInt(1, orderId);
                psItem.setInt(2, bookId);
                psItem.setInt(3, qty);
                psItem.setDouble(4, price);
                psItem.executeUpdate();

                PreparedStatement psUpdate = c.prepareStatement(
                        "UPDATE books SET quantity = quantity - ? WHERE id=?");
                psUpdate.setInt(1, qty);
                psUpdate.setInt(2, bookId);
                psUpdate.executeUpdate();
            }

            c.commit();

            JOptionPane.showMessageDialog(this, "Order placed successfully!");
            cartModel.setRowCount(0);
            updateTotal();
            loadBooks();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Checkout failed");
        }
    }

    static void main() {
        SwingUtilities.invokeLater(() -> new BookstoreCashier().setVisible(true));
    }
}
