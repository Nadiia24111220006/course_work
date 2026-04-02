package com.mobilecompany.repository;

import com.mobilecompany.model.*;
import com.mobilecompany.util.DatabaseHandler;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TariffRepository {

    public void save(Tariff tariff) {
        String sql = "MERGE INTO tariffs AS target " +
                "USING (SELECT ? AS id) AS source ON (target.id = source.id) " +
                "WHEN MATCHED THEN UPDATE SET name = ?, price = ?, minutes = ?, sms = ?, internet = ? " +
                "WHEN NOT MATCHED THEN INSERT (id, name, price, minutes, sms, internet, tariff_type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tariff.getId());
            pstmt.setString(2, tariff.getName());
            pstmt.setDouble(3, tariff.getMonthlyPrice());
            pstmt.setInt(4, tariff.getIncludedMinutes());
            pstmt.setInt(5, tariff.getIncludedSms());
            pstmt.setDouble(6, tariff.getIncludedInternetGB());

            pstmt.setString(7, tariff.getId());
            pstmt.setString(8, tariff.getName());
            pstmt.setDouble(9, tariff.getMonthlyPrice());
            pstmt.setInt(10, tariff.getIncludedMinutes());
            pstmt.setInt(11, tariff.getIncludedSms());
            pstmt.setDouble(12, tariff.getIncludedInternetGB());
            pstmt.setString(13, tariff.getClass().getSimpleName());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Помилка збереження тарифу: " + e.getMessage());
        }
    }

    public List<Tariff> findAll() {
        List<Tariff> tariffs = new ArrayList<>();
        // Отримуємо тарифи та рахуємо кількість клієнтів для кожного через підзапит
        String sql = "SELECT t.*, (SELECT COUNT(*) FROM clients WHERE tariff_id = t.id) as client_count FROM tariffs t";

        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Tariff t = mapRowToTariff(rs);
                int count = rs.getInt("client_count");
                for (int i = 0; i < count; i++) t.addClient();
                tariffs.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tariffs;
    }

    public Tariff findById(String id) {
        if (id == null) return null;
        String sql = "SELECT * FROM tariffs WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRowToTariff(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM tariffs WHERE id = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    private Tariff mapRowToTariff(ResultSet rs) throws SQLException {
        String type = rs.getString("tariff_type");
        String id = rs.getString("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        int min = rs.getInt("minutes");
        int sms = rs.getInt("sms");
        double gb = rs.getDouble("internet");

        return switch (type) {
            case "PremiumTariff" -> new PremiumTariff(id, name, price, min, sms, gb, true, true, true);
            case "BusinessTariff" -> new BusinessTariff(id, name, price, min, sms, gb, true, true, true);
            default -> new BaseTariff(id, name, price, min, sms, gb, false, false);
        };
    }
    public boolean update(String id, String newName, double newPrice) {
        String sql = "UPDATE tariffs SET name = ?, price = ? WHERE id = ?";

        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newName);
            pstmt.setDouble(2, newPrice);
            pstmt.setString(3, id);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Помилка оновлення тарифу: " + e.getMessage());
            return false;
        }
    }
    public boolean exists(String id) { return findById(id) != null; }
}