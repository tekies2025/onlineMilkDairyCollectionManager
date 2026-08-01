package com.dairy.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dairy.util.DBConnection;

@WebServlet("/DeleteRateServlet")
public class DeleteRateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String id = request.getParameter("id");

		try (Connection con = DBConnection.getConnection()) {
			PreparedStatement ps = con.prepareStatement("DELETE FROM rate_master WHERE id=?");
			ps.setInt(1, Integer.parseInt(id));
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}

		response.sendRedirect("manageRateMaster.jsp");
	}
}
