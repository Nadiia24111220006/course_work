package com.mobilecompany.impl;

import com.mobilecompany.model.Client;
import com.mobilecompany.repository.ClientRepository;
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
class RemoveClientCommandTest {
    @Mock private ClientRepository mockClientRepository;
    private RemoveClientCommand command;

    private Scanner createScannerWithInput(String input) {
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        return new Scanner(inputStream);
    }

    @Test
    void testExecuteRemoveSuccess() {
        Client c1 = new Client("Client X", "123", "x@x.com", null);
        when(mockClientRepository.findAll()).thenReturn(List.of(c1));
        when(mockClientRepository.delete(c1.getId())).thenReturn(true);

        String inputData = "1\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new RemoveClientCommand(mockClientRepository, realScanner);

        command.execute(new String[]{});

        verify(mockClientRepository, times(1)).delete(c1.getId());
    }

    @Test
    void testExecuteRemoveInvalidInput() {
        Client c1 = new Client("Client X", "123", "x@x.com", null);
        when(mockClientRepository.findAll()).thenReturn(List.of(c1));

        String inputData = "99\n";
        Scanner realScanner = createScannerWithInput(inputData);
        command = new RemoveClientCommand(mockClientRepository, realScanner);

        command.execute(new String[]{});

        verify(mockClientRepository, never()).delete(anyString());
    }
}