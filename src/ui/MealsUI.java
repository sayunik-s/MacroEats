package ui;

import service.MealService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.ResultSet;
import java.time.LocalDate;

// iText (PDF)
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class MealsUI extends JFrame {

    // ================= FIELDS =================
    private JTextField txtMealNo, txtName, txtProtein, txtCarbs, txtFats, txtCalories, txtPrice;
    private JLabel lblPhotoPreview;
    private String selectedImagePath;

    private JTable mealTable;
    private DefaultTableModel tableModel;

    // ================= CONSTRUCTOR =================
    public MealsUI() {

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
        lblLogo.setFont(new java.awt.Font("Poppins", java.awt.Font.BOLD, 22));
        topBar.add(lblLogo, BorderLayout.WEST);

        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 18));
        menuPanel.setOpaque(false);

        JLabel lblDash = new JLabel("Dashboard");
        JLabel lblMeals = new JLabel("Meals");
        JLabel lblOrders = new JLabel("Orders");

        java.awt.Font menuFont = new java.awt.Font("Poppins", java.awt.Font.BOLD, 18);
        lblDash.setFont(menuFont);
        lblMeals.setFont(menuFont);
        lblOrders.setFont(menuFont);

        lblDash.setForeground(Color.WHITE);
        lblMeals.setForeground(Color.decode("#00FF88"));
        lblOrders.setForeground(Color.WHITE);

        lblDash.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblDash.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new DashboardUI();
                dispose();
            }
        });

        lblOrders.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblOrders.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new OrderUI();
                dispose();
            }
        });

        menuPanel.add(lblDash);
        menuPanel.add(lblMeals);
        menuPanel.add(lblOrders);
        topBar.add(menuPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // ---------- MAIN CONTENT ----------
        JPanel content = new JPanel(null);
        content.setBackground(Color.WHITE);
        add(content, BorderLayout.CENTER);

        JLabel lblTitle = new JLabel("Add New Meal");
        lblTitle.setFont(new java.awt.Font("Poppins", java.awt.Font.BOLD, 20));
        lblTitle.setBounds(50, 20, 250, 30);
        content.add(lblTitle);

        createLabel("Meal NO", 50, 70, content);
        txtMealNo = createTextField(50, 95, 300, content);

        createLabel("Meal Name", 50, 135, content);
        txtName = createTextField(50, 160, 300, content);

        createLabel("Protein / Carbs / Fats (g)", 50, 200, content);
        txtProtein = createTextField(50, 225, 90, content);
        txtCarbs = createTextField(155, 225, 90, content);
        txtFats = createTextField(260, 225, 90, content);

        createLabel("Total Calories", 50, 265, content);
        txtCalories = createTextField(50, 290, 300, content);

        createLabel("Price (LKR)", 50, 330, content);
        txtPrice = createTextField(50, 355, 300, content);

        createLabel("Add Photo", 50, 400, content);
        lblPhotoPreview = new JLabel("No Image", SwingConstants.CENTER);
        lblPhotoPreview.setBounds(50, 425, 120, 90);
        lblPhotoPreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        content.add(lblPhotoPreview);

        JButton btnBrowse = new JButton("Browse");
        btnBrowse.setBounds(180, 455, 100, 30);
        btnBrowse.addActionListener(e -> chooseImage());
        content.add(btnBrowse);

        JButton btnAdd = new JButton("ADD");
        btnAdd.setBounds(400, 95, 110, 40);
        styleButton(btnAdd, "#1F1F1F");
        btnAdd.addActionListener(e -> addMeal());
        content.add(btnAdd);

        JButton btnDelete = new JButton("DELETE");
        btnDelete.setBounds(400, 150, 110, 40);
        styleButton(btnDelete, "#E74C3C");
        btnDelete.addActionListener(e -> deleteMeal());
        content.add(btnDelete);

        JButton btnPrint = new JButton("PRINT");
        btnPrint.setBounds(400, 205, 110, 40);
        styleButton(btnPrint, "#1F1F1F");
        btnPrint.addActionListener(e -> printPDF());
        content.add(btnPrint);

        JButton btnUpdate = new JButton("UPDATE");
        btnUpdate.setBounds(400, 260, 110, 40);
        styleButton(btnUpdate, "#F39C12");
        btnUpdate.addActionListener(e -> updateMeal());
        content.add(btnUpdate);

        // ---------- TABLE ----------
        tableModel = new DefaultTableModel(
                new String[]{"Meal No", "Name", "Macros", "Calories", "Price"}, 0
        );
        mealTable = new JTable(tableModel);
        mealTable.setRowHeight(30);

        mealTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = mealTable.getSelectedRow();
                txtMealNo.setText(tableModel.getValueAt(r, 0).toString());
                txtName.setText(tableModel.getValueAt(r, 1).toString());

                String[] m = tableModel.getValueAt(r, 2).toString().split("/");
                txtProtein.setText(m[0]);
                txtCarbs.setText(m[1]);
                txtFats.setText(m[2]);

                txtCalories.setText(tableModel.getValueAt(r, 3).toString());
                txtPrice.setText(tableModel.getValueAt(r, 4).toString());
            }
        });

        JScrollPane sp = new JScrollPane(mealTable);
        sp.setBounds(540, 20, 520, 520);
        content.add(sp);

        loadTable();
        setVisible(true);
    }

    //PDF
    private void printPDF() {
        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("Meals_Report.pdf"));
            doc.open();

            com.itextpdf.text.Image logo =
                    com.itextpdf.text.Image.getInstance("resources/pics/logo.png");
            logo.scaleToFit(80, 80);
            doc.add(logo);

            com.itextpdf.text.Font titleFont =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            18,
                            com.itextpdf.text.Font.BOLD
                    );

            Paragraph title = new Paragraph("Meals Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            doc.add(new Paragraph("Date: " + LocalDate.now()));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            String[] headers = {"Meal No", "Name", "Macros", "Calories", "Price"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            ResultSet rs = MealService.getAllMeals();
            while (rs != null && rs.next()) {
                table.addCell(rs.getString("meal_no"));
                table.addCell(rs.getString("meal_name"));
                table.addCell(
                        rs.getDouble("protein") + "/" +
                                rs.getDouble("carbs") + "/" +
                                rs.getDouble("fats")
                );
                table.addCell(String.valueOf(rs.getInt("calories")));
                table.addCell(String.valueOf(rs.getDouble("price")));
            }

            doc.add(table);
            doc.close();

            JOptionPane.showMessageDialog(this, "PDF Generated Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "PDF Error");
        }
    }

    //DB ACTIONS
    private void addMeal() {
        try {
            if (MealService.addMeal(
                    txtMealNo.getText(),
                    txtName.getText(),
                    Double.parseDouble(txtProtein.getText()),
                    Double.parseDouble(txtCarbs.getText()),
                    Double.parseDouble(txtFats.getText()),
                    Integer.parseInt(txtCalories.getText()),
                    Double.parseDouble(txtPrice.getText()),
                    selectedImagePath
            )) {
                JOptionPane.showMessageDialog(this, "Meal Added!");
                loadTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Meal NO already exists!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Input");
        }
    }

    private void deleteMeal() {
        if (MealService.deleteMeal(txtMealNo.getText())) {
            JOptionPane.showMessageDialog(this, "Meal Deleted!");
            loadTable();
            clearForm();
        }
    }

    private void updateMeal() {
        if (MealService.updateMeal(
                txtMealNo.getText(),
                txtName.getText(),
                Double.parseDouble(txtProtein.getText()),
                Double.parseDouble(txtCarbs.getText()),
                Double.parseDouble(txtFats.getText()),
                Integer.parseInt(txtCalories.getText()),
                Double.parseDouble(txtPrice.getText()),
                selectedImagePath
        )) {
            JOptionPane.showMessageDialog(this, "Meal Updated!");
            loadTable();
            clearForm();
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try (ResultSet rs = MealService.getAllMeals()) {
            while (rs != null && rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("meal_no"),
                        rs.getString("meal_name"),
                        rs.getDouble("protein") + "/" +
                                rs.getDouble("carbs") + "/" +
                                rs.getDouble("fats"),
                        rs.getInt("calories"),
                        rs.getDouble("price")
                });
            }
        } catch (Exception ignored) {}
    }

    //HELPERS
    private void chooseImage() {
        JFileChooser ch = new JFileChooser();
        if (ch.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = ch.getSelectedFile();
            selectedImagePath = f.getAbsolutePath();
            lblPhotoPreview.setIcon(new ImageIcon(
                    new ImageIcon(selectedImagePath)
                            .getImage()
                            .getScaledInstance(120, 90, java.awt.Image.SCALE_SMOOTH)
            ));
            lblPhotoPreview.setText("");
        }
    }

    private void clearForm() {
        txtMealNo.setText("");
        txtName.setText("");
        txtProtein.setText("");
        txtCarbs.setText("");
        txtFats.setText("");
        txtCalories.setText("");
        txtPrice.setText("");
        lblPhotoPreview.setIcon(null);
        lblPhotoPreview.setText("No Image");
    }

    private void createLabel(String t, int x, int y, JPanel p) {
        JLabel l = new JLabel(t);
        l.setBounds(x, y, 200, 20);
        l.setFont(new java.awt.Font("Poppins", java.awt.Font.PLAIN, 14));
        p.add(l);
    }

    private JTextField createTextField(int x, int y, int w, JPanel p) {
        JTextField t = new JTextField();
        t.setBounds(x, y, w, 30);
        t.setFont(new java.awt.Font("Poppins", java.awt.Font.PLAIN, 14));
        p.add(t);
        return t;
    }

    private void styleButton(JButton b, String hex) {
        b.setBackground(Color.decode(hex));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private java.awt.Image getEmptyIcon() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }
}
