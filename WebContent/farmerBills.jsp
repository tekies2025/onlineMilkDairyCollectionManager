<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>
<%@ page import="com.dairy.util.DBConnection"%>
<%@ page import="com.dairy.util.HtmlUtil"%>
<%
	if (session.getAttribute("role") == null || !"farmer".equals(session.getAttribute("role"))) {
		response.sendRedirect("farmerLogin.jsp");
		return;
	}
	String farmerId = (String) session.getAttribute("farmerId");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>My Bills</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="farmerDashboard.jsp">&larr; Dashboard</a>
		</div>
	</div>
	<div class="container" style="max-width:900px;">
		<h2>My Bills</h2>
		<table>
			<tr>
				<th>From Date</th><th>To Date</th><th>Total Amount</th><th>Status</th>
			</tr>
			<%
				try (Connection con = DBConnection.getConnection();
					 PreparedStatement ps = (con != null) ? con.prepareStatement("SELECT * FROM bill WHERE type='Seller' AND ref_id=? ORDER BY id DESC") : null) {
					if (ps != null) {
						ps.setString(1, farmerId);
						try (ResultSet rs = ps.executeQuery()) {
							while (rs.next()) {
			%>
			<tr>
				<td><%= rs.getDate("from_date") %></td>
				<td><%= rs.getDate("to_date") %></td>
				<td>Rs.<%= rs.getDouble("total_amount") %></td>
				<td><%= HtmlUtil.escapeHtml(rs.getString("status")) %></td>
			</tr>
			<%
							}
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			%>
		</table>
	</div>
</body>
</html>
