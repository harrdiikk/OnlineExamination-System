
package com.exam.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;

import com.exam.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/dbtest")
public class DBTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html");

        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {

            if (con != null && !con.isClosed()) {

                out.println("<h1>Database Connected Successfully!</h1>");
                out.println("<p>Your Java application is connected to MySQL.</p>");

            } else {

                out.println("<h1>Database Connection Failed!</h1>");

            }

        } catch (Exception e) {

            out.println("<h1>Connection Error!</h1>");
            out.println("<p>" + e.getMessage() + "</p>");

            e.printStackTrace();
        }
    }
}
