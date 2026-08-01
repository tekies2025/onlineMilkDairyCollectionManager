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

@WebServlet("/AddBuyerServlet")
public class AddBuyerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String name = request.getParameter("name");
		String contact = request.getParameter("contact");
		String address = request.getParameter("address");
		String username = request.getParameter("username");
		String password = request.getParameter("password");

		try (Connection con = DBConnection.getConnection()) {

			// Generate a simple unique Buyer ID like B101, B102, ...
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM buyer");
			int count = 0;
			if (rs.next()) {
				count = rs.getInt("total");
			}
			String buyerId = "B" + (101 + count);

			String sql = "INSERT INTO buyer (buyer_id, name, contact, address, username, password) VALUES (?,?,?,?,?,?)";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, buyerId);
			ps.setString(2, name);
			ps.setString(3, contact);
			ps.setString(4, address);
			ps.setString(5, username);
			ps.setString(6, password);
			ps.executeUpdate();

			request.setAttribute("message", "Buyer added successfully! Unique Buyer ID: " + buyerId);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", "Error: " + e.getMessage());
		}

		request.getRequestDispatcher("addBuyer.jsp").forward(request, response);
	}
}
