package sk.testlab.cvicenie08;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import sk.testlab.cvicenie08.pages.CatalogPage;
import sk.testlab.cvicenie08.pages.LoginPage;
import sk.testlab.cvicenie08.support.MobileTestExtension;
import sk.testlab.cvicenie08.support.TestConfig;
import static org.junit.jupiter.api.Assertions.*;

/** Spusti zelenou šípkou ako JUnit test alebo cez mvnw.cmd test. */
@Tag("mobile")
@DisplayName("Cvičenie 08 – prihlásenie a cena produktu v natívnej Android aplikácii")
public class MobileLoginCatalogTest {
    @RegisterExtension final MobileTestExtension mobile = new MobileTestExtension();

    @Test
    @DisplayName("Prihlásený používateľ vidí správny produkt a jeho cenu")
    void loginAndVerifyProductPrice() {
        TestConfig config = mobile.config();

        System.out.println("[KROK] Prihlásenie cez natívne formulárové polia");
        LoginPage login = mobile.catalog().openAccount();
        assertFalse(login.isSignedIn(), "Test musí začínať bez lokálneho prihlásenia.");
        CatalogPage catalog = login.login(config.email(), config.password());

        System.out.println("[KROK] Overenie identity na obrazovke Účet");
        LoginPage account = catalog.openAccount();
        assertTrue(account.isSignedIn(), "Po prihlásení má byť zobrazený panel účtu.");
        assertEquals(config.email(), account.accountEmail(), "Aplikácia musí zobraziť prihlásený účet.");
        assertFalse(account.accountWorkspace().isBlank(), "Účet musí mať pracovný priestor.");

        System.out.println("[KROK] Vyhľadanie produktu " + config.productSku());
        catalog = account.openCatalog().search(config.productSku());
        assertTrue(catalog.productCardContainsText(config.productSku(), config.productName()),
            "Karta zvoleného SKU musí obsahovať očakávaný názov produktu.");

        // Očakávanie pochádza zo zadania/fixture, nie zo znovu prečítanej hodnoty UI.
        int displayedPriceCents = catalog.productPriceCents(config.productSku());
        assertEquals(config.productPriceCents(), displayedPriceCents,
            "Cena zobrazená v mobile musí zodpovedať známemu očakávaniu v centoch.");
        System.out.println("[OK] " + config.productSku() + ": " + displayedPriceCents + " centov");
    }
}
