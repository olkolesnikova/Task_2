import base.BaseTest;
import config.TestData;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

public class RegisterUserTest extends BaseTest {

    @Test
    @DisplayName("Успешная регистрация пользователя")
    void registerUserSuccess() {

        Response response = registerUserSteps.registerUserRequest(user);
        registerUserSteps.checkResponseCode(response, 200);
        registerUserSteps.isRequestSuccess(response, true);
        registerUserSteps.checkResponseData(response, user);
        accessToken = registerUserSteps.getAccessToken(response);

    }

    @Test
    @DisplayName("Неуспешная регистрация с существующим пользователем")
    void registerUserWithExistData() {

        Response response = registerUserSteps.registerUserRequest(user);
        registerUserSteps.checkResponseCode(response, 200);
        registerUserSteps.isRequestSuccess(response, true);
        registerUserSteps.checkResponseData(response, user);
        accessToken = registerUserSteps.getAccessToken(response);

        Response responseWithExistData = registerUserSteps.registerUserRequest(user);
        registerUserSteps.checkResponseCode(responseWithExistData, 403);
        registerUserSteps.isRequestSuccess(responseWithExistData, false);
        registerUserSteps.checkResponseAfterRegisterWithExistData(responseWithExistData);

    }

    private static Stream<Arguments> provideUserData() {

        return Stream.of(
                Arguments.of("email", Map.of(
                        "password", TestData.PASSWORD,
                        "name", TestData.NAME
                )),
                Arguments.of("password", Map.of(
                        "email", TestData.EMAIL,
                        "name", TestData.NAME
                )),
                Arguments.of("name", Map.of(
                        "email", TestData.EMAIL,
                        "password", TestData.PASSWORD
                ))
        );
    }

    @ParameterizedTest(name = "Регистрация пользователя без обязательного поля {0}")
    @MethodSource("provideUserData")
    void registerUserWithoutRequiredFields(String missingField, Map<String, String> userData) {

        Response response = registerUserSteps.registerUserRequestWithoutRequiredField(userData);
        registerUserSteps.checkResponseCode(response, 403);
        registerUserSteps.isRequestSuccess(response, false);
        registerUserSteps.checkResponseAfterRegisterWithoutRequiredField(response);

    }
}
