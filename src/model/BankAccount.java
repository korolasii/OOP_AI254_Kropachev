package model;

import exceptions.InvalidCustomerNameException;
import exceptions.InvalidPasswordException;
import exceptions.InvalidUserIdException;
import exceptions.NegativeBalanceException;

/**
 * Базовий клас банківського рахунку.
 */
public abstract class BankAccount {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private String customerName;
    private Long accountNumber;
    private Long userId;
    private String userPassword;
    private Double accountBalance;

    public BankAccount(String customerName, Long accountNumber, Long userId, String userPassword) {
        this.customerName = checkCustomerName(customerName);
        this.accountNumber = accountNumber;
        this.userId = checkUserId(userId);
        this.userPassword = checkPassword(userPassword);
        this.accountBalance = 0.0;
    }

    public abstract void deposit(double amount);

    public abstract void withdraw(double amount);

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = checkCustomerName(customerName);
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = checkUserId(userId);
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = checkPassword(userPassword);
    }

    public Double getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(Double accountBalance) {
        // Заперечення умови відсікає також NaN
        if (accountBalance == null || !(accountBalance >= 0)) {
            throw new NegativeBalanceException("Account balance must be 0 or greater");
        }
        this.accountBalance = accountBalance;
    }

    private static String checkCustomerName(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new InvalidCustomerNameException("Customer name cannot be empty");
        }
        return customerName;
    }

    private static Long checkUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new InvalidUserIdException("User id must be a positive integer");
        }
        return userId;
    }

    private static String checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidPasswordException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long");
        }
        if (password.chars().noneMatch(Character::isDigit)) {
            throw new InvalidPasswordException("Password must contain at least one digit");
        }
        return password;
    }
}
