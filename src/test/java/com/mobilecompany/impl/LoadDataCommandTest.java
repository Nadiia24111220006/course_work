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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoadDataCommandTest {
    @Mock private FileManager mockFileManager;
    @Mock private TariffRepository mockTariffRepository;
    @Mock private ClientRepository mockClientRepository;
    private LoadDataCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteLoadsWithScannerInput() {
        String inputData = "manual_load.dat\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new LoadDataCommand(mockFileManager, mockTariffRepository, mockClientRepository, realScanner);

        String[] args = {};

        command.execute(args);

        verify(mockFileManager, times(1)).loadData(mockTariffRepository, mockClientRepository, "manual_load.dat");
    }

    @Test
    void testExecuteLoadsWithArg() {
        // Тест, де ім'я файлу передається в аргументі (Scanner не використовується)
        command = new LoadDataCommand(mockFileManager, mockTariffRepository, mockClientRepository, null);
        String[] args = {"arg_load.dat"};

        command.execute(args);

        verify(mockFileManager, times(1)).loadData(mockTariffRepository, mockClientRepository, "arg_load.dat");
    }
}