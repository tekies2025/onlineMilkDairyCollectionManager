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
<title>Buyer Bill</title>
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
		<h2>Generate Buyer Bill</h2>

		<% if (request.getAttribute("message") != null) { %>
			<div class="msg">
				<%= request.getAttribute("message") %><br>
				Buyer ID: <%= request.getAttribute("buyerId") %><br>
				Period: <%= request.getAttribute("fromDate") %> to <%= request.getAttribute("toDate") %><br>
				<b>Total Amount: Rs. <%= request.getAttribute("totalAmount") %></b>
			</div>
		<% } %>

		<form action="BuyerBillServlet" method="post">
			<label>Buyer ID</label>
			<input type="text" name="buyerId" placeholder="e.g. B101" required>
			<label>From Date</label>
			<input type="date" name="fromDate" required>
			<label>To Date</label>
			<input type="date" name="toDate" required>
			<input type="submit" value="Generate Bill">
		</form>
	</div>
</body>
</html>
