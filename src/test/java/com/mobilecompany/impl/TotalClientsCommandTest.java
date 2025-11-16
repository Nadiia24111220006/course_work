package com.mobilecompany.impl;

import com.mobilecompany.model.Client;
import com.mobilecompany.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TotalClientsCommandTest {
    @Mock private ClientRepository mockClientRepository;

    @Test
    void testExecuteShowsCorrectTotal() {
        TotalClientsCommand command = new TotalClientsCommand(mockClientRepository);

        when(mockClientRepository.findAll()).thenReturn(
                List.of(
                        new Client("C1", "1", "a", null),
                        new Client("C2", "2", "b", null),
                        new Client("C3", "3", "c", null)
                )
        );

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        command.execute(new String[]{});

        System.setOut(System.out);

        String output = outContent.toString();
        assertTrue(output.contains("Загальна кількість клієнтів: 3"));
    }
}