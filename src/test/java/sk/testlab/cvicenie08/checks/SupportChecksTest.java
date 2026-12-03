package sk.testlab.cvicenie08.checks;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sk.testlab.cvicenie08.pages.CatalogPage;
import sk.testlab.cvicenie08.support.ArtifactRedactor;
import sk.testlab.cvicenie08.support.TestConfig;
import static org.junit.jupiter.api.Assertions.*;

/** Pomocné kontroly bez Appium a APK. Ich úspech nedokazuje funkčnosť mobilného GUI. */
@Tag("offline")
class SupportChecksTest {
    @Test void slovenskáCenaSaPrevedieNaPresnéCenty() {
        assertAll(
            () -> assertEquals(3490, CatalogPage.parseEuroCents("34,90 €")),
            () -> assertEquals(995, CatalogPage.parseEuroCents("9,95\u00a0€")),
            () -> assertEquals(123456, CatalogPage.parseEuroCents("1\u202f234,56\u00a0€")),
            () -> assertEquals(0, CatalogPage.parseEuroCents("0,00 €")),
            () -> assertEquals(Integer.MAX_VALUE, CatalogPage.parseEuroCents("21 474 836,47 €"))
        );
    }

    @Test void neplatnáCenaSaNeopravujeOdhadom() {
        for (String price : new String[]{"34.90 €", "34,900 €", "Cena 34,90 €", "34,9 €", "-1,00 €", "34,90 USD"}) {
            assertThrows(IllegalArgumentException.class, () -> CatalogPage.parseEuroCents(price), price);
        }
        assertThrows(ArithmeticException.class, () -> CatalogPage.parseEuroCents("21 474 836,48 €"));
    }

    @Test void konfiguráciaMáJasnúPriorituAZachováHeslo() throws Exception {
        Properties files = defaults();
        files.setProperty("device.udid", "file-device");
        Properties system = new Properties();
        system.setProperty("device.udid", "system-device");
        TestConfig config = TestConfig.from(files,
            Map.of("DEVICE_UDID", "environment-device", "TEST_PASSWORD", "  heslo-s-medzerami  "),
            system, Path.of("."));
        assertEquals("system-device", config.deviceUdid());
        assertEquals("  heslo-s-medzerami  ", config.password());
        assertFalse(config.toString().contains("heslo-s-medzerami"));
        system.clear();
        assertEquals("environment-device", TestConfig.from(files,
            Map.of("DEVICE_UDID", "environment-device"), system, Path.of(".")).deviceUdid());
    }

    @Test void adresySaNormalizujúBezZámenyZariadeniaAServera() throws Exception {
        Properties files = defaults();
        files.setProperty("appium.url", "http://127.0.0.1:4723");
        files.setProperty("app.base.url", "https://example.test/shop");
        Path root = Path.of(".").toAbsolutePath().normalize();
        TestConfig config = TestConfig.from(files, Map.of(), new Properties(), root);
        assertEquals("http://127.0.0.1:4723/", config.appiumUrl().toString());
        assertEquals("https://example.test/shop/", config.appBaseUrl().toString());
        assertEquals(root.resolve("apps/testlab-shop-debug.apk"), config.appPath());
        assertEquals("Mechanická klávesnica", config.productName());
    }

    @Test void neplatnáKonfiguráciaZlyháPredOtvorenímSession() throws Exception {
        for (String url : new String[]{"ftp://example.test/", "http://user:secret@example.test/", "http://example.test/?route=/health", "http://example.test/api/index.php", "http://example.test:0/"}) {
            Properties files = defaults();
            files.setProperty("app.base.url", url);
            assertThrows(IllegalArgumentException.class, () -> TestConfig.from(files, Map.of(), new Properties(), Path.of(".")));
        }
        Properties files = defaults();
        files.setProperty("device.udid", " ");
        assertThrows(IllegalArgumentException.class, () -> TestConfig.from(files, Map.of(), new Properties(), Path.of(".")));
    }

    @Test void diagnostikaOdstrániHesloATokenAjZXml() {
        String password = "pass<&\"word";
        String token = "a".repeat(64);
        ArtifactRedactor redactor = new ArtifactRedactor(password);
        String xml = "<hierarchy><node resource-id=\"sk.testlab.shop:id/login_password\" password=\"true\" text=\"pass&lt;&amp;&quot;word\"/>"
            + "<node text=\"" + token + "\"/></hierarchy>";
        String safe = redactor.xml(xml);
        assertTrue(safe.contains("[redacted-password]"));
        assertTrue(safe.contains("[redacted-token]"));
        assertFalse(safe.contains("pass&lt;"));
        assertFalse(redactor.text("Command password=" + password).contains(password));
    }

    @Test void neočakávanéXmlSExternýmObsahomSaNeuloží() {
        String xml = "<!DOCTYPE node [<!ENTITY ext SYSTEM 'file:///nonexistent-testlab-secret'>]><node>&ext;</node>";
        String safe = new ArtifactRedactor("test-password").xml(xml);
        assertTrue(safe.contains("redaction-failed"));
        assertFalse(safe.contains("DOCTYPE"));
    }

    private static Properties defaults() throws Exception {
        Properties result = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of("config/test.properties"), StandardCharsets.UTF_8)) {
            result.load(reader);
        }
        return result;
    }
}
