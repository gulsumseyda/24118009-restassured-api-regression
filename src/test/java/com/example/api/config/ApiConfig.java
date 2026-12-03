package com.example.api.config;

/**
 * Test ortamina ait ayarlar tek yerde tutulur.
 * Degerler komut satirindan ezilebilir:
 * mvn test -Dbase.uri=https://staging.example.com -Dmax.response.time.ms=1500
 */
public final class ApiConfig {

    private static final String DEFAULT_BASE_URI = "https://jsonplaceholder.typicode.com";
    private static final long DEFAULT_MAX_RESPONSE_TIME_MS = 3000L;

    public static final String BASE_URI = readString("base.uri", DEFAULT_BASE_URI);
    public static final long MAX_RESPONSE_TIME_MS = readLong("max.response.time.ms", DEFAULT_MAX_RESPONSE_TIME_MS);

    public static final String POSTS_PATH = "/posts";

    private ApiConfig() {
    }

    private static String readString(String key, String fallback) {
        String value = System.getProperty(key);
        // Maven tanimsiz property'yi "${...}" olarak aktarabilir veya bos birakabilir; bunlari yok sayiyoruz.
        return (value == null || value.isBlank() || value.startsWith("${")) ? fallback : value;
    }

    private static long readLong(String key, long fallback) {
        try {
            return Long.parseLong(readString(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
