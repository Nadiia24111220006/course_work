package com.mobilecompany.repository;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.util.DatabaseHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class TariffRepositoryTest {

    private TariffRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new TariffRepository();
        // Очищаємо таблиці перед кожним тестом, щоб вони не заважали один одному
        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM clients"); // Клієнти перші через Foreign Key
            stmt.execute("DELETE FROM tariffs");
        }

        Tariff testTariff = new BaseTariff("T1", "Базовий", 150.0, 500, 100, 5.0, true, false);
        repository.save(testTariff);
    }

    @Test
    void testSaveAndFindById() {
        Tariff found = repository.findById("T1");
        assertNotNull(found);
        assertEquals("Базовий", found.getName());
    }

    @Test
    void testFindAll() {
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDelete() {
        assertTrue(repository.delete("T1"));
        assertNull(repository.findById("T1"));
    }
    @Test
    void testUpdateTariff() {
        // Зберігаємо початковий
        Tariff t = new BaseTariff("UPDATE-ID", "Old Name", 100.0, 0, 0, 0, false, false);
        repository.save(t);

        // Оновлюємо
        boolean result = repository.update("UPDATE-ID", "New Super Name", 199.99);

        // Перевіряємо
        assertTrue(result);
        Tariff updated = repository.findById("UPDATE-ID");
        assertEquals("New Super Name", updated.getName());
        assertEquals(199.99, updated.getMonthlyPrice());

        repository.delete("UPDATE-ID"); // Чистимо за собою
    }
}