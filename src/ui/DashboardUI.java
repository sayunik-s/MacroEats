package ui;

import service.MealService;
import service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.ResultSet;

public class DashboardUI extends JFrame {

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public DashboardUI() {
        setIconImage(getEmptyIcon());
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // ================= TOP NAV BAR =================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.decode("#1F1F1F"));
        topBar.setPreferredSize(new Dimension(1100, 60));

        JLabel lblLogo = new JLabel("   MACROeats");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Poppins", Font.BOLD, 22));
        topBar.add(lblLogo, BorderLayout.WEST);

        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 18));
        menuPanel.setOpaque(false);

        JLabel lblDash = new JLabel("Dashboard");
        JLabel lblMeals = new JLabel("Meals");
        JLabel lblOrders = new JLabel("Orders");

        Font menuFont = new Font("Poppins", Font.BOLD, 18);
        lblDash.setFont(menuFont);
        lblMeals.setFont(menuFont);
        lblOrders.setFont(menuFont);

        // Highlight "Dashboard"
        lblDash.setForeground(Color.decode("#00FF88"));
        lblMeals.setForeground(Color.WHITE);
        lblOrders.setForeground(Color.WHITE);

        // Navigation Links
        lblMeals.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblMeals.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new MealsUI();
                dispose();
            }
        });

        lblOrders.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblOrders.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e){
                new OrderUI();
                dispose();
            }
        });

        menuPanel.add(lblDash);
        menuPanel.add(lblMeals);
        menuPanel.add(lblOrders);
        topBar.add(menuPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ================= MAIN CONTENT =================
        JPanel content = new JPanel(null);
        content.setBackground(Color.WHITE);
        add(content, BorderLayout.CENTER);

        // --- 1. Fetch Real Data from DB ---
        int totalMeals = MealService.getMealCount();
        int totalOrders = OrderService.getTotalOrderCount();
        double todayEarns = OrderService.getTodayEarnings();

        // --- 2. Summary Cards ---
        // Cards arranged horizontally
        content.add(createCard("Total Meals", String.format("%02d", totalMeals), 50));
        content.add(createCard("Total Orders", String.format("%02d", totalOrders), 280));
        content.add(createCard("Today Earns", "LKR " + todayEarns, 510));

        // Place Order Button (Quick Access)
        JButton btnPlaceOrder = new JButton("+ New Order");
        btnPlaceOrder.setBounds(850, 105, 180, 50);
        btnPlaceOrder.setBackground(Color.decode("#00FF88"));
        btnPlaceOrder.setForeground(Color.BLACK); // Black text on bright green
        btnPlaceOrder.setFont(new Font("Space Grotesk", Font.BOLD, 16));
        btnPlaceOrder.setFocusPainted(false);
        btnPlaceOrder.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPlaceOrder.addActionListener(e -> {
            new OrderUI();
            dispose();
        });
        content.add(btnPlaceOrder);

        // --- 3. Recent Transactions Table Section ---
        JLabel lblTableTitle = new JLabel("Recent Transactions");
        lblTableTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        lblTableTitle.setBounds(50, 210, 300, 30);
        content.add(lblTableTitle);

        // Table Setup
        String[] columns = {"ID", "Table No", "Meal Name", "Price (LKR)", "Date & Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        transactionTable = new JTable(tableModel);
        styleTable(transactionTable); // Helper method for styling

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBounds(50, 250, 980, 320); // Large central table
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        content.add(scrollPane);

        // Load data into table
        loadTransactionData();

        setVisible(true);
    }

    // --- Helper: Create Summary Card ---
    private JPanel createCard(String title, String value, int x) {
        JPanel card = new JPanel(null);
        card.setBounds(x, 40, 200, 100);
        card.setBackground(Color.decode("#1F1F1F"));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.decode("#AAAAAA")); // Lighter grey text
        lblTitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        lblTitle.setBounds(15, 15, 150, 20);

        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Space Grotesk", Font.BOLD, 24)); // Space Grotesk for numbers
        lblValue.setBounds(15, 45, 170, 40);

        card.add(lblTitle);
        card.add(lblValue);
        return card;
    }

    // --- Helper: Load Data ---
    private void loadTransactionData() {
        try {
            ResultSet rs = OrderService.getAllOrders();
            tableModel.setRowCount(0); // Clear existing

            while(rs != null && rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getString("table_no"),
                        rs.getString("meal_name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("order_date")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Helper: Style the Table ---
    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Poppins", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(Color.decode("#E0F7FA"));

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(Color.decode("#1F1F1F"));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Poppins", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 40));

        // Center Align Cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private Image getEmptyIcon() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }
}