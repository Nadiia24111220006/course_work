package com.mobilecompany.impl;

import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddTariffCommandTest {

    @Mock private TariffRepository mockTariffRepository;
    private AddTariffCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteAddBaseTariffSuccess() {
        // Базовий: Назва\nЦіна\nХвилини\nSMS\nІнтернет\nТип(1)\nРоумінг(ні)\nСоцмережі(так)\n
        String inputData = "Економний\n100.0\n300\n50\n2.5\n1\nні\nтак\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, times(1)).save(any(Tariff.class));
    }

    @Test
    void testExecuteAddPremiumTariffSuccess() {
        // Преміум: Назва\nЦіна\nХвилини\nSMS\nІнтернет\nТип(2)\nМіжнародні(так)\nРозваги(ні)\n
        String inputData = "Преміум Пак\n450.0\n1500\n50\n30\n2\nтак\nні\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, times(1)).save(any(Tariff.class));
    }

    @Test
    void testExecuteAddBusinessTariffSuccess() {
        // Бізнес: Назва\nЦіна\nХвилини\nSMS\nІнтернет\nТип(3)\nКорп.(ні)\nКонф.(так)\n
        String inputData = "Корпорат\n500.0\n2000\n500\n50.0\n3\nні\nтак\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, times(1)).save(any(Tariff.class));
    }

    @Test
    void testExecuteAddTariff_InvalidTypeHandling() {
        // Невірний тип (4)
        String inputData = "BadTariff\n100.0\n10\n10\n1.0\n4\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, never()).save(any(Tariff.class));
    }

    @Test
    void testExecuteAddTariff_InvalidPriceFormat() {
        // Неправильний числовий формат для ціни
        String inputData = "Преміум\nabc\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new AddTariffCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});

        verify(mockTariffRepository, never()).save(any(Tariff.class));
    }
}