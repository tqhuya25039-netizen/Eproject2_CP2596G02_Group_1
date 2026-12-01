# Ninh Kieu Pharma

Ứng dụng JavaFX quản lý nhà thuốc, dùng MySQL để lưu dữ liệu nhân sự, sản phẩm, tồn kho và bán hàng.

## Install on Windows x64

1. Run `NinhKieuPharma-Setup-1.0.1-x64.exe` and open **NinhKieuPharma** from the Start menu or the desktop shortcut. The installer includes Java and JavaFX. The application requires access to a MySQL 8.0.16 or later server.
2. On first launch, enter the MySQL host, port, username, and password. Select **Test Connection** to verify the connection and list the databases available to your MySQL account.
3. Select **Use an existing database** to sign in with an existing application account. Select **Create a new database** to set up the schema and create the first administrator. **Load sample data** is optional and off by default.

The application saves settings per Windows account and protects the MySQL password with Windows DPAPI. To change the connection, open **Ninh Kieu Pharma - Database Setup** from the Start menu. Creating a database requires a MySQL account with permission to create databases and tables.

### Rebuild the installer

On Windows x64, run `.\environment\build-windows.ps1` in PowerShell with JDK 21 or later and Maven. A full installer build also needs WiX; with JDK 21 or 22, use WiX 3 and pass its directory with `-WixBin`. Use `-AppImageOnly` to build only the standalone application directory. Output goes to a versioned package folder under `build/`, containing the runnable app image, a copy of this guide, and (unless `-AppImageOnly` is specified) the Windows installer.

## Chạy mã nguồn trên Windows

1. Cài JDK 21 trở lên, Maven 3.9 trở lên và MySQL 8.0.16 trở lên. Kiểm tra `java -version` và `mvn -version` trong terminal. Trình chạy cũng nhận Maven qua `MAVEN_HOME` hoặc bản đi kèm NetBeans trong Program Files.
2. Khởi động MySQL. Nhập [`environment/01_schema_nkp_db.sql`](environment/01_schema_nkp_db.sql) để tạo database `nkp_db` và các bảng. Chọn database vừa tạo rồi nhập [`environment/02_seed_nkp_db.sql`](environment/02_seed_nkp_db.sql) để nạp dữ liệu mẫu và tài khoản `admin_demo`. Có thể dùng MySQL Workbench hoặc phpMyAdmin.
3. Mở PowerShell ở thư mục gốc dự án và chạy `.\environment\run.bat`. Khi được hỏi, nhập thông tin kết nối MySQL và đặt mật khẩu ban đầu cho `admin_demo`. Script gợi ý máy chủ `127.0.0.1`, cổng `3306`, database `nkp_db` và tài khoản MySQL `root`.
4. Đăng nhập bằng `admin_demo` và mật khẩu vừa đặt. Để thử vai trò nhân viên, mở **Nhân viên & tài khoản (UC-01)** và tạo tài khoản `STAFF`.

Script lưu cấu hình trên máy vào `environment/.env`. Git bỏ qua file này. Chạy `.\environment\run.bat /setup` để đổi cấu hình.

Để tạo database thử riêng, đổi tên `nkp_db` trong hai câu lệnh `CREATE DATABASE` và `USE` của bản sao file schema. Sau khi tạo, chọn database thử trước khi nhập file dữ liệu mẫu. Dùng cùng tên database khi chạy `.\environment\run.bat /setup`.

## Chạy trực tiếp bằng Maven

Đặt các biến môi trường sau trong phiên terminal hoặc cấu hình chạy của IDE rồi chạy `mvn clean javafx:run` tại thư mục gốc dự án. Maven xóa đầu ra build cũ trong `target`, biên dịch lại và khởi động ứng dụng.

| Biến môi trường | Giá trị |
| --- | --- |
| `PHARMACY_DB_HOST` | Máy chủ MySQL, mặc định `127.0.0.1` |
| `PHARMACY_DB_PORT` | Cổng MySQL, mặc định `3306` |
| `PHARMACY_DB_NAME` | Tên database, mặc định `nkp_db` |
| `PHARMACY_DB_USER` | Tài khoản MySQL, mặc định `root` |
| `PHARMACY_DB_PASSWORD` | Mật khẩu MySQL, mặc định để trống |
| `PHARMACY_SAMPLE_ADMIN_PASSWORD` | Mật khẩu tự chọn cho lần đầu khởi tạo `admin_demo` |

## Quan hệ trong database

`employees` lưu hồ sơ nhân viên và thông tin tài khoản trên cùng một dòng. `schedule_assignments` lưu cả phân ca và dữ liệu chấm công. Cờ `has_attendance` phân biệt ca chưa có bản ghi với ca có ghi nhận vắng mặt.

Mỗi khóa ngoại trong schema là một liên kết 1–n. Các cặp như nhà cung cấp và sản phẩm, hóa đơn và sản phẩm, hoặc nhân viên và lịch làm được nối lần lượt qua `supplier_products`, `sale_items` và `schedule_assignments`.

## Kiểm thử

Chạy `mvn test`. Có thể bật thêm các ca kiểm thử bằng biến môi trường sau, với giá trị `true`.

- `PHARMACY_DB_INTEGRATION_TEST` kiểm tra schema MySQL đã cấu hình.
- `PHARMACY_DB_WRITE_INTEGRATION_TEST` bật kiểm thử ghi. Tài khoản MySQL cần quyền tạo và xóa database thử, cùng quyền tạo trigger trong database thử.
- `PHARMACY_UI_INTEGRATION_TEST` bật kiểm thử JavaFX trên máy có giao diện đồ họa.
