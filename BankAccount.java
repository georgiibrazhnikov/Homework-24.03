public class BankAccount {
    private String ownerName;
    private long balance;

    public BankAccount(String ownerName, long initialBalance) {
        this.ownerName = ownerName;
        // Защита от создания счета с отрицательным балансом
        this.balance = Math.max(initialBalance, 0); 
    }

    public void deposit(long amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public boolean withdraw(long amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public long getBalance() {
        return balance;
    }

    public String getOwnerName() {
        return ownerName;
    }
}