package com.pages;

import io.restassured.response.Response;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import io.qameta.allure.Step;

public class ApiAssertions {

    @Step("Проверяем статус‑код ответа: {expectedStatusCode}")
    public static void assertStatusCode(Response response, int expectedStatusCode) {
        assertThat("Статус‑код ответа не соответствует ожидаемому",
                response.statusCode(),
                equalTo(expectedStatusCode));
    }

    @Step("Проверяем успешную регистрацию: статус 200 и наличие accessToken")
    public static void assertUserRegistrationSuccess(Response response) {
        assertStatusCode(response, 200);
        assertThat("Поле 'accessToken' отсутствует в ответе",
                response.jsonPath().getString("accessToken"),
                notNullValue());
    }

    @Step("Проверяем успешное удаление пользователя: статус 202")
    public static void assertUserDeletionSuccess(Response response) {
        assertStatusCode(response, 202);
    }
}

