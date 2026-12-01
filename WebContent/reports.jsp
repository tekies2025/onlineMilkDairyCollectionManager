<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.time.LocalDate"%>
<%
	if (session.getAttribute("role") == null || !"admin".equals(session.getAttribute("role"))) {
		response.sendRedirect("adminLogin.jsp");
		return;
	}
	if (request.getAttribute("totalCollection") == null) {
		response.sendRedirect("ReportServlet");
		return;
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Reports</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="navbar no-print">
		<span class="brand">🥛 Dairy Manager</span>
		<div class="nav-right">
		<a href="adminDashboard.jsp">&larr; Dashboard</a>
		</div>
	</div>
	<div class="container" style="max-width:900px;">
		<div style="display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:10px;">
			<h2 style="margin-bottom:0; border-bottom:none; padding-bottom:0;">Reports</h2>
			<button class="no-print secondary" onclick="window.print()" type="button">🖨️ View / Download as PDF</button>
		</div>
		<p class="helper-text" style="margin-top:-4px;">Generated on <%= LocalDate.now() %>. Use the button above, then choose "Save as PDF" in the print dialog.</p>
		<div class="card-row">
			<div class="card">
				<h3>Rs. <%= request.getAttribute("totalCollection") %></h3>
				<p>Total Collection (from Farmers)</p>
			</div>
			<div class="card">
				<h3>Rs. <%= request.getAttribute("totalSale") %></h3>
				<p>Total Sell (to Buyers)</p>
			</div>
			<div class="card">
				<h3>Rs. <%= request.getAttribute("totalProfit") %></h3>
				<p>Total Profit</p>
			</div>
			<div class="card">
				<h3><%= request.getAttribute("totalFarmers") %></h3>
				<p>Total Farmers</p>
			</div>
			<div class="card">
				<h3><%= request.getAttribute("totalBuyers") %></h3>
				<p>Total Customers (Buyers)</p>
			</div>
		</div>
	</div>
</body>
</html>
