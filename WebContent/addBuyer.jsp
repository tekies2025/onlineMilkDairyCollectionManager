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
<title>Add Buyer</title>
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
		<h2>Add Milk Buyer (Customer)</h2>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg"><%= request.getAttribute("message") %></div>
		<% } %>
		<form action="AddBuyerServlet" method="post">
			<label>Full Name</label>
			<input type="text" name="name" required>
			<label>Contact Number</label>
			<input type="text" name="contact" required>
			<label>Address</label>
			<input type="text" name="address" required>
			<label>Username (for buyer login)</label>
			<input type="text" name="username" required>
			<label>Password (for buyer login)</label>
			<input type="password" name="password" required>
			<input type="submit" value="Add Buyer">
		</form>
	</div>
</body>
</html>
