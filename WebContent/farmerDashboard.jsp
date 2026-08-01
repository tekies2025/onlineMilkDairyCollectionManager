<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
	if (session.getAttribute("role") == null || !"farmer".equals(session.getAttribute("role"))) {
		response.sendRedirect("farmerLogin.jsp");
		return;
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Farmer Dashboard</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="farmerDashboard.jsp">Dashboard</a>
		<a href="LogoutServlet">Logout</a>
		</div>
	</div>
	<div class="container">
		<h1>Welcome, <%= session.getAttribute("farmerName") %></h1>
		<p>Farmer ID: <%= session.getAttribute("farmerId") %></p>
		<div class="menu-list">
			<a href="viewSellDetails.jsp">View My Sell Details</a>
			<a href="farmerBills.jsp">View My Bills</a>
		</div>
	</div>
</body>
</html>
