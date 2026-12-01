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

@WebServlet("/SearchFarmerServlet")
public class SearchFarmerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String farmerId = request.getParameter("farmerId");

		if (farmerId == null || farmerId.trim().isEmpty()) {
			request.setAttribute("found", "no");
			request.setAttribute("searchedId", "");
			request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
			return;
		}

		farmerId = farmerId.trim();

		try (Connection con = DBConnection.getConnection()) {
			PreparedStatement ps = con.prepareStatement("SELECT * FROM farmer WHERE farmer_id=?");
			ps.setString(1, farmerId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				request.setAttribute("found", "yes");
				request.setAttribute("farmerId", farmerId);
				request.setAttribute("farmerName", rs.getString("name"));
			} else {
				request.setAttribute("found", "no");
				request.setAttribute("searchedId", farmerId);
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("found", "no");
			request.setAttribute("searchedId", farmerId);
			request.setAttribute("message", "An error occurred while searching for the farmer.");
		}

		request.getRequestDispatcher("milkEntry.jsp").forward(request, response);
	}
}
