<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
<title>Add Farmer</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="adminDashboard.jsp">&larr; Dashboard</a>
		</div>
	</div>
	<div class="container">
		<h2>Add Milk Seller (Farmer)</h2>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg"><%= request.getAttribute("message") %></div>
		<% } %>
		<form action="AddFarmerServlet" method="post">
			<label>Full Name</label>
			<input type="text" name="name" required>
			<label>Contact Number</label>
			<input type="text" name="contact" required>
			<label>Address</label>
			<input type="text" name="address" required>
			<label>Username (for farmer login)</label>
			<input type="text" name="username" required>
			<label>Password (for farmer login)</label>
			<input type="password" name="password" required>
			<input type="submit" value="Add Farmer">
		</form>
	</div>
</body>
</html>
