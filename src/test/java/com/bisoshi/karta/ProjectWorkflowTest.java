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

import java.nio.charset.StandardCharsets;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class ProjectWorkflowTest {

    @Inject
    UserRepository userRepository;

    @Inject
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedOwner() {
        QuarkusTransaction.requiringNew().run(() -> {
            if (userRepository.findByEmail("owner@karta.com").isEmpty()) {
                User user = new User();
                user.setEmail("owner@karta.com");
                user.setName("Owner");
                user.setPasswordHash(passwordEncoder.encode("owner123"));
                user.setRole(Role.ADMIN);
                user.setActive(true);
                userRepository.persist(user);
            }
        });
    }

    @Test
    void projectDocumentAndChatWorkflow() {
        String token = given().contentType(ContentType.JSON)
                .body("{\"email\":\"owner@karta.com\",\"password\":\"owner123\"}")
                .when().post("/api/v1/auth/login")
                .then().statusCode(200)
                .extract().path("data.token");

        String projectId = given().auth().oauth2(token).contentType(ContentType.JSON)
                .body("{\"name\":\"Proyecto Quarkus\",\"description\":\"demo\"}")
                .when().post("/api/v1/projects")
                .then().statusCode(200)
                .body("data.name", equalTo("Proyecto Quarkus"))
                .extract().path("data.id");

        String documentId = given().auth().oauth2(token)
                .multiPart("file", "hola.txt", "hola mundo".getBytes(StandardCharsets.UTF_8), "text/plain")
                .multiPart("name", "hola.txt")
                .multiPart("priority", "MEDIA")
                .when().post("/api/v1/projects/" + projectId + "/documents")
                .then().statusCode(200)
                .body("data.fileSize", equalTo(10))
                .body("data.mimeType", equalTo("text/plain"))
                .extract().path("data.id");

        given().auth().oauth2(token)
                .when().get("/api/v1/projects/" + projectId + "/documents/" + documentId + "/download")
                .then().statusCode(200)
                .header("Content-Disposition", containsString("hola.txt"))
                .body(equalTo("hola mundo"));

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body("{\"message\":\"hola\",\"documentIds\":[]}")
                .when().post("/api/v1/projects/" + projectId + "/chat")
                .then().statusCode(200)
                .contentType(containsString("text/event-stream"))
                .body(containsString("event:error"));

        given().auth().oauth2(token)
                .when().get("/api/v1/admin/activity?module=DOCUMENT")
                .then().statusCode(200)
                .body("data.action", hasItem("CREATE"))
                .body("data[0].ipAddress", notNullValue());

        given().auth().oauth2(token)
                .when().delete("/api/v1/projects/" + projectId + "/documents/" + documentId)
                .then().statusCode(200)
                .body("success", equalTo(true));
    }
}
