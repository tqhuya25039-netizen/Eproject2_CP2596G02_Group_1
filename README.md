# Ninh Kieu Pharma

A JavaFX pharmacy management application that uses MySQL to store staff, product, inventory, and sales data.

## Install on Windows x64

1. Run `NinhKieuPharma-Setup-1.0.2-x64.exe`, then open **NinhKieuPharma** from the Start menu or desktop shortcut. The installer includes Java and JavaFX. The application requires access to a MySQL 8.0.16 or later server.
2. On first launch, enter the MySQL host, port, username, and password. Select **Test Connection** to verify the connection and list the databases available to your MySQL account.
3. Select **Use an existing database** to sign in with an existing application account. Select **Create a new database** to create the schema and initial administrator account. **Load sample data** is optional and disabled by default.

The application saves settings per Windows account and protects the MySQL password with Windows DPAPI. To change the connection, open **Ninh Kieu Pharma - Database Setup** from the Start menu. Creating a database requires a MySQL account with permission to create databases and tables.

### Rebuild the installer

On Windows x64, run `.\environment\build-windows.ps1` in PowerShell with JDK 21 or later and Maven. A full installer build also requires WiX; with JDK 21 or 22, use WiX 3 and pass its directory with `-WixBin`. Use `-AppImageOnly` to build only the standalone application directory. Output goes to a versioned package folder under `build/`, containing the runnable app image, a copy of this guide, and (unless `-AppImageOnly` is specified) the Windows installer.

## Run from source on Windows

1. Install JDK 21 or later, Maven 3.9 or later, and MySQL 8.0.16 or later. Check `java -version` and `mvn -version` in a terminal. The launcher can also find Maven through `MAVEN_HOME` or a NetBeans installation under Program Files.
2. Start MySQL. Import [`environment/01_nkp_db.sql`](environment/01_nkp_db.sql) to create the `nkp_db` database, its tables, and sample data. The file keeps the schema and sample data in separate marked sections so the application can still offer sample data as an optional choice.

For an existing database created before barcode was removed from products, select that database and run only the `LEGACY_BARCODE_MIGRATION` section in [`environment/01_nkp_db.sql`](environment/01_nkp_db.sql) once. Do not import the full file into an existing database; the migration permanently removes the old barcode column and its stored values.
3. Open PowerShell in the project root and run `.\environment\run.bat`. When prompted, enter the MySQL connection settings and set an initial password for `admin_demo`. The script suggests host `127.0.0.1`, port `3306`, database `nkp_db`, and MySQL user `root`.
4. Sign in as `admin_demo` with the password you just set. To try the staff role, open **Employees & Accounts (UC-01)** and create a `STAFF` account.

The script saves local settings to `environment/.env`, which Git ignores. Run `.\environment\run.bat /setup` to change the settings.

To create a separate test database, change `nkp_db` in the `CREATE DATABASE` and `USE` statements in a copy of the schema file. After creating the database, select it before importing the sample data. Use the same database name when running `.\environment\run.bat /setup`.

## Run directly with Maven

Set the following environment variables in your terminal session or IDE run configuration, then run `mvn clean javafx:run` from the project root. Maven deletes old build output under `target`, recompiles the application, and starts it.

| Environment variable | Description |
| --- | --- |
| `PHARMACY_DB_HOST` | MySQL host; defaults to `127.0.0.1` |
| `PHARMACY_DB_PORT` | MySQL port; defaults to `3306` |
| `PHARMACY_DB_NAME` | Database name; defaults to `nkp_db` |
| `PHARMACY_DB_USER` | MySQL username; defaults to `root` |
| `PHARMACY_DB_PASSWORD` | MySQL password; defaults to empty |
| `PHARMACY_SAMPLE_ADMIN_PASSWORD` | Password to set when initializing `admin_demo` for the first time |

## Database relationships

`employees` stores staff profiles and account information in the same row. `schedule_assignments` stores both shift assignments and attendance records. The `has_attendance` flag distinguishes a shift without an attendance record from one with an absence record.

Each foreign key in the schema represents a one-to-many relationship. Many-to-many relationships, such as suppliers and products, invoices and products, or employees and work schedules, are joined through `supplier_products`, `sale_items`, and `schedule_assignments`, respectively.

Product maintenance allows categories and suppliers to be shared by multiple products. A product name can be reused with a different supplier, but not for the same supplier; this comparison ignores case and Vietnamese diacritics. New products must use an active category and at least one active supplier, and suppliers must have a phone number or email address. Supplier purchase prices are not entered through product maintenance; new product-supplier links are stored with a purchase price of 0, while existing prices are retained when their links are kept. The selling price is entered as a positive numeric USD amount and stored in VND. Dosage form and unit offer common dropdown choices while allowing custom entries. Prescription requirement and product status each use a mutually exclusive radio-button pair. Existing products can retain links to categories or suppliers that have since been deactivated. Active ingredients are managed with the product and are used by the sales allergy warning.

## Tests

Run `mvn test`. You can enable additional tests by setting the following environment variables to `true`.

- `PHARMACY_DB_INTEGRATION_TEST` runs integration tests against the configured MySQL schema.
- `PHARMACY_DB_WRITE_INTEGRATION_TEST` enables database write tests. The MySQL account needs permission to create and drop test databases and create triggers in the test database.
- `PHARMACY_UI_INTEGRATION_TEST` enables JavaFX integration tests on a machine with a graphical desktop.
