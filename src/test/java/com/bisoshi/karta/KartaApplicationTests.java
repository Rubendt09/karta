package com.bisoshi.karta;

import com.bisoshi.karta.modules.auth.model.Role;
import com.bisoshi.karta.modules.auth.model.User;
import com.bisoshi.karta.modules.auth.repository.UserRepository;
import com.bisoshi.karta.security.PasswordEncoder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class KartaApplicationTests {

	// Hash generado con BCryptPasswordEncoder de Spring Security para "admin123"
	private static final String SPRING_BCRYPT_HASH = "$2a$10$gkBqtwOyWH5UO7EBPGm3AOpbpcV1Rk4v.0mBgLUEU1egTnOudq53S";

	@Inject
	UserRepository userRepository;

	@Inject
	PasswordEncoder passwordEncoder;

	@BeforeEach
	void seedUsers() {
		QuarkusTransaction.requiringNew().run(() -> {
			createUserIfMissing("admin@karta.com", SPRING_BCRYPT_HASH, Role.ADMIN);
			createUserIfMissing("invitado@karta.com", passwordEncoder.encode("secret123"), Role.INVITADO);
		});
	}

	private void createUserIfMissing(String email, String passwordHash, Role role) {
		if (userRepository.findByEmail(email).isEmpty()) {
			User user = new User();
			user.setEmail(email);
			user.setName(email);
			user.setPasswordHash(passwordHash);
			user.setRole(role);
			user.setActive(true);
			userRepository.persist(user);
		}
	}

	@Test
	void contextLoads() {
		given().when().get("/actuator/health").then().statusCode(200).body("status", equalTo("UP"));
	}

	@Test
	void passwordEncoderIsCompatibleWithSpringHashes() {
		assertTrue(passwordEncoder.matches("admin123", SPRING_BCRYPT_HASH));
		assertFalse(passwordEncoder.matches("wrong", SPRING_BCRYPT_HASH));
		assertTrue(passwordEncoder.matches("abc", passwordEncoder.encode("abc")));
	}

	@Test
	void loginReturnsTokensAndAllowsAccessToProtectedEndpoints() {
		String token = login("admin@karta.com", "admin123");

		given().auth().oauth2(token)
				.when().get("/api/v1/auth/me")
				.then().statusCode(200)
				.body("data.email", equalTo("admin@karta.com"))
				.body("data.role", equalTo("ADMIN"));

		given().auth().oauth2(token)
				.when().get("/api/v1/admin/dashboard")
				.then().statusCode(200)
				.body("success", equalTo(true));
	}

	@Test
	void invalidCredentialsReturn401() {
		given().contentType(ContentType.JSON)
				.body("{\"email\":\"admin@karta.com\",\"password\":\"wrong\"}")
				.when().post("/api/v1/auth/login")
				.then().statusCode(401)
				.body("message", equalTo("Invalid credentials"));
	}

	@Test
	void missingTokenReturns401() {
		given().when().get("/api/v1/projects")
				.then().statusCode(401)
				.body("message", equalTo("No autenticado"));
	}

	@Test
	void nonAdminGets403OnAdminEndpoints() {
		String token = login("invitado@karta.com", "secret123");
		given().auth().oauth2(token)
				.when().get("/api/v1/admin/dashboard")
				.then().statusCode(403);
		given().auth().oauth2(token)
				.when().get("/api/v1/users")
				.then().statusCode(403);
	}

	@Test
	void refreshTokenCannotBeUsedAsAccessToken() {
		String refreshToken = given().contentType(ContentType.JSON)
				.body("{\"email\":\"admin@karta.com\",\"password\":\"admin123\"}")
				.when().post("/api/v1/auth/login")
				.then().statusCode(200)
				.extract().path("data.refreshToken");

		given().auth().oauth2(refreshToken)
				.when().get("/api/v1/auth/me")
				.then().statusCode(401);

		given().contentType(ContentType.JSON)
				.body("{\"refreshToken\":\"" + refreshToken + "\"}")
				.when().post("/api/v1/auth/refresh")
				.then().statusCode(200)
				.body("data.token", notNullValue());
	}

	@Test
	void validationErrorsReturn400() {
		given().contentType(ContentType.JSON)
				.body("{\"email\":\"not-an-email\",\"password\":\"\"}")
				.when().post("/api/v1/auth/login")
				.then().statusCode(400)
				.body("message", equalTo("Validation failed"));
	}

	private String login(String email, String password) {
		return given().contentType(ContentType.JSON)
				.body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
				.when().post("/api/v1/auth/login")
				.then().statusCode(200)
				.body("data.token", notNullValue())
				.extract().path("data.token");
	}
}
