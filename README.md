# Online Milk Collection Dairy Manager

A simple academic project built with **JSP + Servlet + JDBC + MySQL**.

---

## What's inside

- **Admin**: Login, Add Farmer, Add Buyer, Manage Rate Master, Daily Milk Entry (search farmer by ID → auto-fill name → enter fat/SNF/qty → auto rate lookup → save), Daily Milk Sale Entry, Seller Bill, Buyer Bill, Reports
- **Farmer**: Login, View Sell Details, View Bills
- **Buyer**: Login, View Buy Details, View Bills

All Java code uses plain JDBC with `PreparedStatement` (no frameworks), and all JSPs use simple scriptlets so it's easy to read and explain in a viva.

---

## Step 1 — Set up MySQL

1. Open MySQL Workbench (or your MySQL command line).
2. Run the script at `database/schema.sql`. This will:
   - Create the `dairy_db` database
   - Create all tables
   - Insert a default admin login: **username: `admin`, password: `admin123`**
   - Insert a few sample rate slabs so you can test milk entry right away

---

## Step 2 — Download the MySQL JDBC Driver (required — not included in this zip)

Because of licensing, the MySQL Connector/J jar isn't bundled in this project. You need to add it yourself:

1. Download **mysql-connector-j** (a `.jar` file, e.g. `mysql-connector-j-8.x.x.jar`) from the official MySQL site:
   `https://dev.mysql.com/downloads/connector/j/`
2. Copy the downloaded `.jar` file into:
   `DairyManager/WebContent/WEB-INF/lib/`
3. In Eclipse, right-click the project → **Refresh** so it picks up the new jar.

*(This `lib` folder is already referenced on the project's build path, so once the jar is placed there, Eclipse will pick it up automatically.)*

---

## Step 3 — Import into Eclipse

1. Open Eclipse (Java EE / Enterprise Edition).
2. **File → Import → General → Existing Projects into Workspace**
3. Browse to the extracted `DairyManager` folder → Finish.
4. Right-click the project → **Properties → Targeted Runtimes** → make sure a Tomcat runtime (v8 or v9) is selected. If you don't have Tomcat configured yet, add a new server: **Window → Preferences → Server → Runtime Environments → Add → Apache Tomcat**.

---

## Step 4 — Configure your DB credentials

Open `src/com/dairy/util/DBConnection.java` and update the username/password if your MySQL setup is different from the default (`root` / `root`):

```java
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "root";
```

---

## Step 5 — Run it

1. Right-click the project → **Run As → Run on Server** → choose your Tomcat server.
2. Once it starts, it will open `index.jsp` in a browser.
3. Login as Admin using `admin` / `admin123`, then:
   - Add a Farmer (note the generated Farmer ID, e.g. `F101`)
   - Add a Buyer (note the generated Buyer ID, e.g. `B101`)
   - Go to **Daily Milk Entry**, search the Farmer ID, fill in fat/SNF/quantity, and save — the rate and amount are calculated automatically from the Rate Master.
   - Try **Daily Milk Sale Entry** the same way with the Buyer ID.
   - Generate a **Seller Bill** or **Buyer Bill** for a date range.
   - Check the **Reports** page for totals.
4. Log out and log back in as the Farmer/Buyer (using the username/password you set while adding them) to see their own view.

---

## Project Structure

```
DairyManager/
├── src/com/dairy/
│   ├── util/DBConnection.java
│   └── servlet/  (15 servlets — login, add, rate master, milk entry, bills, reports, logout)
├── WebContent/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   └── lib/   ← put mysql-connector-j jar here
│   ├── css/style.css
│   └── *.jsp   (19 pages)
└── database/schema.sql
```

---

## Notes for viva / report

- Farmer & Buyer accounts are created by the Admin (with a username/password), so there's no separate self-registration screen — this mirrors how a real dairy collection center works.
- Farmer/Buyer Unique IDs (`F101`, `B101`, ...) are auto-generated when Admin adds them.
- The Rate Master table stores rates for **both** directions (`category = 'Farmer'` for what the dairy pays farmers, `category = 'Buyer'` for what the dairy charges customers) — this is what makes the **Total Profit** report possible.
- Session (`HttpSession`) is used for login state; every protected JSP checks `session.getAttribute("role")` at the top.
- All SQL queries use `PreparedStatement` to avoid SQL injection — a good point to mention if asked about security.
