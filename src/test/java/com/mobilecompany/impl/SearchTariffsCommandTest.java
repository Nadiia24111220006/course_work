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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchTariffsCommandTest {

    @Mock private TariffRepository mockTariffRepository;
    private SearchTariffsCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteFindsTariffsInRange() {
        Tariff cheap = new BaseTariff("T1", "Cheap", 100.0, 0, 0, 0, false, false);
        Tariff medium = new BaseTariff("T2", "Medium", 250.0, 0, 0, 0, false, false);
        when(mockTariffRepository.findAll()).thenReturn(List.of(cheap, medium));

        String inputData = "150.0\n350.0\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new SearchTariffsCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});
    }

    @Test
    void testExecuteHandlesInvalidPriceInput() {
        // Імітація введення: 'abc' для minPrice
        String inputData = "abc\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new SearchTariffsCommand(mockTariffRepository, realScanner);

        command.execute(new String[]{});
    }
}