package steps;

import config.ApiConfig;
import data.User;
import endpoints.Endpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class RegisterUserSteps {

    @Step("Отправка запроса на регистрацию пользователя")

    public Response registerUserRequest(User user) {

        return given()
                .header("Content-Type", ApiConfig.CONTENT_TYPE)
                .body(user)
                .when()
                .post(Endpoints.REGISTER_USER);
    }

    @Step("Отправка запроса на регистрацию пользователя без обязательного поля")

    public Response registerUserRequestWithoutRequiredField(Map<String, String> userData) {

        return given()
                .header("Content-Type", ApiConfig.CONTENT_TYPE)
                .body(userData)
                .when()
                .post(Endpoints.REGISTER_USER);
    }

    @Step("Проверка статус-кода ответа: {expectedCode}")
    public void checkResponseCode(Response response, int expectedCode) {

        response.then().statusCode(expectedCode);
    }

    @Step("Получение access token из ответа")
    public String getAccessToken(Response response) {

        return response.path("accessToken");

    }

    @Step("Проверка успешности запроса: success = {success}")
    public void isRequestSuccess(Response response, boolean success) {
        response.then()
                .assertThat().body("success", equalTo(success));
    }

    @Step("Проверка ответа на соответствие данным, указанным при регистрации или авторизации")
    public void checkResponseData(Response response, User user) {
        response.then()
                .assertThat().body("accessToken", notNullValue())
                .assertThat().body("user.email", equalTo(user.getEmail()))
                .assertThat().body("user.name", equalTo(user.getName()));
    }

    @Step("Проверка сообщения при регистрации существующего пользователя")
    public void checkResponseAfterRegisterWithExistData(Response response) {
        response.then()
                .assertThat().body("message", equalTo("User already exists"));
    }

    @Step("Проверка сообщения при регистрации без обязательного поля")
    public void checkResponseAfterRegisterWithoutRequiredField(Response response) {
        response.then()
                .assertThat().body("message", equalTo("Email, password and name are required fields"));
    }


}
