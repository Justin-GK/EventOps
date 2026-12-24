package com.justin.eventops.dao;

import com.justin.eventops.entity.InventoryLoanTransaction;
import com.justin.eventops.util.MySQLUtil;

import java.sql.*;
import java.util.*;

public class InventoryLoanDao implements DaoService<InventoryLoanTransaction, Long> {
    @Override
    public Long insert(InventoryLoanTransaction t) throws SQLException {
        String sql = """
                INSERT INTO inventory_loan_transaction
                (kode_transaksi_pinjam, event_id, item_id, peminjam_id, nomor_seri, jumlah_pinjam, tanggal_pinjam, rencana_kembali, status_peminjaman, kondisi_awal)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getKodeTransaksiPinjam());
            ps.setLong(2, t.getEventId());
            ps.setLong(3, t.getItemId());
            ps.setLong(4, t.getPeminjamId());
            ps.setString(5, t.getNomorSeri());
            ps.setInt(6, t.getJumlahPinjam());
            ps.setTimestamp(7, Timestamp.valueOf(t.getTanggalPinjam()));
            ps.setTimestamp(8, Timestamp.valueOf(t.getRencanaKembali()));
            ps.setString(9, t.getStatusPeminjaman());
            ps.setString(10, t.getKondisiAwal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override public boolean update(InventoryLoanTransaction t) throws SQLException { return false; }
    @Override public boolean deleteById(Long id) throws SQLException { return false; }

    @Override
    public Optional<InventoryLoanTransaction> findById(Long id) throws SQLException {
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM inventory_loan_transaction WHERE loan_detail_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<InventoryLoanTransaction> findAll() throws SQLException {
        List<InventoryLoanTransaction> list = new ArrayList<>();
        try (Connection c = MySQLUtil.createConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM inventory_loan_transaction ORDER BY loan_detail_id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private InventoryLoanTransaction map(ResultSet rs) throws SQLException {
        InventoryLoanTransaction t = new InventoryLoanTransaction();
        t.setLoanDetailId(rs.getLong("loan_detail_id"));
        t.setKodeTransaksiPinjam(rs.getString("kode_transaksi_pinjam"));
        t.setEventId(rs.getLong("event_id"));
        t.setItemId(rs.getLong("item_id"));
        t.setPeminjamId(rs.getLong("peminjam_id"));
        long app = rs.getLong("approver_id");
        t.setApproverId(rs.wasNull() ? null : app);
        t.setNomorSeri(rs.getString("nomor_seri"));
        t.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
        t.setJumlahKembali(rs.getInt("jumlah_kembali"));
        t.setTanggalPinjam(rs.getTimestamp("tanggal_pinjam").toLocalDateTime());
        t.setRencanaKembali(rs.getTimestamp("rencana_kembali").toLocalDateTime());
        Timestamp act = rs.getTimestamp("tanggal_kembali_aktual");
        if (act != null) t.setTanggalKembaliAktual(act.toLocalDateTime());
        t.setStatusPeminjaman(rs.getString("status_peminjaman"));
        t.setKondisiAwal(rs.getString("kondisi_awal"));
        t.setKondisiKembali(rs.getString("kondisi_kembali"));
        t.setCatatanInspeksi(rs.getString("catatan_inspeksi"));
        return t;
    }
}
