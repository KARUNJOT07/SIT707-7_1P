package web.service;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Business logic to handle login functions.
 * Enhanced for SIT707 7.1P — validates username, password AND dob.
 */
public class LoginService {

	public static final String REGISTERED_USERNAME = "ahsan";
	public static final String REGISTERED_PASSWORD = "ahsan_pass";
	public static final int MIN_AGE = 18;
	public static final int MAX_AGE = 120;

	// STRICT resolver + "uuuu" (proleptic year) rejects impossible dates
	// like 1990-02-30 instead of silently adjusting them.
	private static final DateTimeFormatter DOB_FORMAT =
			DateTimeFormatter.ofPattern("uuuu-MM-dd")
			                 .withResolverStyle(ResolverStyle.STRICT);

	public static boolean login(String username, String password, String dob) {
		if (username == null || username.isEmpty()) return false;
		if (password == null || password.isEmpty()) return false;
		if (!REGISTERED_USERNAME.equals(username)) return false;
		if (!REGISTERED_PASSWORD.equals(password)) return false;
		if (!isValidDobFormat(dob)) return false;

		int age = calculateAge(dob);
		if (age < MIN_AGE || age > MAX_AGE) return false;

		return true;
	}

	public static boolean isValidDobFormat(String dob) {
		if (dob == null || dob.isEmpty()) return false;
		try {
			LocalDate.parse(dob, DOB_FORMAT);
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}

	public static int calculateAge(String dob) {
		try {
			LocalDate birth = LocalDate.parse(dob, DOB_FORMAT);
			LocalDate today = LocalDate.now();
			if (birth.isAfter(today)) return -1;
			return Period.between(birth, today).getYears();
		} catch (DateTimeParseException e) {
			return -1;
		}
	}
}