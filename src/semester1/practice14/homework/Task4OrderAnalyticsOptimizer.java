package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

record Order(String orderId, String category, double amount) {}

record Payment(String orderId, double paidAmount) {}

record ReconciliationResult(
        int matchedCount,
        int unpaidCount,
        int mismatchCount,
        long operationsCount,
        double elapsedMs,
        Map<String, Double> revenueByCategory
) {}

public class Task4OrderAnalyticsOptimizer {
    private static final int TOTAL_ORDERS = 10_000;

    public static ReconciliationResult reconcileNaiveO2(List<Order> orders, List<Payment> payments) {
        long startNs = System.nanoTime();
        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;
        long operationsCount = 0;
        Map<String, Double> revenueByCategory = new HashMap<>();

        for (Order order : orders) {
            Payment found = null;
            for (Payment payment : payments) {
                operationsCount++;
                if (payment.orderId().equals(order.orderId())) {
                    found = payment;
                    break;
                }
            }
            if (found == null) {
                unpaid++;
            } else if (Double.compare(found.paidAmount(), order.amount()) == 0) {
                matched++;
                revenueByCategory.merge(order.category(), order.amount(), Double::sum);
            } else {
                mismatch++;
            }
        }

        double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
        return new ReconciliationResult(matched, unpaid, mismatch, operationsCount, elapsedMs, revenueByCategory);
    }

    public static ReconciliationResult reconcileFastON(List<Order> orders, List<Payment> payments) {
        long startNs = System.nanoTime();
        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;
        long operationsCount = 0;
        Map<String, Double> revenueByCategory = new HashMap<>();

        Map<String, Payment> paymentIndex = new HashMap<>(payments.size() * 2);
        for (Payment payment : payments) {
            paymentIndex.put(payment.orderId(), payment);
            operationsCount++;
        }

        for (Order order : orders) {
            Payment found = paymentIndex.get(order.orderId());
            operationsCount++;
            if (found == null) {
                unpaid++;
            } else if (Double.compare(found.paidAmount(), order.amount()) == 0) {
                matched++;
                revenueByCategory.merge(order.category(), order.amount(), Double::sum);
            } else {
                mismatch++;
            }
        }

        double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
        return new ReconciliationResult(matched, unpaid, mismatch, operationsCount, elapsedMs, revenueByCategory);
    }

    public static void main(String[] args) {
        List<Order> orders = new ArrayList<>(TOTAL_ORDERS);
        List<Payment> payments = new ArrayList<>(TOTAL_ORDERS);

        for (int i = 1; i <= TOTAL_ORDERS; i++) {
            String orderId = String.format("ORD-%05d", i);
            String category;
            double amount;
            switch (i % 4) {
                case 0 -> { category = "Books"; amount = 100.0; }
                case 1 -> { category = "Electronics"; amount = 150.0; }
                case 2 -> { category = "Gaming"; amount = 200.0; }
                default -> { category = "Home"; amount = 250.0; }
            }
            orders.add(new Order(orderId, category, amount));

            if (i % 100 == 0) continue;
            double paid = (i % 200 == 55) ? amount - 10.0 : amount;
            payments.add(new Payment(orderId, paid));
        }
        Collections.reverse(payments);

        System.out.println("ОПТИМІЗАТОР ЗВІРКИ ЗАМОВЛЕНЬ І ОПЛАТ (O(n^2) vs O(n))");
        System.out.println("Замовлень: " + orders.size() + " | Оплат: " + payments.size());

        ReconciliationResult naive = reconcileNaiveO2(orders, payments);
        ReconciliationResult fast = reconcileFastON(orders, payments);

        System.out.printf(Locale.US, "%n[1] Наївний O(n^2): matched=%d, unpaid=%d, mismatch=%d | операцій: %d | час: %.2f мс%n",
                naive.matchedCount(), naive.unpaidCount(), naive.mismatchCount(),
                naive.operationsCount(), naive.elapsedMs());
        System.out.printf(Locale.US, "[2] Швидкий O(n):   matched=%d, unpaid=%d, mismatch=%d | операцій: %d | час: %.2f мс%n",
                fast.matchedCount(), fast.unpaidCount(), fast.mismatchCount(),
                fast.operationsCount(), fast.elapsedMs());

        boolean resultsMatch = naive.matchedCount() == fast.matchedCount()
                && naive.unpaidCount() == fast.unpaidCount()
                && naive.mismatchCount() == fast.mismatchCount()
                && naive.revenueByCategory().equals(fast.revenueByCategory());
        double opsRatio = (double) naive.operationsCount() / fast.operationsCount();
        double timeRatio = fast.elapsedMs() > 0 ? naive.elapsedMs() / fast.elapsedMs() : 0.0;

        System.out.println("\nПорівняльна таблиця:");
        System.out.printf(Locale.US, "  %-24s | %-8s | %12s | %10s%n", "Підхід", "Big-O", "Операції", "Час (мс)");
        System.out.printf(Locale.US, "  %-24s | %-8s | %12d | %10.2f%n", "Наївний (List, 2 цикли)", "O(n^2)", naive.operationsCount(), naive.elapsedMs());
        System.out.printf(Locale.US, "  %-24s | %-8s | %12d | %10.2f%n", "Оптимізований (HashMap)", "O(n)", fast.operationsCount(), fast.elapsedMs());
        System.out.println("Ідентичність результатів: " + resultsMatch);
        System.out.printf(Locale.US, "Скорочення операцій: у %.2f раза | Прискорення часу: у ~%.2f раза%n", opsRatio, timeRatio);

        System.out.println("\nПідтверджена виручка за категоріями:");
        double totalRevenue = 0.0;
        for (Map.Entry<String, Double> entry : fast.revenueByCategory().entrySet()) {
            System.out.printf(Locale.US, "  %-12s : %10.2f грн%n", entry.getKey(), entry.getValue());
            totalRevenue += entry.getValue();
        }
        System.out.printf(Locale.US, "Разом: %.2f грн (%d замовлень)%n", totalRevenue, fast.matchedCount());

        assert resultsMatch;
        assert fast.matchedCount() == 9850 && fast.unpaidCount() == 100 && fast.mismatchCount() == 50;
        assert naive.operationsCount() == 49_999_950L && fast.operationsCount() == 19_900L;
        assert Math.abs(fast.revenueByCategory().get("Books") - 240_000.0) < 0.001;
        assert Math.abs(fast.revenueByCategory().get("Electronics") - 375_000.0) < 0.001;
        assert Math.abs(fast.revenueByCategory().get("Gaming") - 500_000.0) < 0.001;
        assert Math.abs(fast.revenueByCategory().get("Home") - 612_500.0) < 0.001;
        assert Math.abs(totalRevenue - 1_727_500.0) < 0.001;
    }
}
