package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.dairy.util.DBConnection;

@WebServlet("/FarmerLoginServlet")
public class FarmerLoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String username = request.getParameter("username");
		String password = request.getParameter("password");

		try (Connection con = DBConnection.getConnection()) {
			String sql = "SELECT * FROM farmer WHERE username=? AND password=?";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, username);
			ps.setString(2, password);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				HttpSession session = request.getSession();
				session.setAttribute("role", "farmer");
				session.setAttribute("farmerId", rs.getString("farmer_id"));
				session.setAttribute("farmerName", rs.getString("name"));
				response.sendRedirect("farmerDashboard.jsp");
			} else {
				request.setAttribute("error", "Invalid username or password");
				request.getRequestDispatcher("farmerLogin.jsp").forward(request, response);
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "Error: " + e.getMessage());
			request.getRequestDispatcher("farmerLogin.jsp").forward(request, response);
		}
	}
}
