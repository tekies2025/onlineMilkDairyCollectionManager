package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;

/*
 * Saves a daily milk COLLECTION entry from a Farmer.
 * The rate is looked up automatically from rate_master
 * using category='Farmer' + milk type + fat (and SNF, if given).
 * SNF is optional -- not every dairy tests SNF.
 */
@WebServlet("/SaveMilkEntryServlet")
public class SaveMilkEntryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String farmerId = request.getParameter("farmerId");
		String entryDate = request.getParameter("entryDate");
		String shift = request.getParameter("shift");
		String milkType = request.getParameter("milkType");
		double fat = Double.parseDouble(request.getParameter("fat"));

		// SNF is optional. Treat blank input as "not provided".
		String snfParam = request.getParameter("snf");
		Double snf = null;
		if (snfParam != null && !snfParam.trim().isEmpty()) {
			snf = Double.parseDouble(snfParam);
		}

		double quantity = Double.parseDouble(request.getParameter("quantity"));

		try (Connection con = DBConnection.getConnection()) {

			// Step 1: find matching rate for this Farmer + milk type + fat (+ snf if given)
			double rate;
			if (snf != null) {
				String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Farmer' "
						+ "AND milk_type=? AND ? BETWEEN fat_from AND fat_to AND ? BETWEEN snf_from AND snf_to LIMIT 1";
				PreparedStatement rateStmt = con.prepareStatement(rateSql);
				rateStmt.setString(1, milkType);
				rateStmt.setDouble(2, fat);
				rateStmt.setDouble(3, snf);
				ResultSet rateRs = rateStmt.executeQuery();

				if (!rateRs.next()) {
					request.setAttribute("message", "No matching rate found in Rate Master for this Fat/SNF combination. Please add a rate slab first.");
					request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
					return;
				}
				rate = rateRs.getDouble("rate_per_liter");
			} else {
				// SNF not provided -- match on Fat only
				String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Farmer' "
						+ "AND milk_type=? AND ? BETWEEN fat_from AND fat_to LIMIT 1";
				PreparedStatement rateStmt = con.prepareStatement(rateSql);
				rateStmt.setString(1, milkType);
				rateStmt.setDouble(2, fat);
				ResultSet rateRs = rateStmt.executeQuery();

				if (!rateRs.next()) {
					request.setAttribute("message", "No matching rate found in Rate Master for this Fat reading. Please add a rate slab first.");
					request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
					return;
				}
				rate = rateRs.getDouble("rate_per_liter");
			}

			double amount = rate * quantity;

			// Step 2: save the entry
			String insertSql = "INSERT INTO milk_collection (farmer_id, entry_date, shift, milk_type, fat, snf, quantity, rate, amount) VALUES (?,?,?,?,?,?,?,?,?)";
			PreparedStatement ps = con.prepareStatement(insertSql);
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

			request.setAttribute("message", "Milk entry saved successfully! Rate: Rs." + rate + "/L, Amount: Rs." + amount);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", "Error: " + e.getMessage());
		}

		request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
	}
}
