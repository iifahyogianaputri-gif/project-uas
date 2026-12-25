# Paket Proyek UAS (Modul 15 COTS)

Berisi dua folder proyek Maven terpisah:
1. `projectuas-backend/` — Spring Boot Modular Monolith REST API (`/api/pesanan`) + `schema.sql` & `data.sql`.
2. `projectuas/` — Pure Frontend Java Swing menggunakan `java.net.http.HttpClient` (tanpa JDBC).

Buka keduanya secara terpisah di Apache NetBeans (`File -> Open Project...`), jalankan MySQL, jalankan `projectuas-backend`, lalu jalankan `projectuas`.
