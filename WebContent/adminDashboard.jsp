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
<title>Admin Dashboard</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="adminDashboard.jsp">Dashboard</a>
		<a href="LogoutServlet">Logout (<%= session.getAttribute("username") %>)</a>
		</div>
	</div>
	<div class="container">
		<h1>Admin Dashboard</h1>
		<p>Welcome, <%= session.getAttribute("username") %>. Manage your dairy operations below.</p>
		<div class="menu-list">
			<a href="addFarmer.jsp">Add Milk Seller (Farmer)</a>
			<a href="addBuyer.jsp">Add Milk Buyer (Customer)</a>
			<a href="manageRateMaster.jsp">Manage Rate Master</a>
			<a href="milkEntry.jsp">Daily Milk Entry (Collection from Farmer)</a>
			<a href="milkSaleEntry.jsp">Daily Milk Sale Entry (to Buyer)</a>
			<a href="sellerBill.jsp">Generate Seller Bill</a>
			<a href="buyerBill.jsp">Generate Buyer Bill</a>
			<a href="ReportServlet">View Reports</a>
		</div>
	</div>
</body>
</html>
