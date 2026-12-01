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

/*
 * Saves a daily milk SALE entry to a Buyer.
 * The rate is looked up automatically from rate_master
 * using category='Buyer' + milk type (flat rate, no fat/snf needed).
 */
@WebServlet("/SaveMilkSaleServlet")
public class SaveMilkSaleServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private void preserveBuyerForm(HttpServletRequest request, String buyerId, String buyerName) {
		if (buyerName != null) {
			request.setAttribute("found", "yes");
			request.setAttribute("buyerId", buyerId);
			request.setAttribute("buyerName", buyerName);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String buyerId = request.getParameter("buyerId");
		String entryDate = request.getParameter("entryDate");
		String milkType = request.getParameter("milkType");
		String quantityStr = request.getParameter("quantity");

		if (buyerId == null || buyerId.trim().isEmpty() ||
			entryDate == null || entryDate.trim().isEmpty() ||
			milkType == null || (!milkType.equals("Cow") && !milkType.equals("Buffalo")) ||
			quantityStr == null || quantityStr.trim().isEmpty()) {

			request.setAttribute("error", "Invalid submission. Please fill in all required fields properly.");
			request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
			return;
		}

		buyerId = buyerId.trim();
		entryDate = entryDate.trim();

		try (Connection con = DBConnection.getConnection()) {

			// Verify buyer exists first so we can preserve form on error
			String buyerName;
			try (PreparedStatement checkBuyer = con.prepareStatement("SELECT name FROM buyer WHERE buyer_id=?")) {
				checkBuyer.setString(1, buyerId);
				try (ResultSet rsBuyer = checkBuyer.executeQuery()) {
					if (!rsBuyer.next()) {
						request.setAttribute("error", "Buyer ID " + HtmlUtil.escapeHtml(buyerId) + " does not exist.");
						request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
						return;
					}
					buyerName = rsBuyer.getString("name");
				}
			}

			try {
				LocalDate.parse(entryDate);
			} catch (DateTimeParseException e) {
				preserveBuyerForm(request, buyerId, buyerName);
				request.setAttribute("error", "Invalid date format. Please select a valid date.");
				request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
				return;
			}

			double quantity;
			try {
				quantity = Double.parseDouble(quantityStr.trim());
				if (quantity <= 0 || quantity > 10000) {
					throw new NumberFormatException("Quantity must be greater than 0 and reasonable");
				}
			} catch (NumberFormatException e) {
				preserveBuyerForm(request, buyerId, buyerName);
				request.setAttribute("error", "Invalid quantity value: " + e.getMessage());
				request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
				return;
			}

			// Step 1: find the Buyer rate for this milk type
			String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Buyer' AND milk_type=? ORDER BY id ASC LIMIT 1";
			double rate;
			try (PreparedStatement rateStmt = con.prepareStatement(rateSql)) {
				rateStmt.setString(1, milkType);
				try (ResultSet rateRs = rateStmt.executeQuery()) {
					if (!rateRs.next()) {
						preserveBuyerForm(request, buyerId, buyerName);
						request.setAttribute("error", "No Buyer rate found for " + HtmlUtil.escapeHtml(milkType) + " milk. Please add it in Rate Master first.");
						request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
						return;
					}
					rate = rateRs.getDouble("rate_per_liter");
				}
			}

			double amount = Math.round(rate * quantity * 100.0) / 100.0;

			// Step 2: save the entry
			String insertSql = "INSERT INTO milk_sale (buyer_id, entry_date, milk_type, quantity, rate, amount) VALUES (?,?,?,?,?,?)";
			try (PreparedStatement ps = con.prepareStatement(insertSql)) {
				ps.setString(1, buyerId);
				ps.setString(2, entryDate);
				ps.setString(3, milkType);
				ps.setDouble(4, quantity);
				ps.setDouble(5, rate);
				ps.setDouble(6, amount);
				ps.executeUpdate();
			}

			request.setAttribute("message", "Sale entry saved successfully! Rate: Rs." + rate + "/L, Amount: Rs." + amount);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An unexpected error occurred while saving the sale entry.");
		}

		request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
	}
}
