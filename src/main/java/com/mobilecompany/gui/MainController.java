package com.mobilecompany.gui;

import com.mobilecompany.service.MobileCompany;
import com.mobilecompany.model.*;
import com.mobilecompany.repository.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.util.UUID;

public class MainController {
    @FXML private TableView<Tariff> tariffTable;
    @FXML private TableColumn<Tariff, String> colName;
    @FXML private TableColumn<Tariff, Double> colPrice;
    @FXML private TableColumn<Tariff, Integer> colMinutes, colSms, colClients;
    @FXML private TableColumn<Tariff, Double> colInternet;

    @FXML private TextField newNameField, newPriceField, newMinField, newGbField, newSmsField;
    @FXML private TextField clientNameField, clientPhoneField;
    @FXML private TextField minPriceField, maxPriceField; // Поля для пошуку
    @FXML private ChoiceBox<String> typeChoiceBox;
    @FXML private Label clientCountLabel;

    @FXML private VBox extraFieldsBox;
    private CheckBox opt1, opt2, opt3;

    private final TariffRepository tariffRepo = new TariffRepository();
    private final ClientRepository clientRepo = new ClientRepository(tariffRepo);
    private ObservableList<Tariff> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("monthlyPrice"));
        colMinutes.setCellValueFactory(new PropertyValueFactory<>("includedMinutes"));
        colInternet.setCellValueFactory(new PropertyValueFactory<>("includedInternetGB"));
        colSms.setCellValueFactory(new PropertyValueFactory<>("includedSms"));
        colClients.setCellValueFactory(new PropertyValueFactory<>("clientCount"));

        typeChoiceBox.setItems(FXCollections.observableArrayList("Base", "Business", "Premium"));
        typeChoiceBox.setValue("Base");

        typeChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateExtraFields(newVal));

        tariffTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                newNameField.setText(newVal.getName());
                newPriceField.setText(String.valueOf(newVal.getMonthlyPrice()));
                newMinField.setText(String.valueOf(newVal.getIncludedMinutes()));
                newGbField.setText(String.valueOf(newVal.getIncludedInternetGB()));
                newSmsField.setText(String.valueOf(newVal.getIncludedSms()));
            }
        });

        updateExtraFields("Base");
        loadData();
    }

    private void updateExtraFields(String type) {
        extraFieldsBox.getChildren().clear();
        opt1 = new CheckBox(); opt2 = new CheckBox(); opt3 = new CheckBox();
        if ("Business".equals(type)) {
            opt1.setText("Корп. сервіси"); opt2.setText("Конференції"); opt3.setText("Менеджер");
            extraFieldsBox.getChildren().addAll(opt1, opt2, opt3);
        } else if ("Premium".equals(type)) {
            opt1.setText("Міжнар. дзвінки"); opt2.setText("Розваги"); opt3.setText("Пріоритет");
            extraFieldsBox.getChildren().addAll(opt1, opt2, opt3);
        } else {
            opt1.setText("Роумінг"); opt2.setText("Соцмережі");
            extraFieldsBox.getChildren().addAll(opt1, opt2);
        }
    }

    @FXML
    private void loadData() {
        data.clear(); // спочатку чистимо список
        data.addAll(tariffRepo.findAll());
        tariffTable.setItems(data);
        updateTotalStats(data);
    }

    @FXML
    private void onSearchClick() {
        try {
            double min = minPriceField.getText().isEmpty() ? 0 : Double.parseDouble(minPriceField.getText());
            double max = maxPriceField.getText().isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxPriceField.getText());

            ObservableList<Tariff> filtered = data.filtered(t ->
                    t.getMonthlyPrice() >= min && t.getMonthlyPrice() <= max);

            tariffTable.setItems(filtered);
            updateTotalStats(filtered);
        } catch (NumberFormatException e) {
            showError("Помилка", "Введіть коректні числа для пошуку.");
        }
    }

    @FXML
    private void onAddTariff() {
        try {
            String name = newNameField.getText();
            double price = Double.parseDouble(newPriceField.getText());
            int min = Integer.parseInt(newMinField.getText());
            double gb = Double.parseDouble(newGbField.getText());
            int sms = Integer.parseInt(newSmsField.getText());
            String type = typeChoiceBox.getValue();
            String id = UUID.randomUUID().toString();

            if (name.isEmpty() || price < 0) return;

            Tariff t;
            switch (type) {
                case "Business": t = new BusinessTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected(), opt3.isSelected()); break;
                case "Premium": t = new PremiumTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected(), opt3.isSelected()); break;
                default: t = new BaseTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected()); break;
            }

            tariffRepo.save(t);
            loadData();
            clearFields();
        } catch (Exception e) { showError("Помилка", "Перевірте дані."); }
    }

    @FXML
    private void onEditTariff() {
        Tariff selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Помилка", "Оберіть тариф!");
            return;
        }

        try {
            String name = newNameField.getText();
            double price = Double.parseDouble(newPriceField.getText());
            int minutes = Integer.parseInt(newMinField.getText());    // Додано
            double internet = Double.parseDouble(newGbField.getText()); // Додано
            int sms = Integer.parseInt(newSmsField.getText());

            boolean success = tariffRepo.update(selected.getId(), name, price, minutes, internet, sms);

            if (success) {
                selected.setName(name);
                selected.setMonthlyPrice(price);
                selected.setIncludedSms(sms);

                loadData();
                clearFields();
            }
        } catch (NumberFormatException e) {
            showError("Помилка", "Перевірте, чи всі числові поля заповнені правильно.");
        }
    }

    @FXML
    private void onAddClient() {
        Tariff s = tariffTable.getSelectionModel().getSelectedItem();
        if (s == null) return;
        try {
            clientRepo.save(new Client(clientNameField.getText(), clientPhoneField.getText(), "test@mail.com", s));
            clientNameField.clear(); clientPhoneField.clear();
            loadData();
        } catch (Exception e) { showError("Помилка", "Не вдалося додати клієнта."); }
    }

    @FXML
    private void onDeleteClick() {
        Tariff s = tariffTable.getSelectionModel().getSelectedItem();
        if (s != null) { tariffRepo.delete(s.getId()); loadData(); }
    }

    private void updateTotalStats(ObservableList<Tariff> currentList) {

        MobileCompany company = new MobileCompany("Nadiia Telecom", currentList);

        int total = company.calculateTotalClients();

        clientCountLabel.setText("Всього клієнтів: " + total);
    }

    private void clearFields() {
        newNameField.clear(); newPriceField.clear(); newMinField.clear();
        newGbField.clear(); newSmsField.clear();
    }

    private void showError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle(t); a.setContentText(m); a.show();
    }
}