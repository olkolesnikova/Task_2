import base.BaseTest;
import config.ApiConfig;
import endpoints.Endpoints;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class RegisterUserTest extends BaseTest {

    @Test
    @DisplayName("Успешная регистрация пользователя")

    void registerUserSuccess() {

        Response response =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(user)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        response.then()
                .statusCode(200)
                .assertThat().body("success", equalTo(true))
                .assertThat().body("accessToken", notNullValue())
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .assertThat().body("user.password", equalTo(user.getPassword()));

        accessToken = response.path("accessToken");
        System.out.println("Access Token: " + accessToken);
        System.out.println(response);

    }

    @Test
    @DisplayName("Неуспешная регистрация с существующим пользователем")

    void registerUserWithExistData() {

        Response response =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(user)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        response.then()
                .statusCode(200)
                .assertThat().body("success", equalTo(true))
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .assertThat().body("user.password", equalTo(user.getPassword()))
                .assertThat().body("accessToken", notNullValue());

        accessToken = response.path("accessToken");

        Response responseWithExistData =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(user)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        responseWithExistData.then()
                .statusCode(403)
                .assertThat().body("success", equalTo(false))
                .assertThat().body("message", equalTo("User already exists"));

    }

    @Test
    @DisplayName("Регистрация пользователя без обязательного поля email")

    void registerUserWithoutEmail() {

        Map<String, String> body = new HashMap<>();
        body.put("password", "12345");
        body.put("name", "Alex");

        Response response =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(body)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        response.then()
                .statusCode(403)
                .assertThat().body("success", equalTo(false))
                .assertThat().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Регистрация пользователя без обязательного поля password")

    void registerUserWithoutPassword() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "test123@yandex.ru");
        body.put("name", "Alex");

        Response response =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(body)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        response.then()
                .statusCode(403)
                .assertThat().body("success", equalTo(false))
                .assertThat().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Регистрация пользователя без обязательного поля name")

    void registerUserWithoutName() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "test123@yandex.ru");
        body.put("password", "12345");

        Response response =
                given()
                        .header("Content-Type", ApiConfig.CONTENT_TYPE)
                        .body(body)
                        .when()
                        .post(Endpoints.REGISTER_USER);

        response.then()
                .statusCode(403)
                .assertThat().body("success", equalTo(false))
                .assertThat().body("message", equalTo("Email, password and name are required fields"));
    }
}
