# team3-employee-management

CSc3350 Team 3 - Employee Management System (Java + MySQL)

## Setup (Mac)

Run these in Terminal, inside the project folder. You need Java 17 or newer (`java -version`) and MySQL.

**1. Get the code**

```
git clone https://github.com/tarcisse22/team3-employee-management.git
cd team3-employee-management
```

Already cloned? Just run `git pull`.

**2. Load the shared database**

This **replaces** the tables in your `employeeData` database, so back up anything you want to keep first.

```
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS employeeData"
mysql -u root -p employeeData < sql/employeeData.sql
mysql -u root -p employeeData < sql/cities_states.sql
mysql -u root -p employeeData < sql/users.sql
```

Your logins are kept when you reload: `sql/employeeData.sql` doesn't touch the `users` table.

If it says `mysql: command not found`, use `/usr/local/mysql/bin/mysql` instead of `mysql`.

**3. Add your MySQL login**

Put your own MySQL password in. Git ignores this file, so it never gets pushed.

```
printf 'db.url=jdbc:mysql://localhost:3306/employeeData\ndb.user=root\ndb.password=YOUR_MYSQL_PASSWORD\n' > db.properties
```

**4. Compile**

```
javac -d bin -cp "lib/*" src/db/*.java src/model/*.java src/security/*.java src/dao/*.java src/ui/*.java src/Main.java
```

**5. Make yourself a login**

Use role `HR_ADMIN` to test the admin features. The password stays hidden while you type.

```
java -cp "bin:lib/*" ui.CreateUserTool
```

**6. Run the app**

```
java -cp "bin:lib/*" Main
```

## Setup (Windows, PowerShell)

Same steps, with Windows commands:

```
Get-Content sql\employeeData.sql | mysql -u root -p employeeData
Get-Content sql\cities_states.sql | mysql -u root -p employeeData
Get-Content sql\users.sql | mysql -u root -p employeeData
Set-Content -Encoding ascii db.properties "db.url=jdbc:mysql://localhost:3306/employeeData`ndb.user=root`ndb.password=YOUR_MYSQL_PASSWORD"
javac -d bin -cp "lib\*" src\db\*.java src\model\*.java src\security\*.java src\dao\*.java src\ui\*.java src\Main.java
java -cp "bin;lib\*" ui.CreateUserTool
java -cp "bin;lib\*" Main
```

## After you `git pull`

If anything in the `sql/` folder changed, reload the database (step 2), then compile again (step 4).

## What's in the app

| Feature | Who | Main files |
|---|---|---|
| Database connection, models, login (HR admin / employee) | Tarcisse | `src/db`, `src/model`, `src/security`, `src/ui/LoginScreen.java`, `src/ui/MainMenu.java` |
| Search, update, delete | Benjamin | `src/ui/SearchScreen.java`, `UpdateEmployeeScreen.java`, `DeleteEmployeeScreen.java` |
| Add employee, salary raise | Chloe | `src/ui/AddEmployeeScreen.java`, `SalaryRaiseScreen.java` |
| Reports | MaKayla | `src/dao/ReportDAOImpl.java`, `src/ui/ReportMenu.java` |

All database code goes through the `EmployeeDAO`, `ReportDAO` and `UserDAO` interfaces in `src/dao`. Please don't rename methods or change those interfaces without telling Tarcisse.

Notes:
- `employees.empID` is not AUTO_INCREMENT, so adding an employee uses the highest empID + 1.
- Deleting an employee moves their pay records to `deleted_payroll` (kept for audits) and removes their address, demographics, job title, division and login.
