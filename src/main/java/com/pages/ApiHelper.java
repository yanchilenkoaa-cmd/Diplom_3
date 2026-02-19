package com.pages;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.Map;

public class ApiHelper {

    /**
     * Метод регистрации пользователя через API.
     * Отправляет POST‑запрос и возвращает полный объект Response.
     */
    @Step("API: Регистрация пользователя")
    public static Response registerUser(Map<String, Object> userData) {
        return RestAssured
                .given()
                .contentType("application/json")
                .body(userData)
                .when()
                .post(Endpoints.REGISTER_USER);
    }

     /**
     * Метод удаления пользователя по accessToken.
     * Отправляет DELETE‑запрос и возвращает полный объект Response.
     */
    @Step("API: Удаление пользователя")
    public static Response deleteCurrentUser(String accessToken) {
        return RestAssured
                .given()
                .header("Authorization", accessToken)
                .when()
                .delete(Endpoints.DELETE_USER);
    }
}
