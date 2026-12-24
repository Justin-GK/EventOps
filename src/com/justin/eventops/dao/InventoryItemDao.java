package com.justin.eventops.dao;

import com.justin.eventops.entity.InventoryItem;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class InventoryItemDao implements DaoService<InventoryItem, Long> {
    @Override
    public Long insert(InventoryItem item) throws SQLException {
        String sql = """
                INSERT INTO inventory_items (kode_barang, nama_barang, nama_kategori, spesifikasi, is_serialized, nomor_seri, stok_total, stok_tersedia, kondisi_saat_ini, status_unit)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getKodeBarang());
            ps.setString(2, item.getNamaBarang());
            ps.setString(3, item.getNamaKategori());
            ps.setString(4, item.getSpesifikasi());
            ps.setBoolean(5, item.isSerialized());
            ps.setString(6, item.getNomorSeri());
            ps.setInt(7, item.getStokTotal());
            ps.setInt(8, item.getStokTersedia());
            ps.setString(9, item.getKondisiSaatIni());
            ps.setString(10, item.getStatusUnit());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public boolean update(InventoryItem item) throws SQLException {
        String sql = """
                UPDATE inventory_items SET nama_barang=?, nama_kategori=?, spesifikasi=?, nomor_seri=?, stok_total=?, stok_tersedia=?, kondisi_saat_ini=?, status_unit=?
                WHERE item_id=?
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getNamaBarang());
            ps.setString(2, item.getNamaKategori());
            ps.setString(3, item.getSpesifikasi());
            ps.setString(4, item.getNomorSeri());
            ps.setInt(5, item.getStokTotal());
            ps.setInt(6, item.getStokTersedia());
            ps.setString(7, item.getKondisiSaatIni());
            ps.setString(8, item.getStatusUnit());
            ps.setLong(9, item.getItemId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM inventory_items WHERE item_id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<InventoryItem> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM inventory_items WHERE item_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<InventoryItem> findAll() throws SQLException {
        List<InventoryItem> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM inventory_items ORDER BY nama_barang");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private InventoryItem map(ResultSet rs) throws SQLException {
        InventoryItem item = new InventoryItem();
        item.setItemId(rs.getLong("item_id"));
        item.setKodeBarang(rs.getString("kode_barang"));
        item.setNamaBarang(rs.getString("nama_barang"));
        item.setNamaKategori(rs.getString("nama_kategori"));
        item.setSpesifikasi(rs.getString("spesifikasi"));
        item.setSerialized(rs.getBoolean("is_serialized"));
        item.setNomorSeri(rs.getString("nomor_seri"));
        item.setStokTotal(rs.getInt("stok_total"));
        item.setStokTersedia(rs.getInt("stok_tersedia"));
        item.setKondisiSaatIni(rs.getString("kondisi_saat_ini"));
        item.setStatusUnit(rs.getString("status_unit"));
        return item;
    }
}
