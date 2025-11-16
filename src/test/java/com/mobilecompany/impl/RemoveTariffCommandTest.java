package com.mobilecompany.impl;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoveTariffCommandTest {
    @Mock private TariffRepository mockTariffRepository;
    private RemoveTariffCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteRemoveSuccess() {
        Tariff t1 = new BaseTariff("T1", "ToRemove", 1.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(t1));
        when(mockTariffRepository.delete("T1")).thenReturn(true);

        String inputData = "1\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new RemoveTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, times(1)).delete("T1");
    }

    @Test
    void testExecuteRemoveInvalidChoice() {
        Tariff t1 = new BaseTariff("T1", "ToRemove", 1.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(t1));

        String inputData = "2\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new RemoveTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, never()).delete(anyString());
    }
}