EventOps - Event Organizer Desktop ApplicationAplikasi desktop manajemen operasional Event Organizer berbasis Java Swing, JDBC (MySQL), dan IntelliJ GUI Designer (.form) dengan arsitektur berlapis (dao, entity, service, util, view).Fitur UtamaAutentikasi & RBAC: Login menggunakan password hashing (SHA-256 + random salt), manajemen sesi (SessionManager), dan hak akses berbasis peran (ADMIN, COORDINATOR, CREW).Manajemen Event: CRUD event lengkap beserta relasi anggota (event_members) dan zona (event_zones).Inventory & Peminjaman Barang: Kelola stok barang (serialized & non-serialized), pengajuan pinjam, persetujuan (approve), serta verifikasi pengembalian dengan transaksi database ACID (COMMIT/ROLLBACK).Absensi Crew (Attendances): Check-in / check-out crew yang terikat wajib ke event_id dengan validasi anti-duplikat per event, crew, dan tanggal.Laporan Insiden (Incidents): Pelaporan insiden per event, upload file bukti lokal ke folder uploads/incidents/ via JFileChooser, dan pelacakan riwayat penanganan.Operasional Pendukung: Task assignment (tasks & task_assignees), Runsheet (runsheets), Checklist (checklist_records), Dokumen Event (event_document), Notifikasi/Broadcast (notifications), dan Audit Log (audit_logs).Export Laporan: Export audit_logs ke format CSV.Catatan Aturan Bisnis: event_id wajib dipilih pada setiap transaksi peminjaman barang, absensi crew, dan pelaporan incident.Hak Akses (Role)RoleHak Akses UtamaADMINAkses penuh ke seluruh modul, manajemen user & permission, export CSV audit log.COORDINATORKelola event/runsheet/task/checklist, approve/tolak pinjam & verifikasi kembali barang, broadcast notifikasi, export CSV.CREWMelihat jadwal/task, absensi check-in/out, ajukan pinjam barang, lapor incident, melihat notifikasi & dokumen event.Struktur Folder Projecteventops/
├───lib/
│       mysql-connector-j-x.x.x.jar
├───uploads/
│       documents/
│       incidents/
├───sql/
│       schema.sql
└───src/
    └───com/justin/eventops/
        ├───dao/
        │       AttendanceDao.java
        │       AuditLogDao.java
        │       ChecklistDao.java
        │       DaoService.java
        │       EventDao.java
        │       EventDocumentDao.java
        │       IncidentDao.java
        │       InventoryItemDao.java
        │       InventoryLoanDao.java
        │       NotificationDao.java
        │       RunsheetDao.java
        │       TaskDao.java
        │       UserDao.java
        ├───entity/
        │       Attendance.java
        │       AuditLog.java
        │       ChecklistRecord.java
        │       Event.java
        │       EventDocument.java
        │       Incident.java
        │       InventoryItem.java
        │       InventoryLoanTransaction.java
        │       Notification.java
        │       Runsheet.java
        │       Task.java
        │       User.java
        ├───service/
        │       AttendanceService.java
        │       AuthService.java
        │       InventoryService.java
        │       IncidentService.java
        │       ReportService.java
        ├───util/
        │       FileStorageUtil.java
        │       MySQLUtil.java
        │       PasswordUtil.java
        │       SessionManager.java
        └───view/
                AttendancePanel.form
                AttendancePanel.java
                EventPanel.form
                EventPanel.java
                IncidentPanel.form
                IncidentPanel.java
                InventoryPanel.form
                InventoryPanel.java
                LoginPanel.form
                LoginPanel.java
                Main.java
                MainPanel.form
                MainPanel.java

PrasyaratJDK 17 atau lebih baruIntelliJ IDEA (disarankan agar dukungan GUI Designer .form berjalan mulus)MySQL Server 8.x (atau MariaDB yang kompatibel)MySQL Connector/J (.jar)Cara Setup & Menjalankan1. Setup Database MySQLJalankan MySQL Server.Eksekusi file sql/schema.sql untuk membuat database eventops_db beserta 12 tabel entitas dan tabel relasinya.Generate hash password untuk akun awal menggunakan PasswordUtil:System.out.println(com.justin.eventops.util.PasswordUtil.hashPassword("Admin123!"));

Masukkan hash tersebut ke REPLACE_WITH_HASH pada query seed users, lalu jalankan query seed data.2. Konfigurasi Koneksi DatabaseSesuaikan URL, USER, dan PASS di src/com/justin/eventops/util/MySQLUtil.java dengan environment MySQL lokal kamu:private static final String URL =
        "jdbc:mysql://localhost:3306/eventops_db?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
private static final String USER = "root";
private static final String PASS = "";

3. Konfigurasi IntelliJ IDEALetakkan file mysql-connector-j-*.jar di dalam folder lib/.Buka File → Project Structure → Modules → Dependencies → + → JARs or directories..., lalu pilih file JAR tersebut.Pastikan pengaturan GUI Designer aktif: Settings → Editor → GUI Designer → Generate GUI into: Binary class files (default) atau Java source code.Pastikan folder uploads/documents/ dan uploads/incidents/ tersedia (otomatis dibuat oleh FileStorageUtil saat pertama kali upload).4. Jalankan AplikasiRun class:com.justin.eventops.view.Main

Akun Seed Default (Setelah Hash Diisi)RoleEmailPasswordADMINadmin@eventops.localAdmin123!COORDINATORcoord@eventops.localAdmin123!CREWcrew@eventops.localAdmin123!Catatan & TroubleshootingClassNotFoundException: com.mysql.cj.jdbc.Driver: Pastikan JAR mysql-connector-j sudah ditambahkan di Module Dependencies IntelliJ.NullPointerException pada komponen Swing di Panel: Pastikan project di-build melalui IntelliJ (bukan javac manual tanpa plugin GUI Designer) dan tidak ada field .form yang bentrok dengan final.Gagal Login Padahal Password Benar: Pastikan kolom password_hash di tabel users berisi format salt:hash hasil dari PasswordUtil.hashPassword(...) dan status_aktif = 1.
