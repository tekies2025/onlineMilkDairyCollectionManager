<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>
<%@ page import="com.dairy.util.DBConnection"%>
<%
	if (session.getAttribute("role") == null || !"admin".equals(session.getAttribute("role"))) {
		response.sendRedirect("adminLogin.jsp");
		return;
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Manage Rate Master</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="adminDashboard.jsp">&larr; Dashboard</a>
		</div>
	</div>
	<div class="container" style="max-width:900px;">
		<h2>Manage Rate Master</h2>
		<p style="color:#666;">Set milk rates separately for <b>Farmer</b> (purchase rate, based on Fat/SNF slab)
			and <b>Buyer</b> (sale rate). For Buyer rows you can use Fat 0-100 and SNF 0-100 to cover the full range.</p>

		<form action="AddRateServlet" method="post">
			<label>Category</label>
			<select name="category" required>
				<option value="Farmer">Farmer (Purchase Rate)</option>
				<option value="Buyer">Buyer (Sale Rate)</option>
			</select>
			<label>Milk Type</label>
			<select name="milkType" required>
				<option value="Cow">Cow</option>
				<option value="Buffalo">Buffalo</option>
			</select>
			<label>Fat From</label>
			<input type="number" step="0.1" name="fatFrom" required>
			<label>Fat To</label>
			<input type="number" step="0.1" name="fatTo" required>
			<label>SNF From <span class="helper-text">(use 0 to 100 if this dairy doesn't test SNF)</span></label>
			<input type="number" step="0.1" name="snfFrom" required>
			<label>SNF To</label>
			<input type="number" step="0.1" name="snfTo" required>
			<label>Rate per Liter (Rs.)</label>
			<input type="number" step="0.01" name="rate" required>
			<input type="submit" value="Add Rate">
		</form>

		<h3 style="margin-top:30px;">Existing Rates</h3>
		<table>
			<tr>
				<th>ID</th><th>Category</th><th>Milk Type</th><th>Fat Range</th><th>SNF Range</th><th>Rate/L</th><th>Action</th>
			</tr>
			<%
				Connection con = null;
				try {
					con = DBConnection.getConnection();
					Statement st = con.createStatement();
					ResultSet rs = st.executeQuery("SELECT * FROM rate_master ORDER BY category, milk_type");
					while (rs.next()) {
			%>
			<tr>
				<td><%= rs.getInt("id") %></td>
				<td><%= rs.getString("category") %></td>
				<td><%= rs.getString("milk_type") %></td>
				<td><%= rs.getDouble("fat_from") %> - <%= rs.getDouble("fat_to") %></td>
				<td><%= rs.getDouble("snf_from") %> - <%= rs.getDouble("snf_to") %></td>
				<td>Rs.<%= rs.getDouble("rate_per_liter") %></td>
				<td><a href="DeleteRateServlet?id=<%= rs.getInt("id") %>" onclick="return confirm('Delete this rate?');">Delete</a></td>
			</tr>
			<%
					}
				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					if (con != null) con.close();
				}
			%>
		</table>
	</div>
</body>
</html>
