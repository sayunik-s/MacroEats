package service;

import db.DBConnection;
import java.sql.*;

public class LoginService {

    public static boolean validate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=? AND password=SHA2(?,256)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}

