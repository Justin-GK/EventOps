package com.justin.eventops.service;

import com.justin.eventops.dao.AuditLogDao;
import com.justin.eventops.dao.InventoryItemDao;
import com.justin.eventops.dao.InventoryLoanDao;
import com.justin.eventops.entity.*;
import com.justin.eventops.util.MySQLUtil;
import com.justin.eventops.util.SessionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class InventoryService {
    private final InventoryItemDao itemDao = new InventoryItemDao();
    private final InventoryLoanDao loanDao = new InventoryLoanDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public List<InventoryItem> getAllItems() throws SQLException { return itemDao.findAll(); }
    public List<InventoryLoanTransaction> getAllLoans() throws SQLException { return loanDao.findAll(); }

    public Long requestLoan(Long eventId, Long itemId, int jumlah, LocalDateTime rencanaKembali) throws SQLException {
        if (eventId == null) throw new IllegalArgumentException("Event wajib dipilih untuk transaksi peminjaman.");
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pinjam harus > 0.");
        User current = SessionManager.getCurrentUser();
        if (current == null) throw new IllegalStateException("Sesi login tidak ditemukan.");

        String kode = "LN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        InventoryLoanTransaction t = new InventoryLoanTransaction();
        t.setKodeTransaksiPinjam(kode);
        t.setEventId(eventId);
        t.setItemId(itemId);
        t.setPeminjamId(current.getUserId());
        t.setJumlahPinjam(jumlah);
        t.setTanggalPinjam(LocalDateTime.now());
        t.setRencanaKembali(rencanaKembali);
        t.setStatusPeminjaman("PENDING");
        t.setKondisiAwal("BAIK");

        Long id = loanDao.insert(t);
        AuditLog log = new AuditLog();
        log.setUserId(current.getUserId());
        log.setDeskripsi("Ajuan pinjam " + kode + " eventId=" + eventId + " itemId=" + itemId + " qty=" + jumlah);
        auditDao.insert(log);
        return id;
    }

    public void approveLoan(Long loanId) throws SQLException {
        User actor = SessionManager.getCurrentUser();
        if (actor == null || (!SessionManager.isAdmin() && !SessionManager.isCoordinator())) {
            throw new SecurityException("Hanya Admin atau Koordinator yang dapat menyetujui peminjaman.");
        }

        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                long itemId;
                int qty;
                String kode;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT item_id, jumlah_pinjam, kode_transaksi_pinjam, status_peminjaman FROM inventory_loan_transaction WHERE loan_detail_id=? FOR UPDATE")) {
                    ps.setLong(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Transaksi tidak ditemukan.");
                        if (!"PENDING".equals(rs.getString("status_peminjaman"))) {
                            throw new IllegalStateException("Status transaksi bukan PENDING.");
                        }
                        itemId = rs.getLong("item_id");
                        qty = rs.getInt("jumlah_pinjam");
                        kode = rs.getString("kode_transaksi_pinjam");
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE inventory_items SET stok_tersedia = stok_tersedia - ? WHERE item_id=? AND stok_tersedia >= ?")) {
                    ps.setInt(1, qty);
                    ps.setLong(2, itemId);
                    ps.setInt(3, qty);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Stok barang tidak mencukupi.");
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE inventory_loan_transaction SET status_peminjaman='APPROVED', approver_id=? WHERE loan_detail_id=?")) {
                    ps.setLong(1, actor.getUserId());
                    ps.setLong(2, loanId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO audit_logs (user_id, deskripsi) VALUES (?, ?)")) {
                    ps.setLong(1, actor.getUserId());
                    ps.setString(2, "Approve peminjaman " + kode);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }

    public void returnLoan(Long loanId, int jumlahKembali, String kondisiKembali, String catatan) throws SQLException {
        User actor = SessionManager.getCurrentUser();
        if (actor == null || (!SessionManager.isAdmin() && !SessionManager.isCoordinator())) {
            throw new SecurityException("Hanya Admin atau Koordinator yang dapat memverifikasi pengembalian.");
        }

        try (Connection c = MySQLUtil.createConnection()) {
            c.setAutoCommit(false);
            try {
                long itemId;
                int qtyPinjam;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT item_id, jumlah_pinjam FROM inventory_loan_transaction WHERE loan_detail_id=? FOR UPDATE")) {
                    ps.setLong(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Transaksi tidak ditemukan.");
                        itemId = rs.getLong("item_id");
                        qtyPinjam = rs.getInt("jumlah_pinjam");
                    }
                }

                int goodStock = "BAIK".equalsIgnoreCase(kondisiKembali) ? jumlahKembali : 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE inventory_items SET stok_tersedia = LEAST(stok_total, stok_tersedia + ?), kondisi_saat_ini=? WHERE item_id=?")) {
                    ps.setInt(1, goodStock);
                    ps.setString(2, kondisiKembali);
                    ps.setLong(3, itemId);
                    ps.executeUpdate();
                }

                String status = (jumlahKembali >= qtyPinjam && "BAIK".equalsIgnoreCase(kondisiKembali))
                        ? "RETURNED" : "ISSUE_REPORTED";
                try (PreparedStatement ps = c.prepareStatement("""
                        UPDATE inventory_loan_transaction
                        SET jumlah_kembali=?, kondisi_kembali=?, catatan_inspeksi=?, tanggal_kembali_aktual=NOW(), status_peminjaman=?
                        WHERE loan_detail_id=?
                        """)) {
                    ps.setInt(1, jumlahKembali);
                    ps.setString(2, kondisiKembali);
                    ps.setString(3, catatan);
                    ps.setString(4, status);
                    ps.setLong(5, loanId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO audit_logs (user_id, deskripsi) VALUES (?, ?)")) {
                    ps.setLong(1, actor.getUserId());
                    ps.setString(2, "Verifikasi kembali loanId=" + loanId + " kondisi=" + kondisiKembali);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException(ex.getMessage(), ex);
            }
        }
    }
}
