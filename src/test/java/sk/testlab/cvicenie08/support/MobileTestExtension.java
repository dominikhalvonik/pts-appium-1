package sk.testlab.cvicenie08.support;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import sk.testlab.cvicenie08.pages.CatalogPage;
import sk.testlab.cvicenie08.pages.LoginPage;

/** Jedna relácia pre jeden test. Diagnostika sa zachytí pred odhlásením a quit(). */
public final class MobileTestExtension implements BeforeEachCallback, AfterEachCallback, TestExecutionExceptionHandler {
    private TestConfig config;
    private AndroidDriver driver;
    private CatalogPage catalog;
    private RunArtifacts artifacts;
    private boolean failed;

    @Override public void beforeEach(ExtensionContext context) throws Exception {
        failed = false;
        catalog = null;
        config = null;
        artifacts = new RunArtifacts(context.getRequiredTestClass().getSimpleName() + "." + context.getRequiredTestMethod().getName());
        try {
            config = TestConfig.load();
            artifacts.configure(config);
            System.out.println("[KROK] Kontrola APK a Appium /status");
            EnvironmentChecks.verify(config);
            System.out.println("[KROK] Nová Android relácia na " + config.deviceUdid() + "; reset lokálnych dát TestLab Shop");
            driver = AndroidDriverFactory.create(config);
            System.out.println("[KROK] Nastavenie a overenie PHP backendu zo zariadenia");
            catalog = new CatalogPage(driver, config.timeout()).openSettings()
                .configureBackend(config.appBaseUrl().toString());
        } catch (Exception | AssertionError ex) {
            failed = true;
            artifacts.captureFailure(driver, ex);
            throw ex;
        }
    }

    @Override public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        failed = true;
        artifacts.captureFailure(driver, throwable);
        throw throwable;
    }

    @Override public void afterEach(ExtensionContext context) throws Exception {
        Exception cleanupFailure = null;
        if (driver != null) {
            if (!failed) artifacts.captureSuccess(driver);
            try {
                System.out.println("[KROK] Odhlásenie aktuálneho účtu cez aplikáciu");
                LoginPage.open(driver, config.timeout()).logoutIfSignedIn();
            } catch (Exception | AssertionError ex) {
                cleanupFailure = new IllegalStateException("Nepodarilo sa potvrdiť odhlásenie. Token môže zostať platný do expirácie.", ex);
                artifacts.cleanupWarning(ex);
                if (!failed) artifacts.captureFailure(driver, ex);
            } finally {
                try { driver.quit(); }
                catch (RuntimeException ex) {
                    artifacts.cleanupWarning(ex);
                    if (cleanupFailure == null) cleanupFailure = ex;
                    else cleanupFailure.addSuppressed(ex);
                } finally { driver = null; }
            }
        }
        if (artifacts != null) artifacts.finish(failed ? "failed" : cleanupFailure == null ? "passed" : "cleanup-failed");
        // Pri už existujúcom zlyhaní zachováme jeho príčinu; cleanup je v samostatnom súbore.
        if (!failed && cleanupFailure != null) throw cleanupFailure;
    }

    public TestConfig config() { return config; }
    public CatalogPage catalog() { return catalog; }
}
