package com.mobilecompany.impl;

import com.mobilecompany.Command;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.repository.TariffRepository;
import java.util.List;
import java.util.Scanner;

public class EditTariffCommand implements Command {
    private final TariffRepository tariffRepository;
    private final Scanner scanner;

    public EditTariffCommand(TariffRepository tariffRepository, Scanner scanner) {
        this.tariffRepository = tariffRepository;
        this.scanner = scanner;
    }

    @Override
    public void execute(String[] args) {
        System.out.println("\n=== РЕДАГУВАННЯ ТАРИФУ ===");

        try {
            List<Tariff> tariffs = tariffRepository.findAll();
            if (tariffs.isEmpty()) {
                System.out.println("Тарифи відсутні для редагування.");
                return;
            }

            // Показуємо список для вибору
            for (int i = 0; i < tariffs.size(); i++) {
                System.out.printf("%d. %s (Зараз: %.2f грн/міс)\n",
                        i + 1, tariffs.get(i).getName(), tariffs.get(i).getMonthlyPrice());
            }

            System.out.print("Оберіть номер тарифу для редагування: ");
            int choice = Integer.parseInt(scanner.nextLine());

            if (choice > 0 && choice <= tariffs.size()) {
                Tariff selected = tariffs.get(choice - 1);

                System.out.print("Введіть нову назву (або залиште порожнім, щоб не змінювати): ");
                String nameInput = scanner.nextLine();
                String finalName = nameInput.isEmpty() ? selected.getName() : nameInput;

                System.out.print("Введіть нову ціну (або залиште порожнім, щоб не змінювати): ");
                String priceInput = scanner.nextLine();
                double finalPrice = priceInput.isEmpty() ? selected.getMonthlyPrice() : Double.parseDouble(priceInput);

                boolean success = tariffRepository.update(selected.getId(), finalName, finalPrice);

                if (success) {
                    System.out.println("Тариф успішно оновлено!");
                } else {
                    System.out.println("Не вдалося оновити тариф у базі даних.");
                }
            } else {
                System.out.println("Невірний номер вибору.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Помилка: Введіть коректне число.");
        } catch (Exception e) {
            System.out.println("Помилка при редагуванні: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "Редагувати існуючий тариф";
    }
}