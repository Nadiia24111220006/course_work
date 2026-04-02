package com.mobilecompany;

import com.mobilecompany.impl.*;
import com.mobilecompany.repository.TariffRepository;
import com.mobilecompany.repository.ClientRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private final Map<String, Command> commands;
    private final Scanner scanner;
    private final TariffRepository tariffRepository;
    private final ClientRepository clientRepository;
    private boolean isRunning;

    public Menu(TariffRepository tariffRepository, ClientRepository clientRepository, Scanner scanner) {
        this.commands = new HashMap<>();
        this.scanner = scanner;
        this.tariffRepository = tariffRepository;
        this.clientRepository = clientRepository;
        this.isRunning = false;

        initializeCommands();
    }

    private void initializeCommands() {
        // Додавання, видалення, редагування
        commands.put("add-tariff", new AddTariffCommand(tariffRepository, scanner));
        commands.put("remove-tariff", new RemoveTariffCommand(tariffRepository, scanner));
        commands.put("add-client", new AddClientCommand(clientRepository, tariffRepository, scanner));
        commands.put("remove-client", new RemoveClientCommand(clientRepository, scanner));
        commands.put("edit-tariff", new EditTariffCommand(tariffRepository, scanner));

        // Відображення та аналіз
        commands.put("show-tariffs", new ShowTariffsCommand(tariffRepository));
        commands.put("sort-tariffs", new SortTariffsCommand(tariffRepository));
        commands.put("search-tariffs", new SearchTariffsCommand(tariffRepository, scanner));
        commands.put("total-clients", new TotalClientsCommand(clientRepository));

    }

    public void run() {
        isRunning = true;
        System.out.println("=== Система управління мобільною компанією (SQL Edition) ===");

        while (isRunning) {
            System.out.print("\nВведіть команду (help - довідка): ");
            if (!scanner.hasNextLine()) break;

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] parts = input.split("\\s+", 2);
            String commandKey = parts[0].toLowerCase();
            String[] args = parts.length > 1 ? parts[1].split("\\s+") : new String[0];

            if (commandKey.equals("help")) {
                showHelp();
                continue;
            }

            if (commandKey.equals("exit")) {
                exit();
                continue;
            }

            Command command = commands.get(commandKey);
            if (command != null) {
                try {
                    command.execute(args);
                } catch (Exception e) {
                    System.out.println("Сталася помилка під час виконання команди: " + e.getMessage());
                }
            } else {
                System.out.println("Невідома команда: " + commandKey);
            }
        }
    }

    public void registerCommand(String commandKey, Command command) {
        commands.put(commandKey.toLowerCase(), command);
    }

    private void showHelp() {
        System.out.println("\n=== Довідка по командам ===");
        System.out.println("help            - показати довідку");
        System.out.println("exit            - вийти з програми");

        for (Map.Entry<String, Command> entry : commands.entrySet()) {
            System.out.printf("%-15s - %s%n", entry.getKey(), entry.getValue().getDescription());
        }
    }

    private void exit() {
        System.out.println("Завершення роботи та закриття з'єднань...");
        isRunning = false;
    }
}