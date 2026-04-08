import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;

public class BookstoreManager extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField titleField, authorField, priceField, quantityField, searchField;
    private final BookDAO dao = new BookDAO();

    public BookstoreManager() {
        setTitle("Bookstore Management System - Manager");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 5, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Book Info"));

        titleField = new JTextField();
        authorField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        searchField = new JTextField();
        searchField.addActionListener(e -> search());

        form.add(new JLabel("Title"));
        form.add(new JLabel("Author"));
        form.add(new JLabel("Price"));
        form.add(new JLabel("Quantity"));
        form.add(new JLabel("Search"));

        form.add(titleField);
        form.add(authorField);
        form.add(priceField);
        form.add(quantityField);
        form.add(searchField);

        add(form, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID","Title","Author","Price","Quantity"},0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        btns.add(btn("Add", e -> add()));
        btns.add(btn("Update", e -> update()));
        btns.add(btn("Delete", e -> delete()));
        btns.add(btn("Refresh", e -> loadData()));
        btns.add(btn("Search", e -> search()));
        add(btns, BorderLayout.SOUTH);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                titleField.setText(model.getValueAt(r,1).toString());
                authorField.setText(model.getValueAt(r,2).toString());
                priceField.setText(model.getValueAt(r,3).toString());
                quantityField.setText(model.getValueAt(r,4).toString());
            }
        });
    }

    private JButton btn(String t, ActionListener a) {
        JButton b = new JButton(t);
        b.addActionListener(a);
        return b;
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            ResultSet rs = dao.getAll();
            while (rs.next()) {
                model.addRow(new Object[]{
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

    private void clear() {
        titleField.setText("");
        authorField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    private void add() {
        try {
            dao.add(new Book(0,
                    titleField.getText(),
                    authorField.getText(),
                    Double.parseDouble(priceField.getText()),
                    Integer.parseInt(quantityField.getText())
            ));
            loadData();
            clear();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding book");
        }
    }

    private void update() {
        int r = table.getSelectedRow();
        if (r == -1) return;
        try {
            dao.update(new Book(
                    Integer.parseInt(model.getValueAt(r,0).toString()),
                    titleField.getText(),
                    authorField.getText(),
                    Double.parseDouble(priceField.getText()),
                    Integer.parseInt(quantityField.getText())
            ));
            loadData();
            clear();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating book");
        }
    }

    private void delete() {
        int r = table.getSelectedRow();
        if (r == -1) return;
        try {
            dao.delete(Integer.parseInt(model.getValueAt(r,0).toString()));
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting book");
        }
    }

    private void search() {
        String keyword = searchField.getText().toLowerCase();
        for (int i = 0; i < table.getRowCount(); i++) {
            for (int j = 0; j < table.getColumnCount(); j++) {
                String val = model.getValueAt(i, j).toString().toLowerCase();
                table.setRowSelectionAllowed(true);
                if (val.contains(keyword)) {
                    table.setRowSelectionInterval(i, i);
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Not found");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookstoreManager().setVisible(true));
    }
}
