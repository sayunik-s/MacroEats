package service;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class MealService {

    public static boolean addMeal(String no, String name, double p, double c, double f, int cal, double price, String imgPath) {
        String sql = "INSERT INTO meals (meal_no, meal_name, protein, carbs, fats, calories, price, image_path) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, name);
            ps.setDouble(3, p);
            ps.setDouble(4, c);
            ps.setDouble(5, f);
            ps.setInt(6, cal);
            ps.setDouble(7, price);
            ps.setString(8, imgPath);
            return ps.executeUpdate() > 0;
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            return false; // Handle duplicate key in UI
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateMeal(String no, String name, double p, double c, double f, int cal, double price, String imgPath) {
        String sql = "UPDATE meals SET meal_name=?, protein=?, carbs=?, fats=?, calories=?, price=?, image_path=? WHERE meal_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, p);
            ps.setDouble(3, c);
            ps.setDouble(4, f);
            ps.setInt(5, cal);
            ps.setDouble(6, price);
            ps.setString(7, imgPath);
            ps.setString(8, no);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteMeal(String mealNo) {
        String sql = "DELETE FROM meals WHERE meal_no=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mealNo);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ResultSet getAllMeals() {
        try {
            Connection con = DBConnection.getConnection();
            return con.createStatement().executeQuery("SELECT * FROM meals");
        } catch (Exception e) {
            return null;
        }
    }

    public static int getMealCount() {
        String sql = "SELECT COUNT(*) AS total FROM meals";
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
}