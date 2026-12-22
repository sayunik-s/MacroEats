package ui;

import service.MealService;
import service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.ResultSet;

public class OrderUI extends JFrame {

    private JTable mealTable, orderTable;
    private DefaultTableModel mealModel, orderModel;
    private JTextField txtTableNo;
    private JLabel lblTotal;
    private double total = 0;

    public OrderUI() {
        setIconImage(getEmptyIcon());
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // ---------- TOP BAR ----------
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.decode("#1F1F1F"));
        topBar.setPreferredSize(new Dimension(1100, 60));

        JLabel lblLogo = new JLabel("   MACROeats");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Poppins", Font.BOLD, 22));
        topBar.add(lblLogo, BorderLayout.WEST);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 18));
        menu.setOpaque(false);

        JLabel lblDash = navLabel("Dashboard", () -> { new DashboardUI(); dispose(); });
        JLabel lblMeals = navLabel("Meals", () -> { new MealsUI(); dispose(); });
        JLabel lblOrders = new JLabel("Orders");
        lblOrders.setForeground(Color.decode("#00FF88"));
        lblOrders.setFont(new Font("Poppins", Font.BOLD, 18));

        menu.add(lblDash);
        menu.add(lblMeals);
        menu.add(lblOrders);

        topBar.add(menu, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ---------- MAIN CONTENT ----------
        JPanel content = new JPanel(null);
        content.setBackground(Color.WHITE);
        add(content, BorderLayout.CENTER);

        // --- LEFT SIDE: MEAL SELECTION ---
        JLabel lblTitle = new JLabel("Select Meals");
        lblTitle.setFont(new Font("Poppins", Font.BOLD, 18));
        lblTitle.setBounds(50, 20, 200, 30);
        content.add(lblTitle);

        // Model now holds 7 columns (4 are hidden macros)
        // Indexes: 0=No, 1=Name, 2=Price, 3=Cal, 4=Prot, 5=Carbs, 6=Fats
        mealModel = new DefaultTableModel(new String[]{"Meal No", "Name", "Price", "Cal", "Prot", "Carbs", "Fats"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        mealTable = new JTable(mealModel);
        mealTable.setRowHeight(28);

        // Hide Macro Columns from View (optional, but cleaner UI)
        // Note: Data is still there, just not visible in the table column
        // If you want to see them, comment out these lines
        hideColumn(mealTable, 3);
        hideColumn(mealTable, 4);
        hideColumn(mealTable, 5);
        hideColumn(mealTable, 6);

        loadMeals();

        mealTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = mealTable.getSelectedRow();
                // Get all data
                String no = mealModel.getValueAt(r, 0).toString();
                String name = mealModel.getValueAt(r, 1).toString();
                double price = Double.parseDouble(mealModel.getValueAt(r, 2).toString());
                int cal = Integer.parseInt(mealModel.getValueAt(r, 3).toString());
                double prot = Double.parseDouble(mealModel.getValueAt(r, 4).toString());
                double carbs = Double.parseDouble(mealModel.getValueAt(r, 5).toString());
                double fats = Double.parseDouble(mealModel.getValueAt(r, 6).toString());

                // Add to Order Cart
                orderModel.addRow(new Object[]{no, name, price, cal, prot, carbs, fats});

                updateTotal(price);
            }
        });

        JScrollPane sp1 = new JScrollPane(mealTable);
        sp1.setBounds(50, 60, 450, 400);
        content.add(sp1);

        // --- RIGHT SIDE: ORDER CART ---
        JLabel lblCart = new JLabel("Current Order (Table No)");
        lblCart.setFont(new Font("Poppins", Font.BOLD, 18));
        lblCart.setBounds(550, 20, 250, 30);
        content.add(lblCart);

        txtTableNo = new JTextField();
        txtTableNo.setBounds(800, 20, 100, 30);
        txtTableNo.setFont(new Font("Poppins", Font.PLAIN, 14));
        content.add(txtTableNo);

        // Cart Model also needs 7 columns to store data for calculation
        orderModel = new DefaultTableModel(new String[]{"Meal No", "Name", "Price", "Cal", "Prot", "Carbs", "Fats"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        orderTable = new JTable(orderModel);
        orderTable.setRowHeight(28);

        // Hide macros in cart view too
        hideColumn(orderTable, 3);
        hideColumn(orderTable, 4);
        hideColumn(orderTable, 5);
        hideColumn(orderTable, 6);

        JScrollPane sp2 = new JScrollPane(orderTable);
        sp2.setBounds(550, 60, 450, 300);
        content.add(sp2);

        // --- TOTAL LABEL ---
        lblTotal = new JLabel("Total: LKR 0.0");
        lblTotal.setFont(new Font("Poppins", Font.BOLD, 22));
        lblTotal.setBounds(550, 380, 300, 30);
        lblTotal.setForeground(Color.decode("#E74C3C"));
        content.add(lblTotal);

        // --- BUTTONS ---

        // 1. Remove Button
        JButton btnRemove = new JButton("Remove Selected");
        btnRemove.setBounds(550, 430, 200, 40);
        btnRemove.setBackground(Color.decode("#E74C3C"));
        btnRemove.setForeground(Color.WHITE);
        btnRemove.setFocusPainted(false);
        btnRemove.setFont(new Font("Space Grotesk", Font.BOLD, 14));

        btnRemove.addActionListener(e -> {
            int selectedRow = orderTable.getSelectedRow();
            if (selectedRow != -1) {
                double priceToRemove = Double.parseDouble(orderModel.getValueAt(selectedRow, 2).toString());
                orderModel.removeRow(selectedRow);
                updateTotal(-priceToRemove);
            } else {
                JOptionPane.showMessageDialog(null, "Select an item to remove.");
            }
        });
        content.add(btnRemove);

        // 2. Confirm Button
        JButton btnPlaceOrder = new JButton("Confirm & Print Bill");
        btnPlaceOrder.setBounds(780, 430, 220, 40);
        btnPlaceOrder.setBackground(Color.decode("#1F1F1F"));
        btnPlaceOrder.setForeground(Color.WHITE);
        btnPlaceOrder.setFocusPainted(false);
        btnPlaceOrder.setFont(new Font("Space Grotesk", Font.BOLD, 14));

        btnPlaceOrder.addActionListener(e -> saveOrderToDB());
        content.add(btnPlaceOrder);

        setVisible(true);
    }

    // --- HELPER METHODS ---

    private void loadMeals() {
        try {
            ResultSet rs = MealService.getAllMeals();
            while (rs != null && rs.next()) {
                mealModel.addRow(new Object[]{
                        rs.getString("meal_no"),
                        rs.getString("meal_name"),
                        rs.getDouble("price"),
                        rs.getInt("calories"),
                        rs.getDouble("protein"),
                        rs.getDouble("carbs"),
                        rs.getDouble("fats")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateTotal(double amount) {
        total += amount;
        total = Math.round(total * 100.0) / 100.0; // Round to 2 decimals
        lblTotal.setText("Total: LKR " + total);
    }

    private void saveOrderToDB() {
        String tableNo = txtTableNo.getText();
        if(tableNo.isEmpty() || orderModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Enter Table No and add items!");
            return;
        }

        // Variables for Total Macros
        int sumCal = 0;
        double sumProt = 0;
        double sumCarbs = 0;
        double sumFats = 0;

        for(int i=0; i<orderModel.getRowCount(); i++) {
            // Get data
            String mNo = orderModel.getValueAt(i, 0).toString();
            String mName = orderModel.getValueAt(i, 1).toString();
            double price = Double.parseDouble(orderModel.getValueAt(i, 2).toString());

            // Add to macro sums
            sumCal += Integer.parseInt(orderModel.getValueAt(i, 3).toString());
            sumProt += Double.parseDouble(orderModel.getValueAt(i, 4).toString());
            sumCarbs += Double.parseDouble(orderModel.getValueAt(i, 5).toString());
            sumFats += Double.parseDouble(orderModel.getValueAt(i, 6).toString());

            // Save to DB
            OrderService.saveOrder(tableNo, mNo, mName, price);
        }

        // Generate Detailed PDF
        OrderService.generateBillPDF(tableNo, orderModel, total, sumCal, sumProt, sumCarbs, sumFats);

        JOptionPane.showMessageDialog(this, "Order Placed! Bill Generated for Table " + tableNo);

        // Reset
        orderModel.setRowCount(0);
        total = 0;
        lblTotal.setText("Total: LKR 0.0");
        txtTableNo.setText("");
    }

    // Hide a column visually but keep data in model
    private void hideColumn(JTable table, int index) {
        table.getColumnModel().getColumn(index).setMinWidth(0);
        table.getColumnModel().getColumn(index).setMaxWidth(0);
        table.getColumnModel().getColumn(index).setWidth(0);
    }

    private JLabel navLabel(String text, Runnable action) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Poppins", Font.BOLD, 18));
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return lbl;
    }

    private Image getEmptyIcon() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }
}