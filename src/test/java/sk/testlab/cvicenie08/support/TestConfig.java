package sk.testlab.cvicenie08.support;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/** Konfigurácia je oddelená od scenára. Heslo sa nikdy nevypisuje v toString(). */
public record TestConfig(URI appiumUrl, String deviceUdid, Path appPath, URI appBaseUrl,
                         String email, String password, Duration timeout,
                         String productSku, String productName, int productPriceCents) {
    public static TestConfig load() throws IOException {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path defaults = root.resolve("config/test.properties");
        if (!Files.isRegularFile(defaults)) {
            throw new IllegalArgumentException("Chýba config/test.properties. V IntelliJ nastavte Working directory "
                + "na koreň TestLabShop-Appium-Cvicenie08, kde je pom.xml.");
        }
        Properties values = read(defaults);
        Path local = root.resolve("config/test.local.properties");
        if (Files.isRegularFile(local)) values.putAll(read(local));
        return from(values, System.getenv(), System.getProperties(), root);
    }

    private static Properties read(Path path) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    public static TestConfig from(Properties files, Map<String, String> environment,
                                  Properties system, Path projectRoot) {
        Objects.requireNonNull(files);
        Objects.requireNonNull(environment);
        Objects.requireNonNull(system);
        String appium = value(files, environment, system, "appium.url", "APPIUM_URL");
        String udid = value(files, environment, system, "device.udid", "DEVICE_UDID").trim();
        String apk = value(files, environment, system, "app.path", "APK_PATH").trim();
        String backend = value(files, environment, system, "app.base.url", "APP_BASE_URL");
        String email = value(files, environment, system, "test.email", "TEST_EMAIL").trim();
        String password = value(files, environment, system, "test.password", "TEST_PASSWORD");
        int seconds = positiveInteger(value(files, environment, system, "timeout.seconds", "TIMEOUT_SECONDS"), "timeout.seconds");
        if (seconds > 300) throw new IllegalArgumentException("timeout.seconds môže byť najviac 300.");
        String sku = value(files, environment, system, "product.sku", "PRODUCT_SKU").trim();
        if (!sku.matches("[A-Z][A-Z0-9]{0,11}-[0-9]{3}")) {
            throw new IllegalArgumentException("product.sku musí mať formát napríklad KB-001.");
        }
        String name = value(files, environment, system, "product.name", "PRODUCT_NAME").trim();
        if (name.length() > 250 || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("product.name musí byť krátky neprázdny riadok.");
        }
        int price = nonNegativeInteger(value(files, environment, system, "product.price.cents", "PRODUCT_PRICE_CENTS"), "product.price.cents");
        Path path = Path.of(apk);
        if (!path.isAbsolute()) path = projectRoot.resolve(path);
        return new TestConfig(httpRoot(appium, "appium.url"), udid, path.toAbsolutePath().normalize(),
            httpRoot(backend, "app.base.url"), email, password, Duration.ofSeconds(seconds), sku, name, price);
    }

    private static String value(Properties files, Map<String, String> env, Properties system,
                                String key, String environmentName) {
        String value = system.getProperty(key);
        if (value == null) value = env.get(environmentName);
        if (value == null) value = files.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Chýba nastavenie " + key + ".");
        return value;
    }

    private static int positiveInteger(String value, String key) {
        int parsed = nonNegativeInteger(value, key);
        if (parsed == 0) throw new IllegalArgumentException(key + " musí byť kladné celé číslo.");
        return parsed;
    }

    private static int nonNegativeInteger(String value, String key) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) throw new NumberFormatException();
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(key + " musí byť nezáporné celé číslo v rozsahu int.");
        }
    }

    private static URI httpRoot(String value, String key) {
        URI uri;
        try { uri = URI.create(value.trim()).normalize(); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Neplatná URL v " + key + "."); }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if ((!scheme.equals("http") && !scheme.equals("https")) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null
                || uri.getPort() == 0 || uri.getPort() < -1 || uri.getPort() > 65535) {
            throw new IllegalArgumentException(key + " musí byť HTTP(S) URL bez hesla, query a fragmentu.");
        }
        String path = uri.getRawPath();
        if (path != null && path.endsWith(".php")) {
            throw new IllegalArgumentException(key + " má obsahovať koreň služby, nie api/index.php.");
        }
        return URI.create(uri.toASCIIString() + (uri.toASCIIString().endsWith("/") ? "" : "/"));
    }

    @Override public String toString() {
        return "TestConfig[appiumUrl=" + appiumUrl + ", deviceUdid=" + deviceUdid
            + ", appPath=" + appPath + ", appBaseUrl=" + appBaseUrl + ", email=" + email
            + ", password=[redacted], timeout=" + timeout + ", productSku=" + productSku + "]";
    }
}
