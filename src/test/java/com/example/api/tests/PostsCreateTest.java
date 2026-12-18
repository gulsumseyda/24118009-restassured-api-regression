package com.example.api.tests;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;

import com.example.api.base.BaseApiTest;
import com.example.api.config.ApiConfig;
import com.example.api.model.PostPayload;
import io.restassured.http.ContentType;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * POST /posts - request body iceren senaryolar.
 * JSONPlaceholder verileri gercekten kaydetmez (fake API); yeni kayit icin her zaman id=101 doner.
 */
@DisplayName("POST /posts - olusturma senaryolari (request body ile)")
class PostsCreateTest extends BaseApiTest {

    private static final int EXPECTED_NEW_ID = 101;

    @Test
    @Tag("smoke")
    @DisplayName("POJO govde ile gonderi olusturma: 201, gonderilen alanlar geri doner, id uretilir")
    void createPost_withPojoBody_shouldReturn201AndEchoFields() {
        PostPayload newPost = new PostPayload(7, "Regresyon testi basligi", "Rest Assured ile yazilmis POST testi");

        given()
                .spec(requestSpec)
                .body(newPost)                              // request body (JSON'a otomatik cevrilir)
        .when()
                .post(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(201)                            // status code
                .contentType(ContentType.JSON)
                .body("id", equalTo(EXPECTED_NEW_ID))      // response body kontrolleri
                .body("userId", equalTo(7))
                .body("title", equalTo("Regresyon testi basligi"))
                .body("body", equalTo("Rest Assured ile yazilmis POST testi"));
    }

    @Test
    @DisplayName("Map govde ile gonderi olusturma: 201 ve id alani dolu")
    void createPost_withMapBody_shouldReturn201AndGeneratedId() {
        Map<String, Object> payload = Map.of(
                "userId", 3,
                "title", "Map ile gelen baslik",
                "body", "Govde Map nesnesinden uretildi");

        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("Map ile gelen baslik"));
    }

    @Test
    @DisplayName("Ham JSON metin govdesi ile gonderi olusturma")
    void createPost_withRawJsonString_shouldReturn201() {
        String json = """
                {
                  "userId": 1,
                  "title": "Ham JSON baslik",
                  "body": "Text block ile yazilmis govde"
                }
                """;

        given()
                .spec(requestSpec)
                .body(json)
        .when()
                .post(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(201)
                .body("title", equalTo("Ham JSON baslik"))
                .body("userId", equalTo(1));
    }

    @Test
    @DisplayName("Olusturma cevabi Post nesnesine donusturulup dogrulanir")
    void createPost_responseShouldDeserializeToPojo() {
        PostPayload request = new PostPayload(2, "Nesne baslik", "Nesne govde");

        PostPayload response = given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(201)
                .extract().as(PostPayload.class);

        assertThat(response.getId(), equalTo(EXPECTED_NEW_ID));
        assertThat(response.getTitle(), equalTo(request.getTitle()));
        assertThat(response.getBody(), equalTo(request.getBody()));
    }
}
