import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Main {
    private static ArrayList<User> userList = new ArrayList<>();
    private static User authenticatedUser = null;

    private static JFrame frame;
    private static JPanel mainPanel;
    private static CardLayout cardLayout;
    private static JLabel welcomeTitleLabel;

    public static void main(String[] args) {
        userList = DatabaseManager.loadUsersFromFile();

        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }

    private static void createAndShowGUI() {
        frame = new JFrame("ATM System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 400);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createMainMenuPanel(), "MainMenu");
        mainPanel.add(createLoginPanel(), "Login");
        mainPanel.add(createRegisterPanel(), "Register");
        mainPanel.add(createTransactionPanel(), "Transaction");

        cardLayout.show(mainPanel, "MainMenu");

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private static JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel title = new JLabel("WELCOME TO THE ATM SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JButton loginBtn = new JButton("1 - Login");
        JButton registerBtn = new JButton("2 - Register (Open Account)");
        JButton shutdownBtn = new JButton("3 - Shutdown ATM");

        loginBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));
        registerBtn.addActionListener(e -> cardLayout.show(mainPanel, "Register"));

        shutdownBtn.addActionListener(e -> {
            String code = JOptionPane.showInputDialog(frame, "Enter Staff Maintenance Code:", "Authorization Required", JOptionPane.WARNING_MESSAGE);
            if (code != null) {
                if (code.equals("30052005")) {
                    JOptionPane.showMessageDialog(frame, "Authorized Access. Shutting down the system safely...");
                    System.exit(0);
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Unauthorized Access!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panel.add(title); panel.add(loginBtn); panel.add(registerBtn); panel.add(shutdownBtn);
        return panel;
    }

    private static JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel pinLabel = new JLabel("PIN:");
        JPasswordField pinField = new JPasswordField();

        JCheckBox showPinCheck = new JCheckBox("Show PIN");
        showPinCheck.addActionListener(e -> {
            if (showPinCheck.isSelected()) pinField.setEchoChar((char) 0);
            else pinField.setEchoChar('•');
        });

        JButton backBtn = new JButton("Back");
        JButton submitBtn = new JButton("Login");

        backBtn.addActionListener(e -> {
            userField.setText(""); pinField.setText("");
            showPinCheck.setSelected(false); pinField.setEchoChar('•');
            cardLayout.show(mainPanel, "MainMenu");
        });

        submitBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String pinStr = new String(pinField.getPassword());

            if (pinStr.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "❌ PIN cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String hashedInputPin = DatabaseManager.hashPassword(pinStr);

            for (User u : userList) {
                if (u.getUsername().equalsIgnoreCase(username) && u.getPin().equals(hashedInputPin)) {
                    authenticatedUser = u;
                    break;
                }
            }

            if (authenticatedUser != null) {
                userField.setText(""); pinField.setText("");
                showPinCheck.setSelected(false); pinField.setEchoChar('•');
                welcomeTitleLabel.setText("Welcome, " + authenticatedUser.getUsername());
                cardLayout.show(mainPanel, "Transaction");
            } else {
                JOptionPane.showMessageDialog(frame, "❌ Invalid username or PIN!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(userLabel); panel.add(userField); panel.add(pinLabel); panel.add(pinField);
        panel.add(new JLabel()); panel.add(showPinCheck); panel.add(backBtn); panel.add(submitBtn);
        return panel;
    }

    private static JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel userLabel = new JLabel("New Username:");
        JTextField userField = new JTextField();
        JLabel pinLabel = new JLabel("New PIN (Numbers only):");
        JPasswordField pinField = new JPasswordField();

        JButton backBtn = new JButton("Back");
        JButton submitBtn = new JButton("Register");

        backBtn.addActionListener(e -> {
            userField.setText(""); pinField.setText("");
            cardLayout.show(mainPanel, "MainMenu");
        });

        submitBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String pinStr = new String(pinField.getPassword()).trim();

            if (username.isEmpty() || !username.matches("[a-zA-Z]+")) {
                JOptionPane.showMessageDialog(frame, "❌ Username must contain letters only!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (User u : userList) {
                if (u.getUsername().equalsIgnoreCase(username)) {
                    JOptionPane.showMessageDialog(frame, "❌ This username is already taken!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            try {
                Integer.parseInt(pinStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "❌ PIN must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String hashedPin = DatabaseManager.hashPassword(pinStr);
            User newUser = new User(username, hashedPin, 0.0);
            newUser.addTransaction(DatabaseManager.getTimestamp() + " - Account Created.");

            userList.add(newUser);
            DatabaseManager.saveUsersToFile(userList);

            JOptionPane.showMessageDialog(frame, "✨ Account successfully created!", "Success", JOptionPane.INFORMATION_MESSAGE);
            userField.setText(""); pinField.setText("");
            cardLayout.show(mainPanel, "MainMenu");
        });

        panel.add(userLabel); panel.add(userField); panel.add(pinLabel); panel.add(pinField);
        panel.add(backBtn); panel.add(submitBtn);
        return panel;
    }

    private static JPanel createTransactionPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        welcomeTitleLabel = new JLabel("Transaction Menu", SwingConstants.CENTER);
        welcomeTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JButton balanceBtn = new JButton("1 - Check Balance");
        JButton depositBtn = new JButton("2 - Deposit Money");
        JButton withdrawBtn = new JButton("3 - Withdraw Money");
        JButton historyBtn = new JButton("4 - View History");
        JButton exitBtn = new JButton("5 - Return Card (Exit)");

        balanceBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "Current Balance: $" + authenticatedUser.getBalance(), "Balance", JOptionPane.INFORMATION_MESSAGE);
        });

        depositBtn.addActionListener(e -> {
            String amountStr = JOptionPane.showInputDialog(frame, "Enter amount to deposit:");
            if (amountStr != null) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (amount > 0) {
                        authenticatedUser.setBalance(authenticatedUser.getBalance() + amount);
                        authenticatedUser.addTransaction(DatabaseManager.getTimestamp() + " - Deposited: $" + amount);
                        DatabaseManager.saveUsersToFile(userList);
                        JOptionPane.showMessageDialog(frame, "$" + amount + " successfully deposited.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(frame, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        withdrawBtn.addActionListener(e -> {
            String amountStr = JOptionPane.showInputDialog(frame, "Enter amount to withdraw:");
            if (amountStr != null) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (amount > authenticatedUser.getBalance()) {
                        JOptionPane.showMessageDialog(frame, "❌ Insufficient balance!", "Error", JOptionPane.ERROR_MESSAGE);
                    } else if (amount <= 0) {
                        JOptionPane.showMessageDialog(frame, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        authenticatedUser.setBalance(authenticatedUser.getBalance() - amount);
                        authenticatedUser.addTransaction(DatabaseManager.getTimestamp() + " - Withdrew: $" + amount);
                        DatabaseManager.saveUsersToFile(userList);
                        JOptionPane.showMessageDialog(frame, "$" + amount + " successfully withdrawn.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        historyBtn.addActionListener(e -> {
            ArrayList<String> history = authenticatedUser.getTransactionHistory();
            if (history.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No transaction history found.", "History", JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder sb = new StringBuilder();
                for (String log : history) sb.append(log).append("\n");
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(300, 200));
                JOptionPane.showMessageDialog(frame, scrollPane, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        exitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "💳 Returning your card. Have a great day!", "Goodbye", JOptionPane.INFORMATION_MESSAGE);
            authenticatedUser = null;
            cardLayout.show(mainPanel, "MainMenu");
        });

        panel.add(welcomeTitleLabel); panel.add(balanceBtn); panel.add(depositBtn); panel.add(withdrawBtn); panel.add(historyBtn); panel.add(exitBtn);
        return panel;
    }
}