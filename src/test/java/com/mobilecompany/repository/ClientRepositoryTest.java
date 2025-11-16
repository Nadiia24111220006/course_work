package com.mobilecompany.repository;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ClientRepositoryTest {

    private ClientRepository repository;
    private Tariff tariffA;
    private Client client1;

    @BeforeEach
    void setUp() {
        repository = new ClientRepository();
        tariffA = new BaseTariff("TA", "Тариф A", 100.0, 0, 0, 0, false, false);

        client1 = new Client("Іван", "0501112233", "ivan@example.com", tariffA);
        Client client2 = new Client("Петро", "0504445566", "petro@example.com", null);

        repository.save(client1);
        repository.save(client2);
    }

    @Test
    void testSaveAndFindById() {
        Client found = repository.findById(client1.getId());
        assertNotNull(found);
    }

    @Test
    void testFindAll() {
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void testFindByTariff() {
        List<Client> clientsWithTariffA = repository.findByTariff("TA");
        assertEquals(1, clientsWithTariffA.size());

        List<Client> clientsWithTariffB = repository.findByTariff("TB");
        assertTrue(clientsWithTariffB.isEmpty());
    }

    @Test
    void testDelete() {

        assertTrue(repository.delete(client1.getId()));
        assertNull(repository.findById(client1.getId()));
        assertEquals(0, tariffA.getClientCount());
    }

    @Test
    void testExistsAndCount() {
        assertTrue(repository.exists(client1.getId()));
        assertEquals(2, repository.count());
    }
}