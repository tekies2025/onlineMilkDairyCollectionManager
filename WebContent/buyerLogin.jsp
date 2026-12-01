<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.dairy.util.HtmlUtil"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Milk Buyer Login</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="container">
		<h2>Milk Buyer Login</h2>
		<p style="color:#666;">Login with the username/password given by the Dairy Admin.</p>
		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= HtmlUtil.escapeHtml((String) request.getAttribute("error")) %></div>
		<% } %>
		<form action="BuyerLoginServlet" method="post">
			<label>Username</label>
			<input type="text" name="username" required autocomplete="username">
			<label>Password</label>
			<input type="password" name="password" required autocomplete="current-password">
			<input type="submit" value="Login">
		</form>
		<p style="margin-top:15px;"><a href="index.jsp">&larr; Back to Home</a></p>
	</div>
</body>
</html>
