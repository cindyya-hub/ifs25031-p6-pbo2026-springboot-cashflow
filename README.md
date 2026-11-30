# Cashflow (Catatan Keuangan) — Spring Boot + Vaadin + JDBC + AI

Studi kasus Praktikum PBO 2026 (P6). Clean Architecture: `domain ← usecase ← adapter / framework`.

## Langkah awal
1. `./rename.sh <username-anda>` lalu ubah nama folder → `<username>-p6-pbo2026-springboot-cashflow`.
2. Buat database: `CREATE DATABASE pbo2026_cashflow;`
3. Sesuaikan `.env` (DB_*, ROOT_*, OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL).
4. `git init -b main` lalu commit pertama (`.env` & `uploads/` sudah di-ignore).

## Menjalankan
```
.\mvnw.cmd spring-boot:run                 # development (http://localhost:8080)
.\mvnw.cmd clean verify                    # unit test + Jacoco (view/auth/config dikecualikan)
.\mvnw.cmd clean package -Pproduction      # JAR produksi
java -jar target\<username>-p6-pbo2026-springboot-cashflow-0.0.1-SNAPSHOT.jar
```
> Folder ini belum menyertakan Maven Wrapper (`mvnw`). Di IntelliJ: *Maven → Generate wrapper*, atau
> salin `mvnw`, `mvnw.cmd`, `.mvn/` dari proyek Spring Initializr Anda.

Login admin awal: `ROOT_USERNAME` / `ROOT_PASSWORD` di `.env` (default `admin` / `admin`).

## Catatan desain
- Cookie sesi (`cashflow_uid`) **ditandatangani HMAC-SHA256**; set `SESSION_SECRET` di `.env` agar sesi
  bertahan antar-restart (jika kosong, rahasia dibuat acak tiap start).
- Panggilan AI berjalan async (`CompletableFuture` + `UI.setPollInterval`) sehingga ProgressBar tampil tanpa `@Push`.
- Parser JSON respons AI ditulis sendiri (`MiniJson`) agar tidak bergantung pada versi Jackson.
- Unit test AI memakai `InMemoryFinanceAiService` / `HttpSender` palsu / server HTTP lokal — tidak memanggil AI sungguhan.
