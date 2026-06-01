# Java Swing ATM Simulation

**Developed by Arda Yalın Uçar**

This is a graphical user interface (GUI) based ATM simulation project developed using Java Swing.

## 🚀 Features
- **User Authentication:** Secure registration and login screens.
- **SHA-256 Security:** User PINs are cryptographically hashed before being stored. No plain text passwords.
- **Data Persistence:** User data and balances are permanently saved to a local `users.dat` file using Java Serialization.
- **Transaction History:** Tracks and logs deposits and withdrawals with a precise date and time stamp.
- **Clean UI Navigation:** Uses `CardLayout` to switch between screens smoothly within a single frame.
- **Admin Maintenance Mode:** Includes a secure shutdown code (`30052005`) for staff simulation.

## 🛠️ Project Structure
To keep the code clean and organized, the project is divided into three classes:
- `User.java`: The data model for holding user information and transaction history.
- `DatabaseManager.java`: Handles background tasks such as file read/write operations, SHA-256 hashing, and timestamp generation.
- `Main.java`: Manages the GUI components, layouts, and button action listeners.

## 💻 How to Run
1. Open the project in any Java IDE (IntelliJ, Eclipse, NetBeans).
2. Run the `Main.java` file.
3. *Note:* If you have an older version of `users.dat` in your folder, please delete it before running to avoid version conflicts with the new SHA-256 system.