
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

@WebServlet("/exam")
public class ExamServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT question_id, question_text, option_a, option_b, option_c, option_d FROM questions WHERE exam_id=1");
             ResultSet rs = ps.executeQuery()) {

            var out = response.getWriter();

            out.println("<html><head><title>Examination</title>");
            out.println("<link rel='stylesheet' href='css/style.css'>");
            out.println("</head><body><div class='container'>");
            out.println("<h1>Online Examination</h1>");
            out.println("<form method='post' action='exam'>");

            int count = 0;

            while (rs.next()) {
                count++;

                int id = rs.getInt("question_id");

                out.println("<h3>" + count + ". " +
                    escape(rs.getString("question_text")) + "</h3>");

                String[] options = {"a", "b", "c", "d"};

                for (String option : options) {
                    String value = rs.getString("option_" + option);

                    out.println("<label>");
                    out.println("<input type='radio' name='q" + id +
                        "' value='" + option.toUpperCase() + "'>");
                    out.println(escape(value));
                    out.println("</label><br>");
                }
            }

            if (count == 0) {
                out.println("<p>No questions available.</p>");
            } else {
                out.println("<button type='submit'>Submit Exam</button>");
            }

            out.println("</form></div></body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Unable to load examination.");
        }
    }

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (Integer) session.getAttribute("studentId");
        int score = 0;
        int total = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT question_id, correct_answer FROM questions WHERE exam_id=1");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                total++;

                String submitted = request.getParameter(
                    "q" + rs.getInt("question_id"));

                String correct = rs.getString("correct_answer");

                if (submitted != null && correct != null &&
                    submitted.equalsIgnoreCase(correct)) {
                    score++;
                }
            }

            try (PreparedStatement save = con.prepareStatement(
                "INSERT INTO results(student_id, exam_id, score, total_marks) VALUES (?, 1, ?, ?)")) {

                save.setInt(1, studentId);
                save.setInt(2, score);
                save.setInt(3, total);
                save.executeUpdate();
            }

            response.sendRedirect("result");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Unable to submit examination.");
        }
    }

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
