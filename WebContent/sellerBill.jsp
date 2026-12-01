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
<title>Seller Bill</title>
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
		<h2>Generate Seller (Farmer) Bill</h2>

		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= HtmlUtil.escapeHtml((String) request.getAttribute("error")) %></div>
		<% } %>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg">
				<%= HtmlUtil.escapeHtml((String) request.getAttribute("message")) %><br>
				<% if (request.getAttribute("farmerId") != null && request.getAttribute("totalAmount") != null) { %>
					Farmer ID: <%= HtmlUtil.escapeHtml((String) request.getAttribute("farmerId")) %><br>
					Period: <%= HtmlUtil.escapeHtml((String) request.getAttribute("fromDate")) %> to <%= HtmlUtil.escapeHtml((String) request.getAttribute("toDate")) %><br>
					<b>Total Amount: Rs. <%= request.getAttribute("totalAmount") %></b>
				<% } %>
			</div>
		<% } %>

		<form action="SellerBillServlet" method="post">
			<label>Farmer ID</label>
			<input type="text" name="farmerId" placeholder="e.g. F101" required>
			<label>From Date</label>
			<input type="date" name="fromDate" required>
			<label>To Date</label>
			<input type="date" name="toDate" required>
			<input type="submit" value="Generate Bill">
		</form>
	</div>
</body>
</html>
