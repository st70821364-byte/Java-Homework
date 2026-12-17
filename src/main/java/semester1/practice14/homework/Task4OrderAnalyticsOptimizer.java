package semester1.practice14.homework;

import java.util.*;

record Order(String orderId, String category, double amount) {}

record Payment(String orderId, double paidAmount) {}

record ReconciliationResult(
        int matchedCount,
        int unpaidCount,
        int mismatchCount,
        long operationsCount,
        double elapsedMs,
        Map<String, Double> revenueByCategory) {

    ReconciliationResult {
        revenueByCategory = Map.copyOf(revenueByCategory);
    }
}

public class Task4OrderAnalyticsOptimizer {

    public static ReconciliationResult reconcileNaiveO2(
            List<Order> orders, List<Payment> payments) {

        int matched = 0, unpaid = 0, mismatch = 0;
        long operations = 0;

        Map<String, Double> revenue = new HashMap<>();

        long start = System.nanoTime();

        for (Order order : orders) {
            Payment found = null;

            for (Payment payment : payments) {
                operations++;

                if (payment.orderId().equals(order.orderId())) {
                    found = payment;
                    break;
                }
            }

            if (found == null) {
                unpaid++;
            } else if (found.paidAmount() != order.amount()) {
                mismatch++;
            } else {
                matched++;

                revenue.merge(
                    order.category(),
                    order.amount(),
                    Double::sum);
            }
        }

        return new ReconciliationResult(
            matched, unpaid, mismatch, operations,
            (System.nanoTime() - start) / 1_000_000.0,
            revenue);
    }

    public static ReconciliationResult reconcileFastON(
            List<Order> orders, List<Payment> payments) {

        int matched = 0, unpaid = 0, mismatch = 0;
        long operations = 0;

        long start = System.nanoTime();

        Map<String, Payment> paymentIndex =
            new HashMap<>(payments.size() * 2);

        Map<String, Double> revenue = new HashMap<>();

        for (Payment payment : payments) {
            paymentIndex.put(payment.orderId(), payment);
            operations++;
        }

        for (Order order : orders) {

            Payment found = paymentIndex.get(order.orderId());
            operations++;

            if (found == null) {
                unpaid++;
            } else if (found.paidAmount() != order.amount()) {
                mismatch++;
            } else {
                matched++;

                revenue.merge(
                    order.category(),
                    order.amount(),
                    Double::sum);
            }
        }

        return new ReconciliationResult(
            matched, unpaid, mismatch, operations,
            (System.nanoTime() - start) / 1_000_000.0,
            revenue);
    }

    private static void printResult(
            String title, ReconciliationResult r) {

        System.out.println("\n" + title);

        System.out.printf(
            "Підтверджено: %d | Неоплачено: %d | Розбіжності: %d%n",
            r.matchedCount(),
            r.unpaidCount(),
            r.mismatchCount());

        System.out.printf(
            "Операцій: %d | Час: %.3f мс%n",
            r.operationsCount(),
            r.elapsedMs());
    }

    public static void main(String[] args) {

        List<Order> orders = new ArrayList<>();
        List<Payment> payments = new ArrayList<>();

        String[] categories = {
            "Books", "Electronics", "Gaming", "Home"
        };

        double[] amounts = {100, 150, 200, 250};

        for (int i = 1; i <= 10_000; i++) {

            String id = String.format("ORD-%05d", i);
            int index = i % 4;
            double amount = amounts[index];

            orders.add(new Order(
                id, categories[index], amount));

            if (i % 100 != 0) {

                double paid = i % 200 == 55
                    ? amount - 10
                    : amount;

                payments.add(new Payment(id, paid));
            }
        }

        Collections.reverse(payments);

        System.out.println(
            "=== ОПТИМІЗАТОР ЗВІРКИ ЗАМОВЛЕНЬ І ОПЛАТ ===");

        System.out.printf(
            "Замовлень: %d | Оплат: %d%n",
            orders.size(), payments.size());

        ReconciliationResult naive =
            reconcileNaiveO2(orders, payments);

        ReconciliationResult fast =
            reconcileFastON(orders, payments);

        printResult("1. НАЇВНИЙ ПІДХІД O(n^2)", naive);
        printResult("2. ОПТИМІЗОВАНИЙ ПІДХІД O(n)", fast);

        boolean equal =
            naive.matchedCount() == fast.matchedCount()
            && naive.unpaidCount() == fast.unpaidCount()
            && naive.mismatchCount() == fast.mismatchCount()
            && naive.revenueByCategory()
                .equals(fast.revenueByCategory());

        System.out.println("\n3. ПОРІВНЯЛЬНА ТАБЛИЦЯ");

        System.out.printf(
            "%-20s %15s %15s%n",
            "Алгоритм", "Операцій", "Час (мс)");

        System.out.printf(
            "%-20s %15d %15.3f%n",
            "O(n^2)", naive.operationsCount(),
            naive.elapsedMs());

        System.out.printf(
            "%-20s %15d %15.3f%n",
            "O(n)", fast.operationsCount(),
            fast.elapsedMs());

        System.out.println(
            "Результати ідентичні: " + equal);

        System.out.printf(
            "Скорочення операцій: %.2f раза%n",
            (double) naive.operationsCount()
                / fast.operationsCount());

        System.out.printf(
            "Прискорення часу: %.2f раза%n",
            naive.elapsedMs() / fast.elapsedMs());

        System.out.println("\n4. ВИРУЧКА ЗА КАТЕГОРІЯМИ");

        double total = 0;

        for (Map.Entry<String, Double> entry :
                fast.revenueByCategory().entrySet()) {

            System.out.printf(
                "%s: %.2f грн%n",
                entry.getKey(), entry.getValue());

            total += entry.getValue();
        }

        System.out.printf(
            "Загальна виручка: %.2f грн%n", total);

        if (!equal) {
            throw new IllegalStateException(
                "Результати не збігаються");
        }
    }
}
