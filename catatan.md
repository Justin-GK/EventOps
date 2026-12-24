# EventOps — Event Organizer Desktop (Java Swing + JDBC MySQL)

Aplikasi desktop manajemen operasional event berbasis **Java Swing**, **IntelliJ GUI Designer (`.form`)**, dan **MySQL JDBC**.

## Struktur Utama
- `src/com/justin/eventops/entity/` — 12 entitas utama (`User`, `Event`, `InventoryItem`, `InventoryLoanTransaction`, `Attendance`, `Incident`, `Task`, `Runsheet`, `ChecklistRecord`, `EventDocument`, `Notification`, `AuditLog`)
- `src/com/justin/eventops/dao/` — Layer akses data JDBC (`DaoService` + 12 DAO)
- `src/com/justin/eventops/service/` — Layer logika bisnis & transaksi (`AuthService`, `EventService`, `InventoryService`, `AttendanceService`, `IncidentService`, `ChecklistService`, `TaskService`, `NotificationService`, `AuditService`, `ReportService`)
- `src/com/justin/eventops/util/` — Utilitas (`MySQLUtil`, `PasswordUtil`, `SessionManager`, `FileStorageUtil`, `ValidationUtil`)
- `src/com/justin/eventops/view/` — Tampilan Swing + file `.form` IntelliJ GUI Designer
- `sql/schema.sql` — Skema database `eventops_db`
- `lib/mysql-connector-j-26.10.0.jar` — Driver JDBC MySQL
- `uploads/documents/` & `uploads/incidents/` — Penyimpanan file lokal

## Setup di IntelliJ IDEA & MySQL
1. Jalankan MySQL Server dan eksekusi `sql/schema.sql`.
2. Pastikan folder `src/` ditandai sebagai **Sources Root** di IntelliJ IDEA.
3. Tambahkan `lib/mysql-connector-j-26.10.0.jar` di `File -> Project Structure -> Modules -> Dependencies -> + -> JARs or directories`.
4. Sesuaikan kredensial `URL`, `USER`, `PASS` pada `src/com/justin/eventops/util/MySQLUtil.java`.
5. Jalankan `Build -> Rebuild Project` di IntelliJ IDEA (agar GUI Designer menyuntikkan inisialisasi komponen `.form`).
6. Jalankan class `com.justin.eventops.view.Main`.

## Akun Seed Default
Generate hash password menggunakan `PasswordUtil.hashPassword("Admin123!")` lalu insert ke tabel `users`:
- **ADMIN**: `admin@eventops.local` | `Admin123!`
- **COORDINATOR**: `coord@eventops.local` | `Admin123!`
- **CREW**: `crew@eventops.local` | `Admin123!`
