package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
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
 * Saves a daily milk COLLECTION entry from a Farmer.
 * The rate is looked up automatically from rate_master
 * using category='Farmer' + milk type + fat (and SNF, if given).
 * SNF is optional -- not every dairy tests SNF.
 */
@WebServlet("/SaveMilkEntryServlet")
public class SaveMilkEntryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private void preserveFarmerForm(HttpServletRequest request, String farmerId, String farmerName) {
		if (farmerName != null) {
			request.setAttribute("found", "yes");
			request.setAttribute("farmerId", farmerId);
			request.setAttribute("farmerName", farmerName);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String farmerId = request.getParameter("farmerId");
		String entryDate = request.getParameter("entryDate");
		String shift = request.getParameter("shift");
		String milkType = request.getParameter("milkType");
		String fatStr = request.getParameter("fat");
		String snfParam = request.getParameter("snf");
		String quantityStr = request.getParameter("quantity");

		if (farmerId == null || farmerId.trim().isEmpty() ||
			entryDate == null || entryDate.trim().isEmpty() ||
			shift == null || (!shift.equals("Morning") && !shift.equals("Evening")) ||
			milkType == null || (!milkType.equals("Cow") && !milkType.equals("Buffalo"))) {

			request.setAttribute("error", "Invalid submission. Please fill in all required fields properly.");
			request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
			return;
		}

		farmerId = farmerId.trim();
		entryDate = entryDate.trim();

		try (Connection con = DBConnection.getConnection()) {

			// Verify farmer exists first so we can keep the form open on validation errors
			String farmerName;
			try (PreparedStatement checkFarmer = con.prepareStatement("SELECT name FROM farmer WHERE farmer_id=?")) {
				checkFarmer.setString(1, farmerId);
				try (ResultSet rsFarmer = checkFarmer.executeQuery()) {
					if (!rsFarmer.next()) {
						request.setAttribute("error", "Farmer ID " + HtmlUtil.escapeHtml(farmerId) + " does not exist.");
						request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
						return;
					}
					farmerName = rsFarmer.getString("name");
				}
			}

			try {
				LocalDate.parse(entryDate);
			} catch (DateTimeParseException e) {
				preserveFarmerForm(request, farmerId, farmerName);
				request.setAttribute("error", "Invalid date format. Please select a valid date.");
				request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
				return;
			}

			double fat;
			Double snf = null;
			double quantity;

			try {
				fat = Double.parseDouble(fatStr);
				if (fat <= 0 || fat > 50) {
					throw new NumberFormatException("Fat reading out of valid range");
				}

				if (snfParam != null && !snfParam.trim().isEmpty()) {
					snf = Double.parseDouble(snfParam.trim());
					if (snf < 0 || snf > 50) {
						throw new NumberFormatException("SNF reading out of valid range");
					}
				}

				quantity = Double.parseDouble(quantityStr);
				if (quantity <= 0 || quantity > 10000) {
					throw new NumberFormatException("Quantity must be positive and reasonable");
				}
			} catch (NumberFormatException | NullPointerException e) {
				preserveFarmerForm(request, farmerId, farmerName);
				request.setAttribute("error", "Invalid numeric value for Fat, SNF, or Quantity: " + e.getMessage());
				request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
				return;
			}

			// Step 1: find matching rate for this Farmer + milk type + fat (+ snf if given)
			double rate;
			if (snf != null) {
				String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Farmer' "
						+ "AND milk_type=? AND ? BETWEEN fat_from AND fat_to AND ? BETWEEN snf_from AND snf_to ORDER BY id ASC LIMIT 1";
				try (PreparedStatement rateStmt = con.prepareStatement(rateSql)) {
					rateStmt.setString(1, milkType);
					rateStmt.setDouble(2, fat);
					rateStmt.setDouble(3, snf);
					try (ResultSet rateRs = rateStmt.executeQuery()) {
						if (!rateRs.next()) {
							preserveFarmerForm(request, farmerId, farmerName);
							request.setAttribute("error", "No matching rate found in Rate Master for this Fat/SNF combination. Please add a rate slab first.");
							request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
							return;
						}
						rate = rateRs.getDouble("rate_per_liter");
					}
				}
			} else {
				// SNF not provided -- match on Fat only
				String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Farmer' "
						+ "AND milk_type=? AND ? BETWEEN fat_from AND fat_to ORDER BY id ASC LIMIT 1";
				try (PreparedStatement rateStmt = con.prepareStatement(rateSql)) {
					rateStmt.setString(1, milkType);
					rateStmt.setDouble(2, fat);
					try (ResultSet rateRs = rateStmt.executeQuery()) {
						if (!rateRs.next()) {
							preserveFarmerForm(request, farmerId, farmerName);
							request.setAttribute("error", "No matching rate found in Rate Master for this Fat reading. Please add a rate slab first.");
							request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
							return;
						}
						rate = rateRs.getDouble("rate_per_liter");
					}
				}
			}

			double amount = Math.round(rate * quantity * 100.0) / 100.0;

			// Step 2: save the entry
			String insertSql = "INSERT INTO milk_collection (farmer_id, entry_date, shift, milk_type, fat, snf, quantity, rate, amount) VALUES (?,?,?,?,?,?,?,?,?)";
			try (PreparedStatement ps = con.prepareStatement(insertSql)) {
				ps.setString(1, farmerId);
				ps.setString(2, entryDate);
				ps.setString(3, shift);
				ps.setString(4, milkType);
				ps.setDouble(5, fat);
				if (snf != null) {
					ps.setDouble(6, snf);
				} else {
					ps.setNull(6, Types.DECIMAL);
				}
				ps.setDouble(7, quantity);
				ps.setDouble(8, rate);
				ps.setDouble(9, amount);
				ps.executeUpdate();
			}

			request.setAttribute("message", "Milk entry saved successfully! Rate: Rs." + rate + "/L, Amount: Rs." + amount);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An unexpected error occurred while saving the milk entry.");
		}

		request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
	}
}
