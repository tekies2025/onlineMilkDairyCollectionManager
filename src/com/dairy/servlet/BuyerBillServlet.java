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

@WebServlet("/BuyerBillServlet")
public class BuyerBillServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String buyerId = request.getParameter("buyerId");
		String fromDate = request.getParameter("fromDate");
		String toDate = request.getParameter("toDate");

		if (buyerId == null || buyerId.trim().isEmpty() ||
			fromDate == null || fromDate.trim().isEmpty() ||
			toDate == null || toDate.trim().isEmpty()) {

			request.setAttribute("error", "Buyer ID, From Date, and To Date are all required.");
			request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
			return;
		}

		buyerId = buyerId.trim();
		fromDate = fromDate.trim();
		toDate = toDate.trim();

		try {
			LocalDate from = LocalDate.parse(fromDate);
			LocalDate to = LocalDate.parse(toDate);
			if (from.isAfter(to)) {
				request.setAttribute("error", "Invalid date range: 'From Date' cannot be later than 'To Date'.");
				request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
				return;
			}
		} catch (DateTimeParseException e) {
			request.setAttribute("error", "Invalid date format. Please select valid From and To dates.");
			request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
			return;
		}

		try (Connection con = DBConnection.getConnection()) {

			// Verify buyer exists
			try (PreparedStatement checkBuyer = con.prepareStatement("SELECT name FROM buyer WHERE buyer_id=?")) {
				checkBuyer.setString(1, buyerId);
				try (ResultSet rsBuyer = checkBuyer.executeQuery()) {
					if (!rsBuyer.next()) {
						request.setAttribute("error", "Buyer ID " + HtmlUtil.escapeHtml(buyerId) + " does not exist.");
						request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
						return;
					}
				}
			}

			// Check for duplicate identical bill
			try (PreparedStatement checkBill = con.prepareStatement(
					"SELECT id FROM bill WHERE type='Buyer' AND ref_id=? AND from_date=? AND to_date=?")) {
				checkBill.setString(1, buyerId);
				checkBill.setString(2, fromDate);
				checkBill.setString(3, toDate);
				try (ResultSet rsBill = checkBill.executeQuery()) {
					if (rsBill.next()) {
						request.setAttribute("error", "A bill for Buyer " + HtmlUtil.escapeHtml(buyerId)
								+ " for period " + HtmlUtil.escapeHtml(fromDate) + " to "
								+ HtmlUtil.escapeHtml(toDate) + " already exists (Bill #" + rsBill.getInt("id") + ").");
						request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
						return;
					}
				}
			}

			String sumSql = "SELECT SUM(amount) AS total FROM milk_sale WHERE buyer_id=? AND entry_date BETWEEN ? AND ?";
			double total = 0;
			try (PreparedStatement ps = con.prepareStatement(sumSql)) {
				ps.setString(1, buyerId);
				ps.setString(2, fromDate);
				ps.setString(3, toDate);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						total = Math.round(rs.getDouble("total") * 100.0) / 100.0;
					}
				}
			}

			if (total <= 0) {
				request.setAttribute("error", "No milk sale records found for Buyer "
						+ HtmlUtil.escapeHtml(buyerId) + " between " + HtmlUtil.escapeHtml(fromDate)
						+ " and " + HtmlUtil.escapeHtml(toDate) + ". Bill was not generated.");
				request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
				return;
			}

			// Save the generated bill
			String insertSql = "INSERT INTO bill (type, ref_id, from_date, to_date, total_amount, status) VALUES ('Buyer',?,?,?,?,'Unpaid')";
			try (PreparedStatement insertPs = con.prepareStatement(insertSql)) {
				insertPs.setString(1, buyerId);
				insertPs.setString(2, fromDate);
				insertPs.setString(3, toDate);
				insertPs.setDouble(4, total);
				insertPs.executeUpdate();
			}

			request.setAttribute("buyerId", buyerId);
			request.setAttribute("fromDate", fromDate);
			request.setAttribute("toDate", toDate);
			request.setAttribute("totalAmount", total);
			request.setAttribute("message", "Bill generated successfully!");
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An unexpected error occurred while generating the bill.");
		}

		request.getRequestDispatcher("buyerBill.jsp").forward(request, response);
	}
}
