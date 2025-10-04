package firstjava;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ATMGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private Map<Integer, ATM> users = new HashMap<>();
    private ATM currentUser;

    private JTextField pinField, amountField;
    private JTextArea displayArea;
    private JTextField activeField; // Tracks which field the keypad inputs go into

    public ATMGUI() {
        // Predefined users
        users.put(1234, new ATM(1234, 5000));
        users.put(1111, new ATM(1111, 3000));
        users.put(2222, new ATM(2222, 10000));

        setTitle("ATM Machine");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: PIN login
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(0, 51, 102));
        JLabel pinLabel = new JLabel("Enter PIN:");
        pinLabel.setForeground(Color.WHITE);
        pinLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(pinLabel);
        pinField = new JTextField(10);
        topPanel.add(pinField);
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0, 153, 76));
        loginBtn.setForeground(Color.WHITE);
        topPanel.add(loginBtn);
        add(topPanel, BorderLayout.NORTH);

        // Track active field
        activeField = pinField; // default
        pinField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                activeField = pinField;
            }
        });
        amountField = new JTextField(10); // will be added later
        amountField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                activeField = amountField;
            }
        });

        // Center Panel: Display area
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        displayArea.setBackground(new Color(230, 230, 250));
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // Right Panel: Numeric Keypad
        JPanel keypadPanel = new JPanel(new GridLayout(4, 3, 5, 5));
        for (int i = 1; i <= 9; i++) {
            int num = i;
            JButton btn = new JButton(String.valueOf(i));
            btn.addActionListener(e -> appendToField(num));
            keypadPanel.add(btn);
        }
        JButton zeroBtn = new JButton("0");
        zeroBtn.addActionListener(e -> appendToField(0));
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> {
            if (activeField != null) {
                activeField.setText("");
            } else {
                pinField.setText("");
                amountField.setText("");
            }
        });
        JButton emptyBtn = new JButton();
        emptyBtn.setEnabled(false);
        keypadPanel.add(clearBtn);
        keypadPanel.add(zeroBtn);
        keypadPanel.add(emptyBtn);
        add(keypadPanel, BorderLayout.EAST);

        // Bottom Panel: Amount and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        JPanel amountPanel = new JPanel();
        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        amountPanel.add(amountLabel);
        amountPanel.add(amountField);
        bottomPanel.add(amountPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        JButton balanceBtn = new JButton("Check Balance");
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        JButton historyBtn = new JButton("Mini Statement");
        JButton exitBtn = new JButton("Exit");

        // Button colors
        balanceBtn.setBackground(new Color(0, 102, 204));
        balanceBtn.setForeground(Color.WHITE);
        depositBtn.setBackground(new Color(0, 153, 76));
        depositBtn.setForeground(Color.WHITE);
        withdrawBtn.setBackground(new Color(204, 0, 0));
        withdrawBtn.setForeground(Color.WHITE);
        historyBtn.setBackground(new Color(102, 51, 153));
        historyBtn.setForeground(Color.WHITE);
        exitBtn.setBackground(new Color(128, 128, 128));
        exitBtn.setForeground(Color.WHITE);

        buttonPanel.add(balanceBtn);
        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(historyBtn);
        buttonPanel.add(exitBtn);

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Action Listeners
        loginBtn.addActionListener(e -> {
            try {
                int pin = Integer.parseInt(pinField.getText());
                currentUser = users.get(pin);
                if (currentUser != null && currentUser.validatePin(pin)) {
                    displayArea.setText("Login Successful!\nWelcome User: " + pin);
                } else {
                    displayArea.setText("Invalid PIN!");
                }
            } catch (NumberFormatException ex) {
                displayArea.setText("Please enter a valid numeric PIN.");
            }
        });

        balanceBtn.addActionListener(e -> {
            if (currentUser != null)
                displayArea.setText("Your Balance: ₹" + currentUser.checkBalance());
            else
                displayArea.setText("Please login first.");
        });

        depositBtn.addActionListener(e -> handleTransaction("deposit"));
        withdrawBtn.addActionListener(e -> handleTransaction("withdraw"));
        historyBtn.addActionListener(e -> {
            if (currentUser != null)
                displayArea.setText(currentUser.getTransactions());
            else
                displayArea.setText("Please login first.");
        });

        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    // Append number to active field
    private void appendToField(int number) {
        if (activeField != null) {
            activeField.setText(activeField.getText() + number);
        }
    }

    private void handleTransaction(String type) {
        if (currentUser == null) {
            displayArea.setText("Please login first.");
            return;
        }
        try {
            double amount = Double.parseDouble(amountField.getText());
            if (type.equals("deposit")) {
                currentUser.deposit(amount);
                displayArea.setText("Deposited ₹" + amount + "\nBalance: ₹" + currentUser.checkBalance());
            } else if (type.equals("withdraw")) {
                if (amount <= currentUser.checkBalance()) {
                    currentUser.withdraw(amount);
                    displayArea.setText("Withdrawn ₹" + amount + "\nBalance: ₹" + currentUser.checkBalance());
                } else {
                    displayArea.setText("Insufficient Balance!");
                }
            }
        } catch (NumberFormatException ex) {
            displayArea.setText("Please enter a valid numeric amount.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ATMGUI::new);
    }
}
