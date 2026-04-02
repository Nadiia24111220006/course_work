package com.mobilecompany;

import com.mobilecompany.repository.TariffRepository;
import com.mobilecompany.repository.ClientRepository;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Створюємо репозиторії
        TariffRepository tariffRepository = new TariffRepository();
        ClientRepository clientRepository = new ClientRepository(tariffRepository);

        Menu menu = new Menu(tariffRepository, clientRepository, scanner);
        menu.run();

        scanner.close();
    }
}






