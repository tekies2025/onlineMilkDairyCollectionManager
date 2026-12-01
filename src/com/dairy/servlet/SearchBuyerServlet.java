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

@WebServlet("/SearchBuyerServlet")
public class SearchBuyerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String buyerId = request.getParameter("buyerId");

		if (buyerId == null || buyerId.trim().isEmpty()) {
			request.setAttribute("found", "no");
			request.setAttribute("searchedId", "");
			request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
			return;
		}

		buyerId = buyerId.trim();

		try (Connection con = DBConnection.getConnection()) {
			PreparedStatement ps = con.prepareStatement("SELECT * FROM buyer WHERE buyer_id=?");
			ps.setString(1, buyerId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				request.setAttribute("found", "yes");
				request.setAttribute("buyerId", buyerId);
				request.setAttribute("buyerName", rs.getString("name"));
			} else {
				request.setAttribute("found", "no");
				request.setAttribute("searchedId", buyerId);
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("found", "no");
			request.setAttribute("searchedId", buyerId);
			request.setAttribute("message", "An error occurred while searching for the buyer.");
		}

		request.getRequestDispatcher("milkSaleEntry.jsp").forward(request, response);
	}
}
