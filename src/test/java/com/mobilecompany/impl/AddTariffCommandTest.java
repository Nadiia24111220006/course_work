package com.mobilecompany.impl;

import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddTariffCommandTest {

    @Mock private TariffRepository mockTariffRepository;

    private Scanner createScanner(String input) {
        return new Scanner(new ByteArrayInputStream(input.getBytes()));
    }

    @Test
    void testExecuteAddBaseTariffSuccess() {
        // Ввід: Назва, Ціна, Хв, SMS, ГБ, Тип(1-Базовий), Роумінг(ні), Соцмережі(так)
        String inputData = "Smart\n150.0\n500\n100\n10.0\n1\nні\nтак\n";
        AddTariffCommand command = new AddTariffCommand(mockTariffRepository, createScanner(inputData));

        command.execute(new String[]{});

        verify(mockTariffRepository, times(1)).save(any(Tariff.class));
    }

    @Test
    void testExecuteInvalidTypeHandling() {
        // Ввід з неправильним типом (наприклад, 5)
        String inputData = "BadType\n100.0\n10\n10\n1.0\n5\n";
        AddTariffCommand command = new AddTariffCommand(mockTariffRepository, createScanner(inputData));

        command.execute(new String[]{});

        verify(mockTariffRepository, never()).save(any(Tariff.class));
    }
}