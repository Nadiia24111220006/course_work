package com.mobilecompany.util;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.ClientRepository;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FileManagerTest {

    private FileManager fileManager;
    private TariffRepository tariffRepository;
    private ClientRepository clientRepository;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileManager = new FileManager();
        tariffRepository = new TariffRepository();
        clientRepository = new ClientRepository();
    }

    @Test
    void testSaveAndLoadData() {
        Tariff tariff = new BaseTariff("T1", "Test Tariff", 100.0, 10, 10, 1.0, false, false);
        Client client = new Client("Test Client", "123", "a@b.com", tariff);
        tariffRepository.save(tariff);
        clientRepository.save(client);

        String filename = tempDir.resolve("data.ser").toString();

        fileManager.saveData(tariffRepository, clientRepository, filename);

        TariffRepository loadedTariffRepo = new TariffRepository();
        ClientRepository loadedClientRepo = new ClientRepository();

        fileManager.loadData(loadedTariffRepo, loadedClientRepo, filename);

        assertEquals(1, loadedTariffRepo.count());
        assertEquals(1, loadedClientRepo.count());
        assertEquals(1, loadedTariffRepo.findById("T1").getClientCount());
    }

    @Test
    void testExportToCsv_FileCreationAndContent() throws IOException {
        Tariff tariff1 = new BaseTariff("T1", "Tariff One", 100.5, 10, 10, 1.5, false, false);
        tariffRepository.save(tariff1);

        String filename = tempDir.resolve("export.csv").toString();

        fileManager.exportToCsv(tariffRepository, filename);

        File exportedFile = new File(filename);
        assertTrue(exportedFile.exists(), "CSV файл повинен існувати.");

        Files.readString(exportedFile.toPath());


    }
}