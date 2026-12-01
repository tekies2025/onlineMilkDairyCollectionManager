package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;

@WebServlet("/ReportServlet")
public class ReportServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		double totalCollection = 0;
		double totalSale = 0;
		int totalFarmers = 0;
		int totalBuyers = 0;

		try (Connection con = DBConnection.getConnection();
			 Statement st = con.createStatement()) {

			try (ResultSet rs1 = st.executeQuery("SELECT SUM(amount) AS total FROM milk_collection")) {
				if (rs1.next()) totalCollection = rs1.getDouble("total");
			}

			try (ResultSet rs2 = st.executeQuery("SELECT SUM(amount) AS total FROM milk_sale")) {
				if (rs2.next()) totalSale = rs2.getDouble("total");
			}

			try (ResultSet rs3 = st.executeQuery("SELECT COUNT(*) AS total FROM farmer")) {
				if (rs3.next()) totalFarmers = rs3.getInt("total");
			}

			try (ResultSet rs4 = st.executeQuery("SELECT COUNT(*) AS total FROM buyer")) {
				if (rs4.next()) totalBuyers = rs4.getInt("total");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		double totalProfit = Math.round((totalSale - totalCollection) * 100.0) / 100.0;
		totalCollection = Math.round(totalCollection * 100.0) / 100.0;
		totalSale = Math.round(totalSale * 100.0) / 100.0;

		request.setAttribute("totalCollection", totalCollection);
		request.setAttribute("totalSale", totalSale);
		request.setAttribute("totalProfit", totalProfit);
		request.setAttribute("totalFarmers", totalFarmers);
		request.setAttribute("totalBuyers", totalBuyers);

		request.getRequestDispatcher("reports.jsp").forward(request, response);
	}
}
