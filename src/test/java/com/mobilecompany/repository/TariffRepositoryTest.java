package com.mobilecompany.repository;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Tariff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TariffRepositoryTest {

    private TariffRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TariffRepository();
        Tariff testTariff = new BaseTariff("T1", "Базовий", 150.0, 500, 100, 5.0, true, false);
        repository.save(testTariff);
    }

    @Test
    void testSaveAndFindById() {
        Tariff found = repository.findById("T1");
        assertNotNull(found);
    }

    @Test
    void testFindByIdNotFound() {
        assertNull(repository.findById("T99"));
    }

    @Test
    void testFindAll() {
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDeleteExistingTariff() {
        assertTrue(repository.delete("T1"));
        assertNull(repository.findById("T1"));
    }

    @Test
    void testDeleteNonExistingTariff() {
        assertFalse(repository.delete("T99"));
    }

    @Test
    void testExistsAndCount() {
        assertTrue(repository.exists("T1"));
        assertFalse(repository.exists("T99"));
        assertEquals(1, repository.count());
    }
}