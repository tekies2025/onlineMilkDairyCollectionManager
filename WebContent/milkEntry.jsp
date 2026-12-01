<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="com.dairy.util.HtmlUtil"%>
<%
	if (session.getAttribute("role") == null || !"admin".equals(session.getAttribute("role"))) {
		response.sendRedirect("adminLogin.jsp");
		return;
	}
	String today = LocalDate.now().toString(); // yyyy-MM-dd, matches <input type="date">
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Daily Milk Entry</title>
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
		<h2>Daily Milk Entry (Collection from Farmer)</h2>

		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= HtmlUtil.escapeHtml((String) request.getAttribute("error")) %></div>
		<% } %>
		<% if (request.getAttribute("message") != null) { %>
			<div class="msg"><%= HtmlUtil.escapeHtml((String) request.getAttribute("message")) %></div>
		<% } %>
		<% if ("no".equals(request.getAttribute("found"))) { %>
			<div class="error">No farmer found with ID: <%= HtmlUtil.escapeHtml((String) request.getAttribute("searchedId")) %></div>
		<% } %>

		<!-- Step 1: Search farmer by Unique ID -->
		<form action="SearchFarmerServlet" method="get">
			<label>Enter Farmer's Unique ID</label>
			<input type="text" name="farmerId" placeholder="e.g. F101" required
				value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("farmerId")) %>">
			<input type="submit" value="Search Farmer">
		</form>

		<!-- Step 2: Show entry form only if farmer was found -->
		<% if ("yes".equals(request.getAttribute("found"))) { %>
			<hr style="margin:25px 0;">
			<form action="SaveMilkEntryServlet" method="post">
				<label>Farmer ID</label>
				<input type="text" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("farmerId")) %>" readonly>
				<input type="hidden" name="farmerId" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("farmerId")) %>">

				<label>Farmer Name</label>
				<input type="text" value="<%= HtmlUtil.escapeHtml((String) request.getAttribute("farmerName")) %>" readonly>

				<label>Date</label>
				<input type="date" name="entryDate" value="<%= today %>" required>

				<label>Shift</label>
				<select name="shift" required>
					<option value="Morning">Morning</option>
					<option value="Evening">Evening</option>
				</select>

				<label>Milk Type</label>
				<select name="milkType" required>
					<option value="Cow">Cow</option>
					<option value="Buffalo">Buffalo</option>
				</select>

				<label>Fat Reading</label>
				<input type="number" step="0.1" min="0.1" max="50" name="fat" placeholder="e.g. 6.5" required>

				<label>SNF Reading <span class="helper-text">(optional — leave blank if your dairy doesn't record SNF)</span></label>
				<input type="number" step="0.1" min="0" max="50" name="snf" placeholder="e.g. 9.0">

				<label>Quantity (Liters)</label>
				<input type="number" step="0.1" min="0.1" max="10000" name="quantity" required>

				<input type="submit" value="Save Milk Entry">
			</form>
		<% } %>
	</div>
</body>
</html>
