# HemoTrack
**Blood Bank Inventory and Donation Management System**  
*Tracking Donations. Managing Blood. Supporting Life.*

## How to Run in Visual Studio Code
1. Open the `HemoTrack` folder in **Visual Studio Code**.
2. Open the integrated terminal (`Ctrl + ~`).
3. Compile all Java sources:
   ```bash
   mkdir -p out
   javac -d out src/com/hemotrack/model/*.java src/com/hemotrack/storage/*.java src/com/hemotrack/service/*.java src/com/hemotrack/reports/*.java src/com/hemotrack/gui/*.java src/com/hemotrack/main/*.java
   ```
   *(Windows PowerShell: `mkdir out -Force` before the `javac` command.)*
4. Run the desktop application:
   ```bash
   java -cp out com.hemotrack.main.Main
   ```
5. Run the automated verification test suite:
   ```bash
   java -cp out com.hemotrack.main.HemoTrackTestSuite
   ```

## Demonstration Login Accounts
- **Admin:** `admin` / `admin123`
- **Staff:** `staff` / `staff123`

## Safety & Scope Notice
HemoTrack is an academic administrative prototype. It does not determine donor eligibility, transfusion compatibility, or authorize clinical blood release.
