package com.example.api.base;

import static org.hamcrest.Matchers.lessThan;

import com.example.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;

/**
 * Tum API testlerinin ortak ayarlari:
 *  - requestSpec : base URI, JSON content-type/accept, istek loglama
 *  - responseSpec: her cevapta gecerli olan "x sure altinda cevap" kontrolu
 */
public abstract class BaseApiTest {

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification responseSpec;

    @BeforeAll
    static void initSpecifications() {
        // Turkce sistem dilinde HTTPBuilder 404/4xx hatalarini .then() oncesi firlatmasin diye:
        Locale.setDefault(Locale.ENGLISH);
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.BASE_URI)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.METHOD)
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectResponseTime(lessThan(ApiConfig.MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .build();
    }
}
