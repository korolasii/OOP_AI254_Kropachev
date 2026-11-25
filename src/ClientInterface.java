import exceptions.AccountException;
import exceptions.AccountNotFoundException;
import exceptions.DuplicateUserIdException;
import exceptions.InvalidAmountException;
import exceptions.InvalidMenuOptionException;
import exceptions.InvalidUserIdException;
import exceptions.NonZeroBalanceException;
import exceptions.PasswordMismatchException;
import exceptions.WrongPasswordException;
import model.BankAccount;
import model.CheckingAccount;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ClientInterface {

    private final List<BankAccount> accounts = new ArrayList<>();

    private final Scanner scanner = new Scanner(System.in);

    private long nextAccountNumber = 1;

    private final List<String> options = List.of(
            "1 - Create account",
            "2 - Delete account",
            "3 - Make account deposit",
            "4 - Make account withdrawal",
            "5 - Print account info",
            "6 - Exit"
    );

    public void start() {
        while (true) {
            printMainMenu();

            try {
                switch (readMenuOption()) {
                    case 1:
                        addNewAccount();
                        break;
                    case 2:
                        deleteAccount();
                        break;
                    case 3:
                        deposit();
                        break;
                    case 4:
                        withdraw();
                        break;
                    case 5:
                        printInfo();
                        break;
                    case 6:
                        return;
                    default:
                        throw new InvalidMenuOptionException("Please enter a valid choice (1 thru 6)");
                }
            } catch (AccountException | InvalidMenuOptionException e) {
                // Після повідомлення про помилку повертаємося в головне меню
                System.err.println("\nError: " + e.getMessage());
            } catch (NoSuchElementException e) {
                // Потік вводу закрито (Ctrl+D / Ctrl+Z)
                System.err.println("\nInput stream is closed, exiting...");
                return;
            }
        }
    }

    private void printMainMenu() {
        printHeader("Banking system: ");
        options.forEach(System.out::println);
        System.out.println();
    }

    private void addNewAccount() {
        printHeader("Creating new account: ");

        String name = readLine(">>> Enter customer name: ").trim();
        Long userId = readUserId();
        String password = readLine(">>> Enter user password: ");
        String confirmPassword = readLine(">>> Confirm password: ");

        if (findAccount(userId) != null) {
            throw new DuplicateUserIdException("Account with user id " + userId + " already exists");
        }
        if (!password.equals(confirmPassword)) {
            throw new PasswordMismatchException("Password and confirmation do not match");
        }

        // Ім'я, userId та пароль перевіряються в конструкторі рахунку
        accounts.add(new CheckingAccount(name, nextAccountNumber, userId, password));
        nextAccountNumber++;

        System.out.println("\nAccount has been successfully created");
    }

    private void deleteAccount() {
        printHeader("Deleting account: ");

        BankAccount account = readAccount();

        if (account.getAccountBalance() != 0) {
            throw new NonZeroBalanceException(String.format(Locale.US,
                    "Cannot delete account with non-zero balance (%.2f)", account.getAccountBalance()));
        }
        accounts.remove(account);

        System.out.println("\nAccount has been successfully deleted");
    }

    private void deposit() {
        printHeader("Making a deposit: ");

        BankAccount account = readAccount();
        account.deposit(readAmount());

        printSuccess("Deposit", account);
    }

    private void withdraw() {
        printHeader("Making a withdrawal: ");

        BankAccount account = readAccount();
        account.withdraw(readAmount());

        printSuccess("Withdrawal", account);
    }

    private void printInfo() {
        printHeader("Printing account info: ");

        BankAccount account = readAccount();

        System.out.println("\nAccount info: ");
        System.out.println(" - account number: " + account.getAccountNumber());
        System.out.println(" - customer name: " + account.getCustomerName());
        System.out.printf(Locale.US, " - account balance: %.2f%n", account.getAccountBalance());

        if (account instanceof CheckingAccount) {
            System.out.println(" - account type: Checking");
            System.out.printf(Locale.US, " - account daily withdrawal limit: %.2f%n",
                    ((CheckingAccount) account).getDailyWithdrawalLimit());
        }

        readLine("\nPress Enter to return to main menu...");
    }

    private void printHeader(String title) {
        System.out.println("\n****************");
        System.out.println(title);
        System.out.println("****************");
    }

    private void printSuccess(String operation, BankAccount account) {
        System.out.printf(Locale.US, "%n%s has been successfully completed, account balance: %.2f%n",
                operation, account.getAccountBalance());
    }

    /*
     * Читаємо рядок цілком: scanner.next() розбив би ім'я "Ivan Petrenko" на два
     * токени, і прізвище потрапило б у поле userId
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readMenuOption() {
        String option = readLine(">>> Choose your option: ").trim();
        try {
            return Integer.parseInt(option);
        } catch (NumberFormatException e) {
            throw new InvalidMenuOptionException("Please enter a valid choice (1 thru 6)");
        }
    }

    private Long readUserId() {
        String userId = readLine(">>> Enter user id: ").trim();
        try {
            return Long.valueOf(userId);
        } catch (NumberFormatException e) {
            throw new InvalidUserIdException("User id must be a positive integer");
        }
    }

    private double readAmount() {
        String amount = readLine(">>> Enter amount: ").trim();
        try {
            return Double.parseDouble(amount);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Amount must be a number greater than 0");
        }
    }

    /**
     * Зчитує userId та пароль і повертає відповідний рахунок.
     */
    private BankAccount readAccount() {
        Long userId = readUserId();
        String password = readLine(">>> Enter user password: ");

        BankAccount account = findAccount(userId);
        if (account == null) {
            throw new AccountNotFoundException("Account with user id " + userId + " is not found");
        }
        if (!account.getUserPassword().equals(password)) {
            throw new WrongPasswordException("Wrong password");
        }
        return account;
    }

    private BankAccount findAccount(Long userId) {
        for (BankAccount account : accounts) {
            if (account.getUserId().equals(userId)) {
                return account;
            }
        }
        return null;
    }
}
