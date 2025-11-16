package com.mobilecompany.impl;

import com.mobilecompany.repository.ClientRepository;
import com.mobilecompany.repository.TariffRepository;
import com.mobilecompany.util.FileManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaveDataCommandTest {
    @Mock private FileManager mockFileManager;
    @Mock private TariffRepository mockTariffRepository;
    @Mock private ClientRepository mockClientRepository;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteSavesWithScannerInput() {
        // Імітуємо введення імені файлу: "manual_save.dat\n"
        String inputData = "manual_save.dat\n";
        Scanner realScanner = createScannerWithInput(inputData);

        SaveDataCommand command = new SaveDataCommand(mockFileManager, mockTariffRepository, mockClientRepository, realScanner);
        String[] args = {};

        command.execute(args);

        verify(mockFileManager, times(1)).saveData(mockTariffRepository, mockClientRepository, "manual_save.dat");
    }
}