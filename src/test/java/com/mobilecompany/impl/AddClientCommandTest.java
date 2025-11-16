package com.mobilecompany.impl;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.ClientRepository;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddClientCommandTest {
    @Mock private ClientRepository mockClientRepository;
    @Mock private TariffRepository mockTariffRepository;
    private AddClientCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteAddClientWithTariff() {
        Tariff t1 = new BaseTariff("T1", "T-Mobile", 10.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(t1));

        // Ім'я\nТелефон\nEmail\nВибір тарифу (1)\n
        String inputData = "New Client\n0990001122\nc@c.com\n1\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddClientCommand(mockClientRepository, mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockClientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void testExecuteAddClientNoTariffsAvailable() {
        when(mockTariffRepository.findAll()).thenReturn(Collections.emptyList());

        // Для безпеки передаємо щось
        String inputData = "Test\n1\na@a.com\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddClientCommand(mockClientRepository, mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockClientRepository, never()).save(any(Client.class));
    }

    @Test
    void testExecuteAddClientInvalidTariffChoiceFormat() {
        Tariff t1 = new BaseTariff("T1", "T-Mobile", 10.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(t1));

        // Нечисловий ввід для вибору тарифу
        String inputData = "Invalid Choice\n099\ni@i.com\nabc\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddClientCommand(mockClientRepository, mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockClientRepository, never()).save(any(Client.class));
    }
}