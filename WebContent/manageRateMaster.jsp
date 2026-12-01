<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>
<%@ page import="com.dairy.util.DBConnection"%>
<%@ page import="com.dairy.util.HtmlUtil"%>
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
		<%
			String rateError = (String) session.getAttribute("rateError");
			String rateSuccess = (String) session.getAttribute("rateSuccess");
			if (rateError != null) {
				session.removeAttribute("rateError");
		%>
			<div class="error"><%= HtmlUtil.escapeHtml(rateError) %></div>
		<%
			}
			if (rateSuccess != null) {
				session.removeAttribute("rateSuccess");
		%>
			<div class="msg"><%= HtmlUtil.escapeHtml(rateSuccess) %></div>
		<%
			}
		%>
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
			<input type="number" step="0.1" min="0" max="100" name="fatFrom" required>
			<label>Fat To</label>
			<input type="number" step="0.1" min="0" max="100" name="fatTo" required>
			<label>SNF From <span class="helper-text">(use 0 to 100 if this dairy doesn't test SNF)</span></label>
			<input type="number" step="0.1" min="0" max="100" name="snfFrom" required>
			<label>SNF To</label>
			<input type="number" step="0.1" min="0" max="100" name="snfTo" required>
			<label>Rate per Liter (Rs.)</label>
			<input type="number" step="0.01" min="0.01" name="rate" required>
			<input type="submit" value="Add Rate">
		</form>

		<h3 style="margin-top:30px;">Existing Rates</h3>
		<table>
			<tr>
				<th>ID</th><th>Category</th><th>Milk Type</th><th>Fat Range</th><th>SNF Range</th><th>Rate/L</th><th>Action</th>
			</tr>
			<%
				try (Connection con = DBConnection.getConnection();
					 Statement st = (con != null) ? con.createStatement() : null;
					 ResultSet rs = (st != null) ? st.executeQuery("SELECT * FROM rate_master ORDER BY category, milk_type") : null) {
					while (rs != null && rs.next()) {
			%>
			<tr>
				<td><%= rs.getInt("id") %></td>
				<td><%= HtmlUtil.escapeHtml(rs.getString("category")) %></td>
				<td><%= HtmlUtil.escapeHtml(rs.getString("milk_type")) %></td>
				<td><%= rs.getDouble("fat_from") %> - <%= rs.getDouble("fat_to") %></td>
				<td><%= rs.getDouble("snf_from") %> - <%= rs.getDouble("snf_to") %></td>
				<td>Rs.<%= rs.getDouble("rate_per_liter") %></td>
				<td>
					<form action="DeleteRateServlet" method="post" style="display:inline;" onsubmit="return confirm('Delete this rate?');">
						<input type="hidden" name="id" value="<%= rs.getInt("id") %>">
						<button type="submit" style="background:none; border:none; color:var(--danger); padding:0; margin:0; cursor:pointer; font-weight:600; text-decoration:underline; font-size:inherit; box-shadow:none;">Delete</button>
					</form>
				</td>
			</tr>
			<%
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			%>
		</table>
	</div>
</body>
</html>
