
package com.exam.servlet;

import java.io.IOException;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.security.MessageDigest;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.exam.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class Login extends HttpServlet {

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String sql = "SELECT student_id, name, password " +
                     "FROM students WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password");

                    if (verifyPassword(password, storedPassword)) {

                        HttpSession session = request.getSession();

                        session.setAttribute(
                            "studentId", rs.getInt("student_id"));

                        session.setAttribute(
                            "studentName", rs.getString("name"));

                        response.sendRedirect("index.html");
                        return;
                    }
                }
            }

            response.sendRedirect("login.html?error=invalid");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500,
                "Login failed. Check Eclipse Console.");
        }
    }

    // Password verification inside Login.java
    private boolean verifyPassword(
            String password, String storedPassword)
            throws Exception {

        if (storedPassword == null ||
                !storedPassword.contains(":")) {
            return false;
        }

        String[] parts = storedPassword.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] originalHash = Base64.getDecoder().decode(parts[1]);

        KeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            65536,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] newHash = factory.generateSecret(spec).getEncoded();

        return MessageDigest.isEqual(originalHash, newHash);
    }
}
