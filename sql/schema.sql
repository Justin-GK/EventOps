CREATE DATABASE IF NOT EXISTS eventops_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eventops_db;

-- 1. users
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    no_telepon VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    foto_profil VARCHAR(255),
    nama_role VARCHAR(40) NOT NULL, -- ADMIN, COORDINATOR, CREW
    status_aktif TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabel bantu normalisasi daftar_permissions dari Users
CREATE TABLE user_permissions (
    user_id BIGINT NOT NULL,
    permission_code VARCHAR(80) NOT NULL,
    PRIMARY KEY (user_id, permission_code),
    CONSTRAINT fk_perm_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 2. events
CREATE TABLE events (
    event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    creator_id BIGINT NOT NULL,
    nama_event VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    lokasi_utama VARCHAR(150) NOT NULL,
    tanggal_mulai DATETIME NOT NULL,
    tanggal_selesai DATETIME NOT NULL,
    status_event VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_creator FOREIGN KEY (creator_id) REFERENCES users(user_id)
);

CREATE TABLE event_members (
    event_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, user_id),
    CONSTRAINT fk_em_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_em_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE event_zones (
    zone_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    nama_zona VARCHAR(100) NOT NULL,
    kapasitas INT DEFAULT 0,
    CONSTRAINT fk_ez_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE
);

-- 3. event_document
CREATE TABLE event_document (
    document_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    uploader_id BIGINT NOT NULL,
    judul_dokumen VARCHAR(150) NOT NULL,
    kategori_dokumen VARCHAR(60) NOT NULL,
    file_url VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_doc_uploader FOREIGN KEY (uploader_id) REFERENCES users(user_id)
);

-- 4. runsheets
CREATE TABLE runsheets (
    runsheet_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    zone_id BIGINT NULL,
    pic_user_id BIGINT NULL,
    urutan_agenda INT NOT NULL,
    nama_kegiatan VARCHAR(150) NOT NULL,
    deskripsi_kegiatan TEXT,
    waktu_mulai DATETIME NOT NULL,
    waktu_selesai DATETIME NOT NULL,
    status_agenda VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_rs_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_rs_zone FOREIGN KEY (zone_id) REFERENCES event_zones(zone_id) ON DELETE SET NULL,
    CONSTRAINT fk_rs_pic FOREIGN KEY (pic_user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 5. inventory_items
CREATE TABLE inventory_items (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(60) NOT NULL UNIQUE,
    nama_barang VARCHAR(150) NOT NULL,
    nama_kategori VARCHAR(80) NOT NULL,
    spesifikasi TEXT,
    is_serialized TINYINT(1) NOT NULL DEFAULT 0,
    nomor_seri VARCHAR(100) NULL,
    stok_total INT NOT NULL DEFAULT 0,
    stok_tersedia INT NOT NULL DEFAULT 0,
    kondisi_saat_ini VARCHAR(40) NOT NULL DEFAULT 'BAIK',
    status_unit VARCHAR(40) NOT NULL DEFAULT 'AVAILABLE'
);

-- 6. inventory_loan_transaction (event_id WAJIB)
CREATE TABLE inventory_loan_transaction (
    loan_detail_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi_pinjam VARCHAR(60) NOT NULL,
    event_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    peminjam_id BIGINT NOT NULL,
    approver_id BIGINT NULL,
    nomor_seri VARCHAR(100) NULL,
    jumlah_pinjam INT NOT NULL,
    jumlah_kembali INT NOT NULL DEFAULT 0,
    tanggal_pinjam DATETIME NOT NULL,
    rencana_kembali DATETIME NOT NULL,
    tanggal_kembali_aktual DATETIME NULL,
    status_peminjaman VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    kondisi_awal VARCHAR(40) NOT NULL DEFAULT 'BAIK',
    kondisi_kembali VARCHAR(40) NULL,
    catatan_inspeksi TEXT,
    CONSTRAINT fk_loan_event FOREIGN KEY (event_id) REFERENCES events(event_id),
    CONSTRAINT fk_loan_item FOREIGN KEY (item_id) REFERENCES inventory_items(item_id),
    CONSTRAINT fk_loan_borrower FOREIGN KEY (peminjam_id) REFERENCES users(user_id),
    CONSTRAINT fk_loan_approver FOREIGN KEY (approver_id) REFERENCES users(user_id)
);

-- 7. tasks
CREATE TABLE tasks (
    task_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    zone_id BIGINT NULL,
    creator_id BIGINT NOT NULL,
    judul_task VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    prioritas VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    deadline DATETIME NULL,
    status_task VARCHAR(30) NOT NULL DEFAULT 'TODO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_task_zone FOREIGN KEY (zone_id) REFERENCES event_zones(zone_id) ON DELETE SET NULL,
    CONSTRAINT fk_task_creator FOREIGN KEY (creator_id) REFERENCES users(user_id)
);

CREATE TABLE task_assignees (
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (task_id, user_id),
    CONSTRAINT fk_ta_task FOREIGN KEY (task_id) REFERENCES tasks(task_id) ON DELETE CASCADE,
    CONSTRAINT fk_ta_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 8. checklist_records
CREATE TABLE checklist_records (
    checklist_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    zone_id BIGINT NULL,
    pic_user_id BIGINT NULL,
    pemeriksa_id BIGINT NULL,
    judul_checklist VARCHAR(150) NOT NULL,
    kategori_checklist VARCHAR(80) NOT NULL,
    nama_item VARCHAR(150) NOT NULL,
    status_pemeriksaan VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    catatan_hasil TEXT,
    checked_at DATETIME NULL,
    CONSTRAINT fk_chk_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_chk_zone FOREIGN KEY (zone_id) REFERENCES event_zones(zone_id) ON DELETE SET NULL,
    CONSTRAINT fk_chk_pic FOREIGN KEY (pic_user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    CONSTRAINT fk_chk_checker FOREIGN KEY (pemeriksa_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 9. attendances (event_id WAJIB)
CREATE TABLE attendances (
    attendance_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    crew_id BIGINT NOT NULL,
    tanggal_kehadiran DATE NOT NULL,
    waktu_check_in DATETIME NULL,
    waktu_check_out DATETIME NULL,
    status_kehadiran VARCHAR(30) NOT NULL DEFAULT 'HADIR',
    catatan TEXT,
    UNIQUE KEY uq_attendance_event_crew_date (event_id, crew_id, tanggal_kehadiran),
    CONSTRAINT fk_att_event FOREIGN KEY (event_id) REFERENCES events(event_id),
    CONSTRAINT fk_att_crew FOREIGN KEY (crew_id) REFERENCES users(user_id)
);

-- 10. incidents (event_id WAJIB)
CREATE TABLE incidents (
    incident_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    zone_id BIGINT NULL,
    pelapor_id BIGINT NOT NULL,
    pic_id BIGINT NULL,
    judul_incident VARCHAR(150) NOT NULL,
    deskripsi TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status_incident VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    bukti_url VARCHAR(255),
    riwayat_penanganan TEXT,
    waktu_kejadian DATETIME NOT NULL,
    CONSTRAINT fk_inc_event FOREIGN KEY (event_id) REFERENCES events(event_id),
    CONSTRAINT fk_inc_zone FOREIGN KEY (zone_id) REFERENCES event_zones(zone_id) ON DELETE SET NULL,
    CONSTRAINT fk_inc_reporter FOREIGN KEY (pelapor_id) REFERENCES users(user_id),
    CONSTRAINT fk_inc_pic FOREIGN KEY (pic_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 11. notifications
CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NULL,
    pengirim_id BIGINT NOT NULL,
    tipe_pesan VARCHAR(30) NOT NULL DEFAULT 'BROADCAST',
    judul VARCHAR(150) NOT NULL,
    isi_pesan TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_sender FOREIGN KEY (pengirim_id) REFERENCES users(user_id)
);

CREATE TABLE notification_recipients (
    notification_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    read_at DATETIME NULL,
    PRIMARY KEY (notification_id, user_id),
    CONSTRAINT fk_nr_notif FOREIGN KEY (notification_id) REFERENCES notifications(notification_id) ON DELETE CASCADE,
    CONSTRAINT fk_nr_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 12. audit_logs
CREATE TABLE audit_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    deskripsi TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);
