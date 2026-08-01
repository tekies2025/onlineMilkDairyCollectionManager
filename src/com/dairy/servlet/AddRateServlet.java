package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;

@WebServlet("/AddRateServlet")
public class AddRateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String category = request.getParameter("category"); // Farmer / Buyer
		String milkType = request.getParameter("milkType"); // Cow / Buffalo
		double fatFrom = Double.parseDouble(request.getParameter("fatFrom"));
		double fatTo = Double.parseDouble(request.getParameter("fatTo"));
		double snfFrom = Double.parseDouble(request.getParameter("snfFrom"));
		double snfTo = Double.parseDouble(request.getParameter("snfTo"));
		double rate = Double.parseDouble(request.getParameter("rate"));

		try (Connection con = DBConnection.getConnection()) {
			String sql = "INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter) VALUES (?,?,?,?,?,?,?)";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, category);
			ps.setString(2, milkType);
			ps.setDouble(3, fatFrom);
			ps.setDouble(4, fatTo);
			ps.setDouble(5, snfFrom);
			ps.setDouble(6, snfTo);
			ps.setDouble(7, rate);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}

		response.sendRedirect("manageRateMaster.jsp");
	}
}
