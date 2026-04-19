package web.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;


 
public class LoginServiceTest {

	private static final String CHROMEDRIVER_PATH =
			"/Users/karun/.cache/selenium/chromedriver/mac-arm64/146.0.7680.80/chromedriver";

	private static final String LOGIN_HTML_URL =
			"file:///Users/karun/Downloads/7.1P-resources/pages/login.html";
	// =============================================

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private WebDriver driver;

	private void sleep(long sec) {
		try {
			Thread.sleep(sec * 1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	private String dobForAge(int years) {
		return LocalDate.now().minusYears(years).format(FMT);
	}

	@Before
	public void setUp() {
		System.setProperty("webdriver.chrome.driver", CHROMEDRIVER_PATH);
		driver = new ChromeDriver();
		driver.navigate().to(LOGIN_HTML_URL);
		sleep(2);
	}

	@After
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

	/** Fills the login form and submits. */
	private void submitLogin(String username, String password, String dob) {
		WebElement ele = driver.findElement(By.id("username"));
		ele.clear();
		if (username != null) ele.sendKeys(username);

		ele = driver.findElement(By.id("passwd"));
		ele.clear();
		if (password != null) ele.sendKeys(password);

		WebElement dobEle = driver.findElement(By.id("dob"));
		dobEle.clear();
		if (dob != null) {
			try {
				dobEle.sendKeys(dob);
			} catch (Exception ignored) { /* fall through to JS */ }
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].value=arguments[1];", dobEle, dob);
		}

		driver.findElement(By.cssSelector("[type=submit]")).submit();
		sleep(2);
	}

	// ==========================================================================
	//  Positive tests
	// ==========================================================================

	@Test
	public void testLoginSuccess_validCredentials() {
		submitLogin("ahsan", "ahsan_pass", dobForAge(25));
		Assert.assertEquals("success", driver.getTitle());
	}

	@Test
	public void testLoginSuccess_ageExactlyMin_18() {
		submitLogin("ahsan", "ahsan_pass", dobForAge(18));
		Assert.assertEquals("success", driver.getTitle());
	}

	// ==========================================================================
	//  Negative tests — credentials
	// ==========================================================================

	@Test
	public void testLoginFail_wrongPassword() {
		submitLogin("ahsan", "wrong_pass", dobForAge(25));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_wrongUsername() {
		submitLogin("bob", "ahsan_pass", dobForAge(25));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_emptyUsername() {
		submitLogin("", "ahsan_pass", dobForAge(25));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_emptyPassword() {
		submitLogin("ahsan", "", dobForAge(25));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_usernameCaseSensitive() {
		submitLogin("AHSAN", "ahsan_pass", dobForAge(25));
		Assert.assertEquals("fail", driver.getTitle());
	}

	
	@Test
	public void testLoginFail_underage_17() {
		submitLogin("ahsan", "ahsan_pass", dobForAge(17));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_overMaxAge_121() {
		submitLogin("ahsan", "ahsan_pass", dobForAge(121));
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_dobInFuture() {
		String future = LocalDate.now().plusYears(1).format(FMT);
		submitLogin("ahsan", "ahsan_pass", future);
		Assert.assertEquals("fail", driver.getTitle());
	}

	@Test
	public void testLoginFail_emptyDob() {
		submitLogin("ahsan", "ahsan_pass", "");
		Assert.assertEquals("fail", driver.getTitle());
	}
}