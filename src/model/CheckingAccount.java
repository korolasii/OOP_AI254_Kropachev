package model;

import exceptions.DailyLimitExceededException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidAmountException;
import exceptions.InvalidWithdrawalLimitException;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Банківський рахунок з денним лімітом на зняття коштів.
 */
public class CheckingAccount extends BankAccount {

    private static final double DEFAULT_DAILY_WITHDRAWAL_LIMIT = 300;

    private double dailyWithdrawalLimit = DEFAULT_DAILY_WITHDRAWAL_LIMIT;

    // Ліміт є денним, тому враховуємо всі зняття за поточну дату
    private double withdrawnToday = 0;
    private LocalDate lastWithdrawalDate;

    public CheckingAccount(String customerName, Long accountNumber, Long userId, String userPassword) {
        super(customerName, accountNumber, userId, userPassword);
    }

    public double getDailyWithdrawalLimit() {
        return dailyWithdrawalLimit;
    }

    public void setDailyWithdrawalLimit(double dailyWithdrawalLimit) {
        // Заперечення умови відсікає також NaN
        if (!(dailyWithdrawalLimit >= 0)) {
            throw new InvalidWithdrawalLimitException("Daily withdrawal limit must be 0 or greater");
        }
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    @Override
    public void deposit(double amount) {
        checkAmount(amount);
        setAccountBalance(roundToCents(getAccountBalance() + amount));
    }

    @Override
    public void withdraw(double amount) {
        checkAmount(amount);

        LocalDate today = LocalDate.now();
        double alreadyWithdrawn = today.equals(lastWithdrawalDate) ? withdrawnToday : 0;
        double newWithdrawn = roundToCents(alreadyWithdrawn + amount);

        if (newWithdrawn > dailyWithdrawalLimit) {
            throw new DailyLimitExceededException(String.format(Locale.US,
                    "Daily withdrawal limit exceeded: limit is %.2f, already withdrawn today %.2f",
                    dailyWithdrawalLimit, alreadyWithdrawn));
        }
        if (amount > getAccountBalance()) {
            throw new InsufficientFundsException(String.format(Locale.US,
                    "Insufficient funds: account balance is %.2f", getAccountBalance()));
        }

        setAccountBalance(roundToCents(getAccountBalance() - amount));
        withdrawnToday = newWithdrawn;
        lastWithdrawalDate = today;
    }

    private static void checkAmount(double amount) {
        // Заперечення умови відсікає також NaN
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Amount must be a number greater than 0");
        }
        if (roundToCents(amount) != amount) {
            throw new InvalidAmountException("Amount must have at most two decimal places");
        }
    }

    // Без округлення 0.1 + 0.2 - 0.3 != 0, і такий рахунок неможливо було б видалити
    private static double roundToCents(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
