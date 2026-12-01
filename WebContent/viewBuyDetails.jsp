<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>
<%@ page import="com.dairy.util.DBConnection"%>
<%@ page import="com.dairy.util.HtmlUtil"%>
<%
	if (session.getAttribute("role") == null || !"buyer".equals(session.getAttribute("role"))) {
		response.sendRedirect("buyerLogin.jsp");
		return;
	}
	String buyerId = (String) session.getAttribute("buyerId");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>My Buy Details</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="buyerDashboard.jsp">&larr; Dashboard</a>
		</div>
	</div>
	<div class="container" style="max-width:900px;">
		<h2>My Buy Details</h2>
		<table>
			<tr>
				<th>Date</th><th>Milk Type</th><th>Qty (L)</th><th>Rate</th><th>Amount</th>
			</tr>
			<%
				try (Connection con = DBConnection.getConnection();
					 PreparedStatement ps = (con != null) ? con.prepareStatement("SELECT * FROM milk_sale WHERE buyer_id=? ORDER BY entry_date DESC") : null) {
					if (ps != null) {
						ps.setString(1, buyerId);
						try (ResultSet rs = ps.executeQuery()) {
							while (rs.next()) {
			%>
			<tr>
				<td><%= rs.getDate("entry_date") %></td>
				<td><%= HtmlUtil.escapeHtml(rs.getString("milk_type")) %></td>
				<td><%= rs.getDouble("quantity") %></td>
				<td>Rs.<%= rs.getDouble("rate") %></td>
				<td>Rs.<%= rs.getDouble("amount") %></td>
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
