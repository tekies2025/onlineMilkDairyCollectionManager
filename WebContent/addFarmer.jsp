<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= HtmlUtil.escapeHtml((String) request.getAttribute("error")) %></div>
		<% } %>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg"><%= HtmlUtil.escapeHtml((String) request.getAttribute("message")) %></div>
		<% } %>
		<form action="AddFarmerServlet" method="post">
			<label>Full Name</label>
			<input type="text" name="name" required maxlength="100">
			<label>Contact Number</label>
			<input type="text" name="contact" required maxlength="20">
			<label>Address</label>
			<input type="text" name="address" required maxlength="200">
			<label>Username (for farmer login)</label>
			<input type="text" name="username" required maxlength="50" autocomplete="username">
			<label>Password (for farmer login)</label>
			<input type="password" name="password" required maxlength="100" autocomplete="new-password">
			<input type="submit" value="Add Farmer">
		</form>
	</div>
</body>
</html>
