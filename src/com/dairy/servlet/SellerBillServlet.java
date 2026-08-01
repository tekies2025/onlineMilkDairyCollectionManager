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

@WebServlet("/SellerBillServlet")
public class SellerBillServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String farmerId = request.getParameter("farmerId");
		String fromDate = request.getParameter("fromDate");
		String toDate = request.getParameter("toDate");

		try (Connection con = DBConnection.getConnection()) {

			String sumSql = "SELECT SUM(amount) AS total FROM milk_collection WHERE farmer_id=? AND entry_date BETWEEN ? AND ?";
			PreparedStatement ps = con.prepareStatement(sumSql);
			ps.setString(1, farmerId);
			ps.setString(2, fromDate);
			ps.setString(3, toDate);
			ResultSet rs = ps.executeQuery();

			double total = 0;
			if (rs.next()) {
				total = rs.getDouble("total");
			}

			// Save the generated bill
			String insertSql = "INSERT INTO bill (type, ref_id, from_date, to_date, total_amount, status) VALUES ('Seller',?,?,?,?,'Unpaid')";
			PreparedStatement insertPs = con.prepareStatement(insertSql);
			insertPs.setString(1, farmerId);
			insertPs.setString(2, fromDate);
			insertPs.setString(3, toDate);
			insertPs.setDouble(4, total);
			insertPs.executeUpdate();

			request.setAttribute("farmerId", farmerId);
			request.setAttribute("fromDate", fromDate);
			request.setAttribute("toDate", toDate);
			request.setAttribute("totalAmount", total);
			request.setAttribute("message", "Bill generated successfully!");
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", "Error: " + e.getMessage());
		}

		request.getRequestDispatcher("sellerBill.jsp").forward(request, response);
	}
}
