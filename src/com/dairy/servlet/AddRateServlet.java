package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.dairy.util.DBConnection;

@WebServlet("/AddRateServlet")
public class AddRateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();
		String category = request.getParameter("category"); // Farmer / Buyer
		String milkType = request.getParameter("milkType"); // Cow / Buffalo
		String fatFromStr = request.getParameter("fatFrom");
		String fatToStr = request.getParameter("fatTo");
		String snfFromStr = request.getParameter("snfFrom");
		String snfToStr = request.getParameter("snfTo");
		String rateStr = request.getParameter("rate");

		try {
			if (category == null || (!category.equals("Farmer") && !category.equals("Buyer"))) {
				session.setAttribute("rateError", "Invalid category selected.");
				response.sendRedirect("manageRateMaster.jsp");
				return;
			}
			if (milkType == null || (!milkType.equals("Cow") && !milkType.equals("Buffalo"))) {
				session.setAttribute("rateError", "Invalid milk type selected.");
				response.sendRedirect("manageRateMaster.jsp");
				return;
			}

			double fatFrom = Double.parseDouble(fatFromStr);
			double fatTo = Double.parseDouble(fatToStr);
			double snfFrom = Double.parseDouble(snfFromStr);
			double snfTo = Double.parseDouble(snfToStr);
			double rate = Double.parseDouble(rateStr);

			if (fatFrom < 0 || fatTo < fatFrom || snfFrom < 0 || snfTo < snfFrom || rate <= 0) {
				session.setAttribute("rateError", "Invalid range: ensure Fat/SNF 'To' is >= 'From' (non-negative) and Rate > 0.");
				response.sendRedirect("manageRateMaster.jsp");
				return;
			}

			try (Connection con = DBConnection.getConnection()) {
				String sql = "INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter) VALUES (?,?,?,?,?,?,?)";
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setString(1, category);
					ps.setString(2, milkType);
					ps.setDouble(3, fatFrom);
					ps.setDouble(4, fatTo);
					ps.setDouble(5, snfFrom);
					ps.setDouble(6, snfTo);
					ps.setDouble(7, rate);
					ps.executeUpdate();
				}
			}
			session.setAttribute("rateSuccess", "Rate slab added successfully.");
		} catch (NumberFormatException | NullPointerException e) {
			session.setAttribute("rateError", "Invalid numeric input for Fat, SNF, or Rate.");
		} catch (Exception e) {
			e.printStackTrace();
			session.setAttribute("rateError", "An unexpected error occurred while saving the rate.");
		}

		response.sendRedirect("manageRateMaster.jsp");
	}
}
