public class Main {
    public static void main(String[] args) {
        // Инициализация BankAccount с некой суммой (например, 1000)
        BankAccount myAccount = new BankAccount("Ivan Ivanov", 1000);

        // Инициализация ATM
        ATM atm = new ATM(myAccount);

        // Запуск программы
        atm.showMenu();
    }
}