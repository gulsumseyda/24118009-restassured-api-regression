package com.example.api.tests;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;

import com.example.api.base.BaseApiTest;
import com.example.api.config.ApiConfig;
import com.example.api.model.PostPayload;
import io.restassured.http.ContentType;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("GET /posts - okuma senaryolari")
class PostsGetTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("Tek gonderi: status 200, beklenen govde degerleri ve sure kontrolu")
    void getSinglePost_shouldReturnExpectedBody() {
        given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH + "/1")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)                          // status code
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))                   // response body kontrolleri
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("Tek gonderi: cevap JSON sema dosyasina uygun")
    void getSinglePost_shouldMatchJsonSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH + "/1")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("Tek gonderi: cevap Post nesnesine donusturulebilir")
    void getSinglePost_shouldDeserializeToPojo() {
        PostPayload post = given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH + "/1")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .extract().as(PostPayload.class);

        assertThat(post.getId(), is(1));
        assertThat(post.getUserId(), is(1));
        assertThat(post.getTitle(), not(emptyOrNullString()));
    }

    @Test
    @Tag("smoke")
    @DisplayName("Liste: 100 gonderi doner")
    void getAllPosts_shouldReturn100Items() {
        given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .body("size()", equalTo(100))
                .body("id[0]", equalTo(1))
                .body("id", everyItem(greaterThan(0)));
    }

    @Test
    @DisplayName("Query parametresi: userId=1 filtresi sadece o kullanicinin gonderilerini getirir")
    void getPostsByUserId_shouldReturnOnlyThatUsersPosts() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)
        .when()
                .get(ApiConfig.POSTS_PATH)
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .body("size()", equalTo(10))
                .body("userId", everyItem(equalTo(1)));
    }

    @ParameterizedTest(name = "GET /posts/{0} -> id={0}")
    @ValueSource(ints = {1, 2, 50, 100})
    @DisplayName("Parametrik: farkli id'ler icin dogru gonderi gelir")
    void getPostById_shouldReturnMatchingId(int id) {
        given()
                .spec(requestSpec)
                .pathParam("id", id)
        .when()
                .get(ApiConfig.POSTS_PATH + "/{id}")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .body("id", equalTo(id));
    }

    @Test
    @DisplayName("Negatif: olmayan gonderi 404 doner")
    void getUnknownPost_shouldReturn404() {
        given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH + "/99999")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(404);
    }

    @Test
    @DisplayName("Header kontrolu: Content-Type application/json iceriyor")
    void getSinglePost_shouldReturnJsonContentTypeHeader() {
        given()
                .spec(requestSpec)
        .when()
                .get(ApiConfig.POSTS_PATH + "/1")
        .then()
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .statusCode(200)
                .header("Content-Type", containsString("application/json"));
    }
}
