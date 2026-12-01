package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;
import com.dairy.util.HtmlUtil;

@WebServlet("/SellerBillServlet")
public class SellerBillServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String farmerId = request.getParameter("farmerId");
		String fromDate = request.getParameter("fromDate");
		String toDate = request.getParameter("toDate");

		if (farmerId == null || farmerId.trim().isEmpty() ||
			fromDate == null || fromDate.trim().isEmpty() ||
			toDate == null || toDate.trim().isEmpty()) {

			request.setAttribute("error", "Farmer ID, From Date, and To Date are all required.");
			request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
			return;
		}

		farmerId = farmerId.trim();
		fromDate = fromDate.trim();
		toDate = toDate.trim();

		try {
			LocalDate from = LocalDate.parse(fromDate);
			LocalDate to = LocalDate.parse(toDate);
			if (from.isAfter(to)) {
				request.setAttribute("error", "Invalid date range: 'From Date' cannot be later than 'To Date'.");
				request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
				return;
			}
		} catch (DateTimeParseException e) {
			request.setAttribute("error", "Invalid date format. Please select valid From and To dates.");
			request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
			return;
		}

		try (Connection con = DBConnection.getConnection()) {

			// Verify farmer exists
			try (PreparedStatement checkFarmer = con.prepareStatement("SELECT name FROM farmer WHERE farmer_id=?")) {
				checkFarmer.setString(1, farmerId);
				try (ResultSet rsFarmer = checkFarmer.executeQuery()) {
					if (!rsFarmer.next()) {
						request.setAttribute("error", "Farmer ID " + HtmlUtil.escapeHtml(farmerId) + " does not exist.");
						request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
						return;
					}
				}
			}

			// Check for duplicate identical bill
			try (PreparedStatement checkBill = con.prepareStatement(
					"SELECT id FROM bill WHERE type='Seller' AND ref_id=? AND from_date=? AND to_date=?")) {
				checkBill.setString(1, farmerId);
				checkBill.setString(2, fromDate);
				checkBill.setString(3, toDate);
				try (ResultSet rsBill = checkBill.executeQuery()) {
					if (rsBill.next()) {
						request.setAttribute("error", "A bill for Farmer " + HtmlUtil.escapeHtml(farmerId)
								+ " for period " + HtmlUtil.escapeHtml(fromDate) + " to "
								+ HtmlUtil.escapeHtml(toDate) + " already exists (Bill #" + rsBill.getInt("id") + ").");
						request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
						return;
					}
				}
			}

			String sumSql = "SELECT SUM(amount) AS total FROM milk_collection WHERE farmer_id=? AND entry_date BETWEEN ? AND ?";
			double total = 0;
			try (PreparedStatement ps = con.prepareStatement(sumSql)) {
				ps.setString(1, farmerId);
				ps.setString(2, fromDate);
				ps.setString(3, toDate);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						total = Math.round(rs.getDouble("total") * 100.0) / 100.0;
					}
				}
			}

			if (total <= 0) {
				request.setAttribute("error", "No milk collection records found for Farmer "
						+ HtmlUtil.escapeHtml(farmerId) + " between " + HtmlUtil.escapeHtml(fromDate)
						+ " and " + HtmlUtil.escapeHtml(toDate) + ". Bill was not generated.");
				request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
				return;
			}

			// Save the generated bill
			String insertSql = "INSERT INTO bill (type, ref_id, from_date, to_date, total_amount, status) VALUES ('Seller',?,?,?,?,'Unpaid')";
			try (PreparedStatement insertPs = con.prepareStatement(insertSql)) {
				insertPs.setString(1, farmerId);
				insertPs.setString(2, fromDate);
				insertPs.setString(3, toDate);
				insertPs.setDouble(4, total);
				insertPs.executeUpdate();
			}

			request.setAttribute("farmerId", farmerId);
			request.setAttribute("fromDate", fromDate);
			request.setAttribute("toDate", toDate);
			request.setAttribute("totalAmount", total);
			request.setAttribute("message", "Bill generated successfully!");
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An unexpected error occurred while generating the bill.");
		}

		request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
	}
}
