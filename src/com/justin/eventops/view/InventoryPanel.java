package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.dao.InventoryItemDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.entity.InventoryItem;
import com.justin.eventops.entity.InventoryLoanTransaction;
import com.justin.eventops.service.InventoryService;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;
import java.util.UUID;

public class InventoryPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JComboBox<InventoryItem> cmbItem;
    private JSpinner spnJumlah;
    private JButton btnPinjam;
    private JButton btnApprove;
    private JButton btnReturn;
    private JButton btnTambahBarang;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final InventoryItemDao itemDao = new InventoryItemDao();
    private final InventoryService inventoryService = new InventoryService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Loan ID", "Kode", "Event ID", "Item ID", "Peminjam", "Qty", "Kembali", "Status", "Kondisi"}, 0);

    public InventoryPanel() {
        table.setModel(model);
        spnJumlah.setModel(new SpinnerNumberModel(1, 1, 999, 1));

        boolean canApprove = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnApprove.setVisible(canApprove);
        btnReturn.setVisible(canApprove);
        btnTambahBarang.setVisible(canApprove);

        btnPinjam.addActionListener(e -> requestLoan());
        btnApprove.addActionListener(e -> approveSelected());
        btnReturn.addActionListener(e -> returnSelected());
        btnTambahBarang.addActionListener(e -> addInventoryItem());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            cmbItem.removeAllItems();
            for (InventoryItem item : inventoryService.getAllItems()) cmbItem.addItem(item);

            model.setRowCount(0);
            for (InventoryLoanTransaction t : inventoryService.getAllLoans()) {
                model.addRow(new Object[]{
                        t.getLoanDetailId(), t.getKodeTransaksiPinjam(), t.getEventId(), t.getItemId(),
                        t.getPeminjamId(), t.getJumlahPinjam(), t.getJumlahKembali(),
                        t.getStatusPeminjaman(), t.getKondisiKembali() != null ? t.getKondisiKembali() : t.getKondisiAwal()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load inventory: " + ex.getMessage());
        }
    }

    private void requestLoan() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        InventoryItem item = (InventoryItem) cmbItem.getSelectedItem();
        if (ev == null || item == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event dan barang wajib dipilih.");
            return;
        }
        int qty = (Integer) spnJumlah.getValue();
        try {
            inventoryService.requestLoan(ev.getEventId(), item.getItemId(), qty, LocalDateTime.now().plusDays(1));
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal ajukan pinjam: " + ex.getMessage());
        }
    }

    private void approveSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long loanId = (Long) model.getValueAt(row, 0);
        try {
            inventoryService.approveLoan(loanId);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal approve: " + ex.getMessage());
        }
    }

    private void returnSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long loanId = (Long) model.getValueAt(row, 0);
        int qtyPinjam = (Integer) model.getValueAt(row, 5);
        String kondisi = (String) JOptionPane.showInputDialog(
                rootPanel, "Pilih kondisi barang kembali:", "Verifikasi Pengembalian",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"BAIK", "RUSAK_RINGAN", "RUSAK_BERAT", "HILANG"}, "BAIK");
        if (kondisi == null) return;
        String catatan = JOptionPane.showInputDialog(rootPanel, "Catatan inspeksi:", "Inspeksi OK");
        try {
            inventoryService.returnLoan(loanId, qtyPinjam, kondisi, catatan == null ? "" : catatan);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal verifikasi kembali: " + ex.getMessage());
        }
    }

    private void addInventoryItem() {
        String nama = JOptionPane.showInputDialog(rootPanel, "Nama barang:");
        if (nama == null || nama.isBlank()) return;
        String kategori = JOptionPane.showInputDialog(rootPanel, "Kategori barang:", "PERLENGKAPAN");
        if (kategori == null || kategori.isBlank()) kategori = "PERLENGKAPAN";
        String stokStr = JOptionPane.showInputDialog(rootPanel, "Stok total:", "10");
        try {
            int stok = Integer.parseInt(stokStr.trim());
            InventoryItem item = new InventoryItem();
            item.setKodeBarang("BRG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            item.setNamaBarang(nama.trim());
            item.setNamaKategori(kategori.trim());
            item.setSpesifikasi("-");
            item.setSerialized(false);
            item.setStokTotal(stok);
            item.setStokTersedia(stok);
            item.setKondisiSaatIni("BAIK");
            item.setStatusUnit("AVAILABLE");
            itemDao.insert(item);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal tambah barang: " + ex.getMessage());
        }
    }
}
