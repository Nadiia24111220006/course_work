package com.mobilecompany.repository;

import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.util.DatabaseHandler;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {
    private final TariffRepository tariffRepository;

    public ClientRepository(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    public void save(Client client) {
        String sql = "MERGE INTO clients AS target " +
                "USING (SELECT ? AS id) AS source ON (target.id = source.id) " +
                "WHEN MATCHED THEN UPDATE SET tariff_id = ? " +
                "WHEN NOT MATCHED THEN INSERT (id, name, phone, email, tariff_id, registration_date) " +
                "VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, client.getId());
            pstmt.setString(2, client.getTariff() != null ? client.getTariff().getId() : null);

            pstmt.setString(3, client.getId());
            pstmt.setString(4, client.getName());
            pstmt.setString(5, client.getPhoneNumber());
            pstmt.setString(6, client.getEmail());
            pstmt.setString(7, client.getTariff() != null ? client.getTariff().getId() : null);
            pstmt.setDate(8, Date.valueOf(client.getRegistrationDate()));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Помилка збереження клієнта: " + e.getMessage());
        }
    }

    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Tariff t = tariffRepository.findById(rs.getString("tariff_id"));
                clients.add(new Client(rs.getString("name"), rs.getString("phone"), rs.getString("email"), t));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return clients;
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}