<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Login</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
	<div class="container">
		<h2>Admin Login</h2>
		<% if (request.getAttribute("error") != null) { %>
			<div class="error"><%= request.getAttribute("error") %></div>
		<% } %>
		<form action="AdminLoginServlet" method="post">
			<label>Username</label>
			<input type="text" name="username" required>
			<label>Password</label>
			<input type="password" name="password" required>
			<input type="submit" value="Login">
		</form>
		<p style="margin-top:15px;"><a href="index.jsp">&larr; Back to Home</a></p>
	</div>
</body>
</html>
