package web.handler;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import web.service.LoginService;

public class LoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws IOException, ServletException {
		System.out.println("[LoginServlet] GET");
		doPost(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws IOException, ServletException {
		System.out.println("[LoginServlet] POST");

		String username = req.getParameter("username");
		String password = req.getParameter("passwd");
		String dob      = req.getParameter("dob");

		System.out.println("Username/password/dob: " + username + ", " + password + ", " + dob);

		String loginStatus = "fail";
		String reason      = computeReason(username, password, dob);

		if (LoginService.login(username, password, dob)) {
			loginStatus = "success";
			reason      = "Welcome";
		}

		resp.setContentType("text/html; charset=UTF-8");
		StringBuilder html = new StringBuilder();
		html.append("<html>");
		html.append("<head><title>").append(loginStatus).append("</title></head>");
		html.append("<body>");
		html.append("<h2>Login status: ").append(loginStatus).append("</h2>");
		html.append("<div id=\"result\">").append(loginStatus).append("</div>");
		html.append("<div id=\"reason\">").append(reason).append("</div>");
		html.append("</body>");
		html.append("</html>");

		PrintWriter writer = resp.getWriter();
		writer.println(html.toString());
	}

	private String computeReason(String username, String password, String dob) {
		if (username == null || username.isEmpty()) return "Missing username";
		if (password == null || password.isEmpty()) return "Missing password";
		if (!LoginService.REGISTERED_USERNAME.equals(username)
				|| !LoginService.REGISTERED_PASSWORD.equals(password)) return "Invalid credentials";
		if (!LoginService.isValidDobFormat(dob)) return "Invalid DoB format";
		int age = LoginService.calculateAge(dob);
		if (age < 0) return "DoB cannot be in the future";
		if (age < LoginService.MIN_AGE) return "User must be at least " + LoginService.MIN_AGE + " years old";
		if (age > LoginService.MAX_AGE) return "Age exceeds maximum allowed";
		return "Authentication failed";
	}
}