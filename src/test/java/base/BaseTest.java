package base;

import config.ApiConfig;
import data.User;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;


public class BaseTest {

    protected User user;
    protected String accessToken;

    @BeforeEach
    public void setup() {

        RestAssured.baseURI = ApiConfig.BASE_URL;
        RestAssured.filters(new AllureRestAssured());

        user = new User("test" + UUID.randomUUID().toString().substring(0, 6) + "@yandex.ru", "12345", "Alex");
    }

    public void checkResponseCode(Response response, int expectedCode) {

        response.then().statusCode(expectedCode);
    }
}
