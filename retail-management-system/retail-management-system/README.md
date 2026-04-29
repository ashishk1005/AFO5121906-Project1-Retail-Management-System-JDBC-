# Multi-Branch Retail Management System (Java + JDBC)

A console-based multi-branch retail management system built in **Core Java + JDBC**, demonstrating:

- **JDBC PreparedStatements** (SQL-injection safe everywhere)
- **Transaction management** with `commit` / `rollback` for sales and stock transfers
- **Batch processing** for bulk restock
- **Concurrency control** via `SELECT … FOR UPDATE` row locking on inventory
- **Database indexing** on hot columns
- **Role-based access control** (Admin / Manager / Staff)

---

## 1. Project Structure

```
retail-management-system/
├── sql/
│   └── schema.sql                  -- DB schema + seed data (MySQL)
├── src/main/java/com/retail/
│   ├── Main.java                   -- entry point + login loop
│   ├── db/DBConnection.java        -- JDBC connection factory
│   ├── model/                      -- POJOs (Branch, Product, Sale, ...)
│   ├── dao/                        -- DAOs (BranchDAO, SaleDAO, ...)
│   ├── service/AuthService.java    -- session / current user
│   ├── ui/                         -- AdminMenu, ManagerMenu, StaffMenu, SalesUI
│   └── util/ConsoleIO.java         -- input helpers
├── src/main/resources/
│   └── db.properties               -- JDBC URL, user, password
├── lib/                            -- drop the JDBC driver jar here
├── build.sh / build.bat            -- compile + run (no Maven needed)
└── pom.xml                         -- optional Maven build
```

---

## 2. Setup

### 2.1 Install database & load schema

**MySQL** (default):

```bash
mysql -u root -p < sql/schema.sql
```

This creates the database `retail_db`, all tables, indexes, and a small set of seed data (3 branches, 6 products, sample inventory, and 4 users).

**PostgreSQL:** the schema is mostly compatible. Replace the `ON DUPLICATE KEY UPDATE` upsert in `InventoryDAO.upsertStock()` with `ON CONFLICT … DO UPDATE`, change the `ENUM` to a check-constraint, and remove the `STORED` generated column or replace with a trigger.

### 2.2 Configure connection

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/retail_db?useSSL=false&serverTimezone=UTC
db.user=root
db.password=YOUR_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### 2.3 Add the JDBC driver

Download the driver jar and put it in `lib/`:

- MySQL → `mysql-connector-j-8.4.0.jar` ([download](https://dev.mysql.com/downloads/connector/j/))
- PostgreSQL → `postgresql-42.7.4.jar` ([download](https://jdbc.postgresql.org/download/))

---

## 3. Build & Run

### Option A — plain `javac` (no build tool)

Linux / macOS:

```bash
chmod +x build.sh
./build.sh
```

Windows:

```bat
build.bat
```

### Option B — Maven

```bash
mvn clean package
java -cp "target/retail-management-1.0.0.jar:lib/*" com.retail.Main
```

---

## 4. Default Credentials (from seed)

| Username   | Password    | Role    | Branch     |
| ---------- | ----------- | ------- | ---------- |
| admin      | admin123    | ADMIN   | (all)      |
| mgr_blr    | manager123  | MANAGER | Downtown   |
| mgr_mum    | manager123  | MANAGER | Westside   |
| staff_blr  | staff123    | STAFF   | Downtown   |

> Passwords are stored in plaintext for demo purposes only. In production, hash them (BCrypt / Argon2) and never store the plaintext.

---

## 5. Feature Tour

### Admin
- Add / update / delete branches
- Manage products and pricing
- View inventory across **all** branches
- Bulk restock (JDBC **batch** of inserts/updates inside one transaction)
- Manage users and roles
- Reports: branch-wise sales, top-selling products, low-stock alerts, employee directory

### Manager (scoped to own branch)
- View branch inventory
- Restock a single product
- **Transfer stock** to another branch (atomic, locked, rollback-safe)
- Create new sales (billing)
- Manage employees in branch
- Today's revenue

### Staff (cashier)
- Create new sales
- View branch inventory

---

## 6. Where the “advanced concepts” live

| Concept                         | File / Method                                                |
| ------------------------------- | ------------------------------------------------------------ |
| Transactions (commit/rollback)  | `SaleDAO.createSale`, `TransferDAO.transfer`                 |
| Row-level locking (concurrency) | `InventoryDAO.lockAndGetStock` (uses `SELECT … FOR UPDATE`)  |
| Batch processing                | `InventoryDAO.bulkRestock`, `SaleDAO.createSale` (line items)|
| Prepared statements             | every DAO method                                             |
| Indexes                         | `sql/schema.sql` (`idx_*`)                                   |
| Role-based UI                   | `Main.java` switch + `Admin/Manager/StaffMenu`               |
| Aggregated reports              | `ReportDAO.branchWiseSales / topSellingProducts / lowStock`  |

---

## 7. Sample Session

```
======================================================
   Multi-Branch Retail Management System  (JDBC)
======================================================
------------------------------------------------------------
  LOGIN
------------------------------------------------------------
Username (or 'exit'): staff_blr
Password: staff123
Welcome, Bengaluru Cashier (STAFF)
------------------------------------------------------------
  STAFF MENU  (Branch #1)
------------------------------------------------------------
1) New sale / billing
2) View branch inventory
0) Logout
> 1
------------------------------------------------------------
  NEW SALE  (Branch #1)
------------------------------------------------------------
Add line (productId qty), 'list' to view products, 'done' to checkout: 1 2
  + 2x Basmati Rice 5kg @ ₹699.00   (running total ₹1398.00)
Add line ...: 5 1
  + 1x Bluetooth Earbuds @ ₹1499.00   (running total ₹2897.00)
Add line ...: done

=================== RECEIPT ===================
Sale #1  (Branch 1)
  Basmati Rice 5kg          2 x ₹699.00   = ₹1398.00
  Bluetooth Earbuds         1 x ₹1499.00  = ₹1499.00
-----------------------------------------------
TOTAL: ₹2897.00
===============================================
```

---

## 8. Notes

- Entire codebase compiles with **JDK 17** or newer (uses text blocks and records).
- No external dependencies besides the JDBC driver — everything else is plain Core Java.
- Designed to be a learning reference: the DAOs are explicit so each JDBC call is visible, rather than hidden behind an ORM.
