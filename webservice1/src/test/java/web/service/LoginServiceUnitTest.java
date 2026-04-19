package web.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.junit.Test;

public class LoginServiceUnitTest {

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private String dobForAge(int years) {
		return LocalDate.now().minusYears(years).format(FMT);
	}

	// -------- Happy path --------
	@Test public void testLogin_validCredentialsAndAge_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(25)));
	}

	// -------- Username equivalence classes --------
	@Test public void testLogin_nullUsername_returnsFalse() {
		assertFalse(LoginService.login(null, "ahsan_pass", dobForAge(25)));
	}
	@Test public void testLogin_emptyUsername_returnsFalse() {
		assertFalse(LoginService.login("", "ahsan_pass", dobForAge(25)));
	}
	@Test public void testLogin_wrongUsername_returnsFalse() {
		assertFalse(LoginService.login("bob", "ahsan_pass", dobForAge(25)));
	}
	@Test public void testLogin_usernameCaseSensitive_returnsFalse() {
		assertFalse(LoginService.login("AHSAN", "ahsan_pass", dobForAge(25)));
	}

	// -------- Password equivalence classes --------
	@Test public void testLogin_nullPassword_returnsFalse() {
		assertFalse(LoginService.login("ahsan", null, dobForAge(25)));
	}
	@Test public void testLogin_emptyPassword_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "", dobForAge(25)));
	}
	@Test public void testLogin_wrongPassword_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "wrong_pass", dobForAge(25)));
	}

	// -------- DoB format equivalence classes --------
	@Test public void testLogin_nullDob_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", null));
	}
	@Test public void testLogin_emptyDob_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", ""));
	}
	@Test public void testLogin_wrongDobFormat_slash_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "1990/01/01"));
	}
	@Test public void testLogin_wrongDobFormat_dmy_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "01-01-1990"));
	}
	@Test public void testLogin_nonsenseDob_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "not-a-date"));
	}
	@Test public void testLogin_invalidMonthDob_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "1990-13-01"));
	}
	@Test public void testLogin_invalidDayDob_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "1990-02-30"));
	}

	// -------- Age boundary-value analysis --------
	@Test public void testLogin_ageBelowMin_17_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", dobForAge(17)));
	}
	@Test public void testLogin_ageAtMin_18_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(18)));
	}
	@Test public void testLogin_ageJustAboveMin_19_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(19)));
	}
	@Test public void testLogin_ageJustBelowMax_119_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(119)));
	}
	@Test public void testLogin_ageAtMax_120_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(120)));
	}
	@Test public void testLogin_ageAboveMax_121_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", dobForAge(121)));
	}

	// -------- Future DoB --------
	@Test public void testLogin_dobInFuture_returnsFalse() {
		String future = LocalDate.now().plusYears(1).format(FMT);
		assertFalse(LoginService.login("ahsan", "ahsan_pass", future));
	}

	// -------- Decision table --------
	@Test public void testDecisionTable_TTT_allValid_returnsTrue() {
		assertTrue(LoginService.login("ahsan", "ahsan_pass", dobForAge(30)));
	}
	@Test public void testDecisionTable_TTF_ageOutOfRange_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", dobForAge(10)));
	}
	@Test public void testDecisionTable_TFx_badDobFormat_returnsFalse() {
		assertFalse(LoginService.login("ahsan", "ahsan_pass", "bad-date"));
	}
	@Test public void testDecisionTable_FTT_badCreds_returnsFalse() {
		assertFalse(LoginService.login("wrong", "wrong", dobForAge(30)));
	}
	@Test public void testDecisionTable_FFF_everythingBad_returnsFalse() {
		assertFalse(LoginService.login("", "", "not-a-date"));
	}

	// -------- Helper method tests --------
	@Test public void testIsValidDobFormat_valid_returnsTrue() {
		assertTrue(LoginService.isValidDobFormat("1990-01-01"));
	}
	@Test public void testIsValidDobFormat_null_returnsFalse() {
		assertFalse(LoginService.isValidDobFormat(null));
	}
	@Test public void testIsValidDobFormat_empty_returnsFalse() {
		assertFalse(LoginService.isValidDobFormat(""));
	}
	@Test public void testIsValidDobFormat_badFormat_returnsFalse() {
		assertFalse(LoginService.isValidDobFormat("1990/01/01"));
	}
	@Test public void testCalculateAge_validDob_returnsExpectedAge() {
		String dob = LocalDate.now().minusYears(40).format(FMT);
		assertEquals(40, LoginService.calculateAge(dob));
	}
	@Test public void testCalculateAge_futureDob_returnsMinusOne() {
		String dob = LocalDate.now().plusYears(2).format(FMT);
		assertEquals(-1, LoginService.calculateAge(dob));
	}
	@Test public void testCalculateAge_invalidString_returnsMinusOne() {
		assertEquals(-1, LoginService.calculateAge("not-a-date"));
	}
}