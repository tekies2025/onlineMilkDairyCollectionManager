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

import com.dairy.util.DBConnection;

/*
 * Saves a daily milk SALE entry to a Buyer.
 * The rate is looked up automatically from rate_master
 * using category='Buyer' + milk type (flat rate, no fat/snf needed).
 */
@WebServlet("/SaveMilkSaleServlet")
public class SaveMilkSaleServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String buyerId = request.getParameter("buyerId");
		String entryDate = request.getParameter("entryDate");
		String milkType = request.getParameter("milkType");
		double quantity = Double.parseDouble(request.getParameter("quantity"));

		try (Connection con = DBConnection.getConnection()) {

			// Step 1: find the Buyer rate for this milk type
			String rateSql = "SELECT rate_per_liter FROM rate_master WHERE category='Buyer' AND milk_type=? LIMIT 1";
			PreparedStatement rateStmt = con.prepareStatement(rateSql);
			rateStmt.setString(1, milkType);
			ResultSet rateRs = rateStmt.executeQuery();

			if (!rateRs.next()) {
				request.setAttribute("message", "No Buyer rate found for this milk type. Please add it in Rate Master first.");
				request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
				return;
			}

			double rate = rateRs.getDouble("rate_per_liter");
			double amount = rate * quantity;

			// Step 2: save the entry
			String insertSql = "INSERT INTO milk_sale (buyer_id, entry_date, milk_type, quantity, rate, amount) VALUES (?,?,?,?,?,?)";
			PreparedStatement ps = con.prepareStatement(insertSql);
			ps.setString(1, buyerId);
			ps.setString(2, entryDate);
			ps.setString(3, milkType);
			ps.setDouble(4, quantity);
			ps.setDouble(5, rate);
			ps.setDouble(6, amount);
			ps.executeUpdate();

			request.setAttribute("message", "Sale entry saved successfully! Rate: Rs." + rate + "/L, Amount: Rs." + amount);
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", "Error: " + e.getMessage());
		}

		request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
	}
}
