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
<title>Daily Milk Sale Entry</title>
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
		<h2>Daily Milk Sale Entry (to Buyer)</h2>

		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= HtmlUtil.escapeHtml((String) request.getAttribute("error")) %></div>
		<% } %>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg"><%= HtmlUtil.escapeHtml((String) request.getAttribute("message")) %></div>
		<% } %>
		<% if ("no".equals(request.getAttribute("found"))) { %>
			<div class="error">No buyer found with ID: <%= HtmlUtil.escapeHtml((String) request.getAttribute("searchedId")) %></div>
		<% } %>

		<!-- Step 1: Search buyer by Unique ID -->
		<form action="SearchBuyerServlet" method="get">
			<label>Enter Buyer's Unique ID</label>
			<input type="text" name="buyerId" placeholder="e.g. B101" required
				value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("buyerId")) %>">
			<input type="submit" value="Search Buyer">
		</form>

		<!-- Step 2: Show entry form only if buyer was found -->
		<% if ("yes".equals(request.getAttribute("found"))) { %>
			<hr style="margin:25px 0;">
			<form action="SaveMilkSaleServlet" method="post">
				<label>Buyer ID</label>
				<input type="text" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("buyerId")) %>" readonly>
				<input type="hidden" name="buyerId" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("buyerId")) %>">

				<label>Buyer Name</label>
				<input type="text" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("buyerName")) %>" readonly>

				<label>Date</label>
				<input type="date" name="entryDate" value="<%= new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()) %>" required>

				<label>Milk Type</label>
				<select name="milkType" required>
					<option value="Cow">Cow</option>
					<option value="Buffalo">Buffalo</option>
				</select>

				<label>Quantity (Liters)</label>
				<input type="number" step="0.1" min="0.1" max="10000" name="quantity" required>

				<input type="submit" value="Save Sale Entry">
			</form>
		<% } %>
	</div>
</body>
</html>
