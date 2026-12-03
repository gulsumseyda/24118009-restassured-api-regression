# Rest Assured ile Otomatik API Regresyon Testi

**Ders:** Sektörde Yazılım Test Mühendisliği— Proje Ödevi
**Hazırlayan:** Gülsüm Şeyda ÜNLÜ / 24118009
**Teknolojiler:** Java 17 · Maven · JUnit 5 · Rest Assured 5 · Hamcrest · Jackson
**Test edilen servis:** [JSONPlaceholder](https://jsonplaceholder.typicode.com) (ücretsiz, herkese açık örnek REST servisi)

## Ödev gereksinimleri ve karşılıkları

| Gereksinim | Nerede karşılandı |
|---|---|
| Rest Assured + Java/Maven/JUnit | `pom.xml`, `src/test/java/...` |
| Status code kontrolü | Tüm testlerde `.statusCode(...)` |
| Response body beklenen değer kontrolü | `.body("id", equalTo(1))`, `everyItem`, JSON Schema, POJO'ya çevirme |
| X süre altında cevap kontrolü | `BaseApiTest.responseSpec` → `expectResponseTime(lessThan(...))` (varsayılan 3000 ms) |
| GET örneği | `PostsGetTest` |
| POST örneği (request body ile) | `PostsCreateTest` (POJO, Map ve ham JSON gövde) |
| Sunum | `docs/Yazilim_Test_Muhendisligi_Sunum.pptx` |

## Proje yapısı

```
src/test/java/com/example/api
├── base/BaseApiTest.java        # Ortak request/response specification
├── config/ApiConfig.java        # base URI, süre eşiği (komut satırından ezilebilir)
├── model/Post.java              # İstek/cevap POJO'su
└── tests/
    ├── PostsGetTest.java        # 8 test (parametrik dahil 11 çalıştırma)
    └── PostsCreateTest.java     # 4 test
src/test/resources/schemas/post-schema.json   # JSON Schema doğrulaması
.github/workflows/regression.yml              # CI: her push'ta ve günlük çalışır
```

## Çalıştırma

Gereksinimler: JDK 17+ ve Maven 3.9+ (internet erişimi gerekir; servis internetten çağrılır).

```bash
# Tüm testler
mvn test

# Sadece smoke testleri
mvn test -Dgroups=smoke

# Farklı süre eşiği veya farklı ortam
mvn test -Dmax.response.time.ms=1500
mvn test -Dbase.uri=https://staging.example.com
```

Raporlar: `target/surefire-reports/`

## Tasarım kararları (iyi pratikler)

- **Specification yeniden kullanımı:** Base URI, header'lar ve süre kontrolü tek yerde (`BaseApiTest`); testlerde tekrar yok.
- **Konfigürasyon koddan ayrı:** Ortam ve süre eşiği `-D` parametresiyle değiştirilebilir.
- **Okunabilir test adları:** `@DisplayName` ve `metot_beklenenDavranis` isimlendirmesi.
- **Katmanlı doğrulama:** status → header → body değerleri → JSON Schema → POJO.
- **Pozitif ve negatif senaryo:** 200/201 yanında olmayan kayıt için 404 testi.
- **Parametrik test:** `@ParameterizedTest` ile farklı id'ler tek metotla test edilir.
- **Etiketleme:** `@Tag("smoke")` ile hızlı alt küme.
- **CI:** GitHub Actions ile otomatik regresyon.

## Notlar

- JSONPlaceholder bir *fake* API'dir: POST ile gönderilen veri kalıcı olmaz, yeni kayıt için her zaman `id=101` döner. Testler bu davranışı bilerek yazılmıştır.
- Süre eşiği (3000 ms) herkese açık bir servise ve ağ gecikmesine göre seçilmiştir; kendi servisinizde daha sıkı bir değer kullanın.
- Proje ve sunum hazırlanırken yapay zeka asistanından (Claude) yardım alınmış; kod gözden geçirilip çalıştırılarak doğrulanmalıdır.
