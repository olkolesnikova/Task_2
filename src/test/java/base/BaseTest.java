package base;

import config.ApiConfig;
import config.TestData;
import data.User;
import endpoints.Endpoints;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import steps.RegisterUserSteps;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;


public class BaseTest {

    protected User user;
    protected String accessToken;

    protected RegisterUserSteps registerUserSteps;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setup() {

        RestAssured.baseURI = ApiConfig.BASE_URL;
        RestAssured.filters(new AllureRestAssured());

        registerUserSteps = new RegisterUserSteps();

        user = new User("test" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru", TestData.PASSWORD, TestData.NAME);

        accessToken = null;
    }

    @AfterEach
    public void teardown() {
        if (accessToken != null) {
            deleteUser();
        }
    }

    @Step("Удаление пользователя")
    public void deleteUser() {

            given()
                    .header("Authorization", accessToken)
                    .when()
                    .delete(Endpoints.DELETE_USER)
                    .then()
                    .assertThat().statusCode(202)
                    .assertThat().body("success", equalTo(true));

    }
}
