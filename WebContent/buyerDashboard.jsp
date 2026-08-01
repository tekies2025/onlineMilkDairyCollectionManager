<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
	if (session.getAttribute("role") == null || !"buyer".equals(session.getAttribute("role"))) {
		response.sendRedirect("buyerLogin.jsp");
		return;
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Buyer Dashboard</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="buyerDashboard.jsp">Dashboard</a>
		<a href="LogoutServlet">Logout</a>
		</div>
	</div>
	<div class="container">
		<h1>Welcome, <%= session.getAttribute("buyerName") %></h1>
		<p>Buyer ID: <%= session.getAttribute("buyerId") %></p>
		<div class="menu-list">
			<a href="viewBuyDetails.jsp">View My Buy Details</a>
			<a href="buyerBills.jsp">View My Bills</a>
		</div>
	</div>
</body>
</html>
