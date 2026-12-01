package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.dairy.util.DBConnection;

@WebServlet("/DeleteRateServlet")
public class DeleteRateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * State-changing deletion restricted to POST requests to prevent GET-based CSRF attacks.
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();
		String idStr = request.getParameter("id");

		if (idStr != null && !idStr.trim().isEmpty()) {
			try {
				int id = Integer.parseInt(idStr.trim());
				try (Connection con = DBConnection.getConnection();
					 PreparedStatement ps = con.prepareStatement("DELETE FROM rate_master WHERE id=?")) {
					ps.setInt(1, id);
					int rows = ps.executeUpdate();
					if (rows > 0) {
						session.setAttribute("rateSuccess", "Rate deleted successfully.");
					} else {
						session.setAttribute("rateError", "Rate record not found.");
					}
				}
			} catch (NumberFormatException e) {
				session.setAttribute("rateError", "Invalid rate ID.");
			} catch (Exception e) {
				e.printStackTrace();
				session.setAttribute("rateError", "An unexpected error occurred while deleting the rate.");
			}
		}

		response.sendRedirect("manageRateMaster.jsp");
	}

	/**
	 * Prevent GET requests from triggering deletion.
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.sendRedirect("manageRateMaster.jsp");
	}
}
