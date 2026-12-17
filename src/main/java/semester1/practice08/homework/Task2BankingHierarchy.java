package semester1.practice08.homework;

class BankAccount {
    private String iban;
    private String ownerName;
    protected double balance;

    public BankAccount(String iban, String ownerName,
                       double initialBalance) {
        this.iban = iban;
        this.ownerName = ownerName;
        this.balance = Math.max(0, initialBalance);
    }

    public String getIban() {
        return iban;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0 && Double.isFinite(amount)) {
            balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        System.out.println("Відмова у знятті коштів");
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            "Рахунок[%s | Власник: %s | Баланс: %.2f грн]",
            iban, ownerName, balance);
    }
}

class SavingsAccount extends BankAccount {
    private double interestRate;
    private double minBalance;

    public SavingsAccount(String iban, String ownerName,
                          double initialBalance,
                          double interestRate, double minBalance) {
        super(iban, ownerName, initialBalance);
        this.interestRate = interestRate;
        this.minBalance = minBalance;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && balance - amount >= minBalance) {
            return super.withdraw(amount);
        }

        System.out.println("ВІДМОВА: порушення мінімального залишку");
        return false;
    }

    public void applyInterest() {
        deposit(balance * interestRate / 100.0);
    }

    @Override
    public String toString() {
        return String.format(
            "SavingsAccount{%s, Ставка: %.1f%%, Мін.залишок: %.2f грн}",
            super.toString(), interestRate, minBalance);
    }
}

class CreditAccount extends BankAccount {
    private double creditLimit;
    private double feePercent;

    public CreditAccount(String iban, String ownerName,
                         double initialBalance,
                         double creditLimit, double feePercent) {
        super(iban, ownerName, initialBalance);
        this.creditLimit = creditLimit;
        this.feePercent = feePercent;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || !Double.isFinite(amount)) {
            return false;
        }

        if (balance >= amount) {
            return super.withdraw(amount);
        }

        double borrowed = amount - Math.max(0.0, balance);
        double fee = borrowed * feePercent / 100.0;
        double newBalance = balance - amount - fee;

        if (newBalance >= -creditLimit) {
            balance = newBalance;
            System.out.printf("Комісія: %.2f грн%n", fee);
            return true;
        }

        System.out.println("ВІДМОВА: перевищено кредитний ліміт");
        return false;
    }

    public double getCurrentDebt() {
        return balance < 0 ? Math.abs(balance) : 0.0;
    }

    @Override
    public String toString() {
        return String.format(
            "CreditAccount{%s, Ліміт: %.2f грн, Борг: %.2f грн}",
            super.toString(), creditLimit, getCurrentDebt());
    }
}

public class Task2BankingHierarchy {
    public static void main(String[] args) {
        System.out.println("=== БАНКІВСЬКА ІЄРАРХІЯ РАХУНКІВ ===");

        BankAccount account = new BankAccount(
            "UA001", "Іван Петренко", 1000);

        System.out.println("\n1. Звичайний рахунок:");
        account.deposit(500);
        account.withdraw(300);
        System.out.println(account);

        SavingsAccount savings = new SavingsAccount(
            "UA101", "Олена Коваль", 5000, 12, 1000);

        System.out.println("\n2. Ощадний рахунок:");
        System.out.println(savings);

        System.out.println("Спроба зняти 4500 грн:");
        System.out.println("Результат: " + savings.withdraw(4500));

        System.out.println("Нарахування річних відсотків:");
        savings.applyInterest();
        System.out.println(savings);

        CreditAccount credit = new CreditAccount(
            "UA202", "Максим Бондар", 2000, 10000, 2);

        System.out.println("\n3. Кредитний рахунок:");
        System.out.println(credit);

        System.out.println("Покупка на 5000 грн:");
        System.out.println("Результат: " + credit.withdraw(5000));
        System.out.println(credit);

        System.out.println("Спроба перевищити кредитний ліміт:");
        System.out.println("Результат: " + credit.withdraw(8000));
        System.out.println(credit);
    }
}
