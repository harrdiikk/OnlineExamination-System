
package com.exam.servlet;

import java.io.IOException;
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

@WebServlet("/result")
public class ResultServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT score, total_marks, exam_date FROM results " +
                     "WHERE student_id=? ORDER BY exam_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                var out = response.getWriter();

                out.println("<html><head><title>Results</title>");
                out.println("<link rel='stylesheet' href='css/style.css'>");
                out.println("</head><body><div class='container'>");
                out.println("<h1>Examination Results</h1>");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    out.println("<h3>Score: " +
                        rs.getInt("score") + " / " +
                        rs.getInt("total_marks") + "</h3>");

                    out.println("<p>Date: " +
                        rs.getTimestamp("exam_date") + "</p><hr>");
                }

                if (!found) {
                    out.println("<p>No results available.</p>");
                }

                out.println("<a href='index.html'>Dashboard</a>");
                out.println("</div></body></html>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Unable to retrieve results.");
        }
    }
}
