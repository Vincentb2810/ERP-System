package com.nebenprojekt.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testet Login, Rollenrechte und die wichtigsten Endpoints gegen eine echte
 * PostgreSQL mit den Demo-Daten (Profil "demo").
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    static final String PASSWORD = "Test1234!";
    static final String ADMIN = "lena.hoffmann@erp.local";
    static final String SALES = "mara.schulz@erp.local";
    static final String WAREHOUSE = "felix.braun@erp.local";

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        EmbeddedPostgres.register(registry);
    }

    /** Fester Stichtag, damit überfällige Rechnungen reproduzierbar sind. */
    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-10-25T10:00:00Z"), ZoneId.of("Europe/Berlin"));
        }
    }

    @Autowired
    MockMvc mvc;

    MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login")
                        .param("email", email).param("password", PASSWORD).with(csrf()))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void loginLiefertBenutzerMitRolleUndRechten() throws Exception {
        mvc.perform(post("/api/auth/login").param("email", ADMIN).param("password", PASSWORD).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lena Hoffmann"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.permissions", hasItem("USER_MANAGE")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void falschesPasswortWirdAbgelehnt() throws Exception {
        mvc.perform(post("/api/auth/login").param("email", ADMIN).param("password", "falsch").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginOhneCsrfTokenWirdAbgelehnt() throws Exception {
        mvc.perform(post("/api/auth/login").param("email", ADMIN).param("password", PASSWORD))
                .andExpect(status().isForbidden());
    }

    @Test
    void apiOhneAnmeldungLiefert401() throws Exception {
        mvc.perform(get("/api/customers")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void logoutBeendetDieSession() throws Exception {
        MockHttpSession session = login(ADMIN);
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void lagerDarfProdukteAberKeineKundenSehen() throws Exception {
        MockHttpSession session = login(WAREHOUSE);
        mvc.perform(get("/api/products").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));
        mvc.perform(get("/api/customers").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/invoices").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void nurAdminsSehenBenutzer() throws Exception {
        mvc.perform(get("/api/users").session(login(SALES))).andExpect(status().isForbidden());
        mvc.perform(get("/api/users").session(login(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void kundenumsatzOhneStornierteAuftraege() throws Exception {
        // Meyer Logistik: Auftrag 4 (5028,00) und stornierter Auftrag 12 (419,00)
        mvc.perform(get("/api/customers/5").session(login(SALES)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").value(5028.00))
                .andExpect(jsonPath("$.orderCount").value(2))
                .andExpect(jsonPath("$.invoiceCount").value(1));
        mvc.perform(get("/api/customers/999").session(login(SALES))).andExpect(status().isNotFound());
    }

    @Test
    void rechnungsstatusWirdBerechnet() throws Exception {
        mvc.perform(get("/api/invoices").session(login(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[?(@.invoiceNumber == 'RE-2026-0001')].status").value(contains("PAID")))
                .andExpect(jsonPath("$[?(@.invoiceNumber == 'RE-2026-0004')].status").value(contains("OVERDUE")))
                .andExpect(jsonPath("$[?(@.invoiceNumber == 'RE-2026-0005')].status").value(contains("PARTIALLY_PAID")))
                .andExpect(jsonPath("$[?(@.invoiceNumber == 'RE-2026-0005')].openAmount").value(contains(3028.00)))
                .andExpect(jsonPath("$[?(@.invoiceNumber == 'RE-2026-0006')].status").value(contains("OPEN")));
    }

    @Test
    void auftragMitPositionen() throws Exception {
        mvc.perform(get("/api/orders/1").session(login(SALES)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value("AU-0001"))
                .andExpect(jsonPath("$.customerName").value("Müller Bürobedarf GmbH"))
                .andExpect(jsonPath("$.positions", hasSize(3)))
                .andExpect(jsonPath("$.positions[0].lineTotal").value(4495.00));
    }

    @Test
    void dashboardZeigtNurErlaubteBereiche() throws Exception {
        mvc.perform(get("/api/dashboard").session(login(WAREHOUSE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders.openCount").value(5))
                .andExpect(jsonPath("$.orders.revenueByMonth", hasSize(6)))
                .andExpect(jsonPath("$.stock.lowStockCount").value(1))
                .andExpect(jsonPath("$.stock.outOfStockCount").value(1))
                .andExpect(jsonPath("$.invoices").doesNotExist())
                .andExpect(jsonPath("$.recentOrders").doesNotExist());

        mvc.perform(get("/api/dashboard").session(login(ADMIN)))
                .andExpect(jsonPath("$.invoices.overdueCount").value(1))
                .andExpect(jsonPath("$.recentOrders", hasSize(5)));
    }
}
