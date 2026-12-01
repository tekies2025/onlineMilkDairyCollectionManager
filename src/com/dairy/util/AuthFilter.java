package com.dairy.util;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Authentication and Authorization Filter.
 * Enforces role-based access control across all JSPs and Servlets.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

	private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
			"/",
			"/index.jsp",
			"/adminLogin.jsp",
			"/AdminLoginServlet",
			"/farmerLogin.jsp",
			"/FarmerLoginServlet",
			"/buyerLogin.jsp",
			"/BuyerLoginServlet",
			"/LogoutServlet"
	));

	private static final Set<String> ADMIN_PATHS = new HashSet<>(Arrays.asList(
			"/adminDashboard.jsp",
			"/addFarmer.jsp",
			"/AddFarmerServlet",
			"/addBuyer.jsp",
			"/AddBuyerServlet",
			"/manageRateMaster.jsp",
			"/AddRateServlet",
			"/DeleteRateServlet",
			"/milkEntry.jsp",
			"/SearchFarmerServlet",
			"/SaveMilkEntryServlet",
			"/milkSaleEntry.jsp",
			"/SearchBuyerServlet",
			"/SaveMilkSaleServlet",
			"/sellerBill.jsp",
			"/SellerBillServlet",
			"/buyerBill.jsp",
			"/BuyerBillServlet",
			"/reports.jsp",
			"/ReportServlet"
	));

	private static final Set<String> FARMER_PATHS = new HashSet<>(Arrays.asList(
			"/farmerDashboard.jsp",
			"/viewSellDetails.jsp",
			"/farmerBills.jsp"
	));

	private static final Set<String> BUYER_PATHS = new HashSet<>(Arrays.asList(
			"/buyerDashboard.jsp",
			"/viewBuyDetails.jsp",
			"/buyerBills.jsp"
	));

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;

		String contextPath = req.getContextPath();
		String path = req.getServletPath();
		if (path == null || path.isEmpty()) {
			String uri = req.getRequestURI();
			path = uri.substring(contextPath.length());
		}
		int semi = path.indexOf(';');
		if (semi >= 0) {
			path = path.substring(0, semi);
		}

		// Ignore static assets
		if (isStaticResource(path)) {
			chain.doFilter(request, response);
			return;
		}

		// Normalize root or directory
		if (path.isEmpty() || path.equals("/")) {
			chain.doFilter(request, response);
			return;
		}

		// Allow public endpoints
		if (PUBLIC_PATHS.contains(path)) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = req.getSession(false);
		String role = (session != null) ? (String) session.getAttribute("role") : null;

		// Admin-only endpoints
		if (ADMIN_PATHS.contains(path)) {
			if (!"admin".equals(role)) {
				res.sendRedirect(contextPath + "/adminLogin.jsp");
				return;
			}
			chain.doFilter(request, response);
			return;
		}

		// Farmer-only endpoints
		if (FARMER_PATHS.contains(path)) {
			if (!"farmer".equals(role)) {
				res.sendRedirect(contextPath + "/farmerLogin.jsp");
				return;
			}
			chain.doFilter(request, response);
			return;
		}

		// Buyer-only endpoints
		if (BUYER_PATHS.contains(path)) {
			if (!"buyer".equals(role)) {
				res.sendRedirect(contextPath + "/buyerLogin.jsp");
				return;
			}
			chain.doFilter(request, response);
			return;
		}

		// Any other resource
		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
	}

	private boolean isStaticResource(String path) {
		String lower = path.toLowerCase();
		return lower.startsWith("/css/")
				|| lower.startsWith("/js/")
				|| lower.startsWith("/images/")
				|| lower.startsWith("/fonts/")
				|| lower.endsWith(".css")
				|| lower.endsWith(".js")
				|| lower.endsWith(".png")
				|| lower.endsWith(".jpg")
				|| lower.endsWith(".jpeg")
				|| lower.endsWith(".gif")
				|| lower.endsWith(".svg")
				|| lower.endsWith(".ico");
	}
}
