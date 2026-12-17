
package com.exam.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.exam.util.DBConnection;
import com.exam.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        // Check whether passwords match
        if (password == null || !password.equals(confirmPassword)) {

            out.println("<h2>Passwords do not match!</h2>");
            out.println("<a href='register.html'>Try Again</a>");
            return;
        }

        // Basic input validation
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password.length() < 8) {

            out.println("<h2>Please enter valid information.</h2>");
            out.println("<a href='register.html'>Try Again</a>");
            return;
        }

        String sql = "INSERT INTO students (name, email, password) "
                   + "VALUES (?, ?, ?)";

        try {

            // Hash the password before storing it
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name.trim());
                ps.setString(2, email.trim());
                ps.setString(3, hashedPassword);

                int result = ps.executeUpdate();

                if (result > 0) {

                    out.println("<h1>Registration Successful!</h1>");
                    out.println("<p>Your account has been created.</p>");
                    out.println("<a href='login.html'>Login Now</a>");

                } else {

                    out.println("<h2>Registration Failed!</h2>");
                }
            }

        } catch (SQLException e) {

            if (e.getSQLState() != null
                    && e.getSQLState().startsWith("23")) {

                out.println("<h2>Email already registered!</h2>");
                out.println("<a href='register.html'>Try Again</a>");

            } else {

                response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );

                out.println("<h2>Database Error!</h2>");
                e.printStackTrace();
            }

        } catch (Exception e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            out.println("<h2>Registration Error!</h2>");

            out.println("<p>Error Type: "
                    + e.getClass().getSimpleName() + "</p>");

            out.println("<p>Error Message: "
                    + e.getMessage() + "</p>");

            e.printStackTrace();
        }
    }
}
