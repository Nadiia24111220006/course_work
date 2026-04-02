package com.mobilecompany.impl;

import com.mobilecompany.model.Client;
import com.mobilecompany.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Scanner;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoveClientCommandTest {
    @Mock private ClientRepository mockClientRepository;

    @Test
    void testExecuteRemoveSuccess() {
        Client c1 = new Client("Client To Delete", "123", "test@test.com", null);
        when(mockClientRepository.findAll()).thenReturn(List.of(c1));
        when(mockClientRepository.delete(c1.getId())).thenReturn(true);

        String inputData = "1\n"; // Вибираємо першого клієнта зі списку
        RemoveClientCommand command = new RemoveClientCommand(mockClientRepository, new Scanner(new ByteArrayInputStream(inputData.getBytes())));

        command.execute(new String[]{});

        verify(mockClientRepository, times(1)).delete(c1.getId());
    }
}