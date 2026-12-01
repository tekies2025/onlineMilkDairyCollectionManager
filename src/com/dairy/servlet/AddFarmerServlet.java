package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;
import com.dairy.util.HtmlUtil;
import com.dairy.util.PasswordUtil;

@WebServlet("/AddFarmerServlet")
public class AddFarmerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String name = request.getParameter("name");
		String contact = request.getParameter("contact");
		String address = request.getParameter("address");
		String username = request.getParameter("username");
		String password = request.getParameter("password");

		if (name == null || name.trim().isEmpty() ||
			contact == null || contact.trim().isEmpty() ||
			address == null || address.trim().isEmpty() ||
			username == null || username.trim().isEmpty() ||
			password == null || password.trim().isEmpty()) {

			request.setAttribute("error", "All fields are required.");
			request.getRequestDispatcher("addFarmer.jsp").forward(request, response);
			return;
		}

		try (Connection con = DBConnection.getConnection()) {

			// Robust Unique Farmer ID generation: always increment beyond highest existing ID
			int nextIdNum = 101;
			try (Statement st = con.createStatement();
				 ResultSet rs = st.executeQuery("SELECT MAX(CAST(SUBSTRING(farmer_id, 2) AS UNSIGNED)) AS max_id FROM farmer")) {
				if (rs.next()) {
					int maxId = rs.getInt("max_id");
					if (maxId >= 101) {
						nextIdNum = maxId + 1;
					}
				}
			}
			String farmerId = "F" + nextIdNum;

			// Check if username already exists
			try (PreparedStatement checkPs = con.prepareStatement("SELECT 1 FROM farmer WHERE username=?")) {
				checkPs.setString(1, username.trim());
				try (ResultSet checkRs = checkPs.executeQuery()) {
					if (checkRs.next()) {
						request.setAttribute("error", "Username '" + HtmlUtil.escapeHtml(username.trim()) + "' is already taken. Please choose another.");
						request.getRequestDispatcher("addFarmer.jsp").forward(request, response);
						return;
					}
				}
			}

			// Secure salted hash for password
			String hashedPassword = PasswordUtil.hashPassword(password);

			String sql = "INSERT INTO farmer (farmer_id, name, contact, address, username, password) VALUES (?,?,?,?,?,?)";
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, farmerId);
				ps.setString(2, name.trim());
				ps.setString(3, contact.trim());
				ps.setString(4, address.trim());
				ps.setString(5, username.trim());
				ps.setString(6, hashedPassword);
				ps.executeUpdate();
			}

			request.setAttribute("message", "Farmer added successfully! Unique Farmer ID: " + HtmlUtil.escapeHtml(farmerId));

		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An unexpected error occurred while saving the farmer record. Please try again.");
		}

		request.getRequestDispatcher("addFarmer.jsp").forward(request, response);
	}
}
