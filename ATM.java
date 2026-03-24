import java.util.Scanner;

public class ATM {
    private BankAccount account;
    private Scanner scanner;

    public ATM(BankAccount account) {
        this.account = account;
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {
        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n1. Check balance");
            System.out.println("2. Deposit money");
            System.out.println("3. Withdraw money");
            System.out.println("4. Exit");
            System.out.print("> ");

            // Проверка на то, что введено именно число, чтобы программа не падала
            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                scanner.next(); // очистка буфера
                continue;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("Your balance: " + account.getBalance());
                    break;
                case 2:
                    handleDeposit();
                    break;
                case 3:
                    handleWithdraw();
                    break;
                case 4:
                    isRunning = false;
                    System.out.println("Exiting the system. Goodbye, " + account.getOwnerName() + "!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1-4.");
            }
        }
    }

    private void handleDeposit() {
        System.out.println("How much money to deposit?");
        System.out.print("> ");
        long amount = scanner.nextLong();

        if (amount > 0) {
            account.deposit(amount);
            System.out.println("Successfully deposited.");
        } else {
            System.out.println("Error: Deposit amount must be greater than 0.");
        }
    }

    private void handleWithdraw() {
        System.out.println("How much money to withdraw?");
        System.out.print("> ");
        long amount = scanner.nextLong();

        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be greater than 0.");
            return;
        }

        // Пытаемся снять деньги на уровне логики (сервера)
        if (account.withdraw(amount)) {
            // Если сервер одобрил (денег хватает), банкомат "выдает" купюры
            dispenseMoney(amount);
        } else {
            System.out.println("Not enough money");
        }
    }

    // Алгоритмическая часть: жадный алгоритм разбиения на купюры
    private void dispenseMoney(long amount) {
        System.out.println("Dispensing money:");
        long remainingAmount = amount;

        for (Denomination note : Denomination.values()) {
            int noteValue = note.getValue();
            
            if (remainingAmount >= noteValue) {
                long count = remainingAmount / noteValue;
                System.out.println(noteValue + " x " + count);
                remainingAmount %= noteValue; // остаток от деления
            }
        }
    }
}