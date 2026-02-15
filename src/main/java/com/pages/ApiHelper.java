package com.pages;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Map;

public class ApiHelper {

    private static final String BASE_API_URL = "https://code.s3.yandex.net/qa-automation-engineer/python-full/diploma/Api-Stellar_Burgers.pdf";

    /**
     * Метод регистрации пользователя через API.
     * Отправляет запрос и возвращает тело ответа в виде Map.
     */
    public static Map<String, Object> registerUser(Map<String, Object> userData) {
        Response response = RestAssured
                .given()
                .contentType("application/json")
                .body(userData)
                .when()
                .post(BASE_API_URL + "/api/auth/register")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Map<String, Object> responseMap = response.as(Map.class);
        return responseMap;
    }

    /**
     * Метод удаления пользователя по accessToken.
     */
    public static void deleteCurrentUser(String accessToken) {
        RestAssured
                .given()
                .header("Authorization", accessToken)
                .when()
                .delete(BASE_API_URL + "/api/auth/user")
                .then()
                .statusCode(202);
    }
}
