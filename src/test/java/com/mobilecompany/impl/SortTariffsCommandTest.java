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
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SortTariffsCommandTest {
    @Mock
    private TariffRepository mockTariffRepository;

    @InjectMocks
    private SortTariffsCommand command;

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
    void testExecuteSortsByPriceCorrectly() {
        Tariff t1 = new BaseTariff("T1", "Cheap", 100.0, 0, 0, 0, false, false);
        Tariff t2 = new BaseTariff("T2", "Medium", 250.0, 0, 0, 0, false, false);

        when(mockTariffRepository.findAll()).thenReturn(List.of(t2, t1));

        command.execute(new String[]{});

        String output = outContent.toString();
        int indexCheap = output.indexOf("1. Cheap");
        int indexMedium = output.indexOf("2. Medium");

        assertTrue(indexCheap < indexMedium, "Cheap має бути перед Medium");
    }
}