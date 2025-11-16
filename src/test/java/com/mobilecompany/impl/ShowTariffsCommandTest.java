package com.mobilecompany.impl;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.TariffRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShowTariffsCommandTest {

    @Mock
    private TariffRepository mockTariffRepository;

    @InjectMocks
    private ShowTariffsCommand showTariffsCommand;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
    }

    @org.junit.jupiter.api.AfterEach
    void restoreStreams() {
        System.setOut(System.out);
    }

    @Test
    void testExecuteWhenTariffsExist() {
        // Використовуємо точні дані для перевірки формату printf
        Tariff tariff1 = new BaseTariff("T1", "Базовий", 150.0, 500, 100, 5.0, true, false);
        tariff1.addClient();

        when(mockTariffRepository.findAll()).thenReturn(List.of(tariff1));

        showTariffsCommand.execute(new String[]{});

        String output = outContent.toString();
        assertTrue(output.contains("1. Базовий - 150.00 грн/міс, 1 клієнтів, 500 хв, 100 SMS, 5.0 ГБ"),
                "Помилка форматування виводу тарифу.");
        assertTrue(output.contains("Загальна кількість клієнтів: 1"));
    }

    @Test
    void testExecuteWhenTariffsAreEmpty() {
        when(mockTariffRepository.findAll()).thenReturn(Collections.emptyList());

        showTariffsCommand.execute(new String[]{});

        String output = outContent.toString();
        assertTrue(output.contains("Тарифи відсутні"));
    }
}