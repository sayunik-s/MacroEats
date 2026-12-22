package service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import db.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class OrderService {

    // ================= EXISTING METHODS (UNCHANGED) =================

    // Save individual order items to Database [cite: 4]
    public static void saveOrder(String tableNo, String mealNo, String name, double price) {
        String sql = "INSERT INTO orders (table_no, meal_no, meal_name, price) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tableNo);
            ps.setString(2, mealNo);
            ps.setString(3, name);
            ps.setDouble(4, price);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Generates PDF with Bill AND Macro Summary
    public static void generateBillPDF(String tableNo, DefaultTableModel cartModel, double totalMoney,
                                       int totalCal, double totalProt, double totalCarbs, double totalFats) {
        try {
            String fileName = "Bill_Table_" + tableNo + ".pdf";
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            doc.open();

            // --- 1. Header ---
            Font titleFont = new Font(Font.FontFamily.TIMES_ROMAN, 20, Font.BOLD);
            Paragraph title = new Paragraph("MACROeats RECEIPT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(new Paragraph(" ")); // Spacer

            // --- 2. Receipt Info ---
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Table No: " + tableNo));
            doc.add(new Paragraph("Date: " + LocalDate.now()));
            doc.add(new Paragraph("Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))));
            doc.add(new Paragraph(" "));

            // --- 3. Items Table ---
            PdfPTable table = new PdfPTable(2); // 2 Columns
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 1}); // Name is wider than Price

            // Headers
            PdfPCell cellName = new PdfPCell(new Paragraph("Item Name", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
            PdfPCell cellPrice = new PdfPCell(new Paragraph("Price (LKR)", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
            cellName.setBorder(Rectangle.BOTTOM);
            cellPrice.setBorder(Rectangle.BOTTOM);
            table.addCell(cellName);
            table.addCell(cellPrice);

            // Add Items from Cart
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String itemName = cartModel.getValueAt(i, 1).toString();
                String itemPrice = cartModel.getValueAt(i, 2).toString();

                PdfPCell cName = new PdfPCell(new Paragraph(itemName));
                PdfPCell cPrice = new PdfPCell(new Paragraph(itemPrice));
                cName.setBorder(Rectangle.NO_BORDER);
                cPrice.setBorder(Rectangle.NO_BORDER);

                table.addCell(cName);
                table.addCell(cPrice);
            }
            doc.add(table);

            doc.add(new Paragraph(" "));

            // --- 4. Total Price ---
            Paragraph pTotal = new Paragraph("Total: LKR " + totalMoney, new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
            pTotal.setAlignment(Element.ALIGN_RIGHT);
            doc.add(pTotal);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(" "));

            // --- 5. Nutritional Summary Box ---
            PdfPTable macroTable = new PdfPTable(4);
            macroTable.setWidthPercentage(100);

            // Style for headers
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
            BaseColor headerColor = BaseColor.DARK_GRAY;

            addHeaderCell(macroTable, "Calories", headerFont, headerColor);
            addHeaderCell(macroTable, "Protein (g)", headerFont, headerColor);
            addHeaderCell(macroTable, "Carbs (g)", headerFont, headerColor);
            addHeaderCell(macroTable, "Fats (g)", headerFont, headerColor);

            // Data Row
            macroTable.addCell(createCenterCell(String.valueOf(totalCal)));
            macroTable.addCell(createCenterCell(String.valueOf(totalProt)));
            macroTable.addCell(createCenterCell(String.valueOf(totalCarbs)));
            macroTable.addCell(createCenterCell(String.valueOf(totalFats)));

            doc.add(new Paragraph("Nutrition Per Serving", new Font(Font.FontFamily.COURIER, 14, Font.BOLD)));
            doc.add(new Paragraph(" "));
            doc.add(macroTable);

            // --- 6. Footer ---
            doc.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("Thank you for dining with Us!", new Font(Font.FontFamily.COURIER, 13, Font.NORMAL));
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper: Style Header Cells
    private static void addHeaderCell(PdfPTable table, String text, Font font, BaseColor color) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setBackgroundColor(color);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        table.addCell(cell);
    }

    // Helper: Center Data Cells
    private static PdfPCell createCenterCell(String text) {
        PdfPCell cell = new PdfPCell(new Paragraph(text));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    // ================= NEW METHODS FOR DASHBOARD =================

    // 1. Get All Orders for the Table
    public static ResultSet getAllOrders() {
        try {
            Connection con = DBConnection.getConnection();
            // Orders by newest first
            return con.createStatement().executeQuery("SELECT * FROM orders ORDER BY order_date DESC");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 2. Get Total Order Count
    public static int getTotalOrderCount() {
        String sql = "SELECT COUNT(*) AS total FROM orders";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 3. Get Earnings for TODAY ONLY
    public static double getTodayEarnings() {
        // SQL function DATE() extracts the date part from TIMESTAMP
        String sql = "SELECT SUM(price) AS today_total FROM orders WHERE DATE(order_date) = CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("today_total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}