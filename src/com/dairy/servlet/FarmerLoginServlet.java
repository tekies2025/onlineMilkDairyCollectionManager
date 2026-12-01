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
import javax.servlet.http.HttpSession;

import com.dairy.util.DBConnection;
import com.dairy.util.PasswordUtil;

@WebServlet("/FarmerLoginServlet")
public class FarmerLoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String username = request.getParameter("username");
		String password = request.getParameter("password");

		if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
			request.setAttribute("error", "Username and password are required");
			request.getRequestDispatcher("farmerLogin.jsp").forward(request, response);
			return;
		}

		try (Connection con = DBConnection.getConnection()) {
			String sql = "SELECT farmer_id, name, username, password FROM farmer WHERE username=?";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, username.trim());
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				String storedPassword = rs.getString("password");
				String farmerId = rs.getString("farmer_id");
				String farmerName = rs.getString("name");

				if (PasswordUtil.verifyPassword(password, storedPassword)) {
					// Transparently migrate plaintext password to salted hash
					PasswordUtil.upgradePasswordIfLegacy(con, "farmer", "farmer_id", farmerId, password, storedPassword);

					HttpSession oldSession = request.getSession(false);
					if (oldSession != null) {
						oldSession.invalidate();
					}
					HttpSession session = request.getSession(true);
					session.setAttribute("role", "farmer");
					session.setAttribute("farmerId", farmerId);
					session.setAttribute("farmerName", farmerName);
					response.sendRedirect("farmerDashboard.jsp");
					return;
				}
			}

			request.setAttribute("error", "Invalid username or password");
			request.getRequestDispatcher("farmerLogin.jsp").forward(request, response);

		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "An internal error occurred. Please try again later.");
			request.getRequestDispatcher("farmerLogin.jsp").forward(request, response);
		}
	}
}
