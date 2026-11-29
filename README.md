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
mysql -u root -p employeeData < sql/users.sql
```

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
Get-Content sql\users.sql | mysql -u root -p employeeData
Set-Content -Encoding ascii db.properties "db.url=jdbc:mysql://localhost:3306/employeeData`ndb.user=root`ndb.password=YOUR_MYSQL_PASSWORD"
javac -d bin -cp "lib\*" src\db\*.java src\model\*.java src\security\*.java src\dao\*.java src\ui\*.java src\Main.java
java -cp "bin;lib\*" ui.CreateUserTool
java -cp "bin;lib\*" Main
```

## Where to write your code

| Part | File |
|---|---|
| Search / update / delete | `src/dao/EmployeeDAOImpl.java` (methods labeled for you) |
| Add employee, salary raise | `src/dao/EmployeeDAOImpl.java` (methods labeled for you) |
| Reports | `src/dao/ReportDAOImpl.java` |
| Menu option for your feature | `src/ui/MainMenu.java`, where it says "coming soon" |

Copy the pattern in `findById` in `EmployeeDAOImpl.java`: a `PreparedStatement` with `?` placeholders, try-with-resources, and `mapEmployee(rs)` to build an `Employee`.

Please don't rename methods or change the interfaces (`EmployeeDAO`, `ReportDAO`) without telling Tarcisse, or the merge breaks.

Note: `employees.empID` is not AUTO_INCREMENT, so adding an employee has to use the highest empID + 1.
