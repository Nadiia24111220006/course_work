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
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddClientCommandTest {
    @Mock private ClientRepository mockClientRepository;
    @Mock private TariffRepository mockTariffRepository;

    private Scanner createScanner(String input) {
        return new Scanner(new ByteArrayInputStream(input.getBytes()));
    }

    @Test
    void testExecuteAddClientWithTariff() {
        Tariff t1 = new BaseTariff("T1", "T-Mobile", 10.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(t1));

        // Ввід: Ім'я, Телефон, Email, Вибір тарифу (1)
        String inputData = "Nadiia\n0971234567\nnadiia@lp.edu.ua\n1\n";
        AddClientCommand command = new AddClientCommand(mockClientRepository, mockTariffRepository, createScanner(inputData));

        command.execute(new String[]{});

        verify(mockClientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void testExecuteNoTariffsAvailable() {
        when(mockTariffRepository.findAll()).thenReturn(Collections.emptyList());

        String inputData = "Test\n123\ntest@mail.com\n";
        AddClientCommand command = new AddClientCommand(mockClientRepository, mockTariffRepository, createScanner(inputData));

        command.execute(new String[]{});

        verify(mockClientRepository, never()).save(any(Client.class));
    }
}