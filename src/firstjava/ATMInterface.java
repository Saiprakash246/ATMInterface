package firstjava;

import java.util.List;
import java.util.ArrayList;

class ATM {
    private double balance;
    private int pin;
    private List<String> transactions;

    public ATM(int pin, double initialBalance) {
        this.pin = pin;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
        transactions.add("Account created with balance: ₹" + initialBalance);
    }

    public boolean validatePin(int enteredPin) {
        return this.pin == enteredPin;
    }

    public double checkBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add("Deposited: ₹" + amount + " | Balance: ₹" + balance);
        }
    }

    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            transactions.add("Withdrawn: ₹" + amount + " | Balance: ₹" + balance);
        }
    }

    public String getTransactions() {
        StringBuilder sb = new StringBuilder();
        for (String t : transactions) {
            sb.append(t).append("\n");
        }
        return sb.toString();
    }
}
