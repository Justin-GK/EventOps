package com.justin.eventops.view;

import com.justin.eventops.dao.EventDao;
import com.justin.eventops.dao.EventDocumentDao;
import com.justin.eventops.entity.Event;
import com.justin.eventops.entity.EventDocument;
import com.justin.eventops.service.AuditService;
import com.justin.eventops.util.FileStorageUtil;
import com.justin.eventops.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;

public class DocumentPanel {
    private JPanel rootPanel;
    private JPanel topPanel;
    private JComboBox<Event> cmbEvent;
    private JTextField txtJudul;
    private JComboBox<String> cmbKategori;
    private JButton btnPilihFile;
    private JButton btnUpload;
    private JButton btnHapus;
    private JButton btnRefresh;
    private JScrollPane scrollPane;
    private JTable table;

    private final EventDao eventDao = new EventDao();
    private final EventDocumentDao documentDao = new EventDocumentDao();
    private final AuditService auditService = new AuditService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Event ID", "Uploader", "Judul", "Kategori", "File Path", "Uploaded At"}, 0);
    private File selectedFile;

    public DocumentPanel() {
        table.setModel(model);
        cmbKategori.setModel(new DefaultComboBoxModel<>(new String[]{"PROPOSAL", "RUNSHEET", "LAYOUT", "PERIZINAN", "LAINNYA"}));

        boolean canManage = SessionManager.isAdmin() || SessionManager.isCoordinator();
        btnHapus.setVisible(canManage);

        btnPilihFile.addActionListener(e -> chooseFile());
        btnUpload.addActionListener(e -> uploadDocument());
        btnHapus.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> reload());
        reload();
    }

    public JPanel getRootPanel() { return rootPanel; }

    public void reload() {
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDao.findAll()) cmbEvent.addItem(ev);

            model.setRowCount(0);
            for (EventDocument d : documentDao.findAll()) {
                model.addRow(new Object[]{
                        d.getDocumentId(), d.getEventId(), d.getUploaderId(),
                        d.getJudulDokumen(), d.getKategoriDokumen(), d.getFileUrl(), d.getUploadedAt()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal load dokumen: " + ex.getMessage());
        }
    }

    private void chooseFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(rootPanel) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            btnPilihFile.setText(selectedFile.getName());
        }
    }

    private void uploadDocument() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(rootPanel, "Event wajib dipilih.");
            return;
        }
        String judul = txtJudul.getText().trim();
        if (judul.isEmpty() || selectedFile == null) {
            JOptionPane.showMessageDialog(rootPanel, "Judul dokumen dan file wajib diisi.");
            return;
        }
        try {
            var user = SessionManager.getCurrentUser();
            if (user == null) throw new IllegalStateException("Belum login.");
            String savedPath = FileStorageUtil.saveFile(selectedFile, "documents");

            EventDocument doc = new EventDocument();
            doc.setEventId(ev.getEventId());
            doc.setUploaderId(user.getUserId());
            doc.setJudulDokumen(judul);
            doc.setKategoriDokumen((String) cmbKategori.getSelectedItem());
            doc.setFileUrl(savedPath);

            Long id = documentDao.insert(doc);
            auditService.record("Upload dokumen #" + id + " eventId=" + ev.getEventId());
            txtJudul.setText("");
            selectedFile = null;
            btnPilihFile.setText("Pilih File");
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal upload dokumen: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Long id = (Long) model.getValueAt(row, 0);
        try {
            documentDao.deleteById(id);
            auditService.record("Hapus dokumen #" + id);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rootPanel, "Gagal hapus dokumen: " + ex.getMessage());
        }
    }
}
