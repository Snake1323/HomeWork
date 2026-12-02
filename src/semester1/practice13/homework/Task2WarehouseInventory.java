package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

class Product {
    private final String sku;
    private final String name;
    private final double price;

    public Product(String sku, String name, double price) {
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Ціна має бути додатною");
        this.sku = Objects.requireNonNull(sku);
        this.name = Objects.requireNonNull(name);
        this.price = price;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() { return String.format(Locale.US, "%s (%s): %.2f грн", sku, name, price); }
}

class Warehouse {
    private final HashMap<String, Product> catalog = new HashMap<>();
    private final HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0 || catalog.containsKey(p.getSku())) return false;
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (!catalog.containsKey(sku) || amount <= 0) return false;
        int current = stock.getOrDefault(sku, 0);
        if (amount > Integer.MAX_VALUE - current) return false;
        stock.put(sku, current + amount);
        return true;
    }

    public boolean sell(String sku, int qty) {
        int current = stock.getOrDefault(sku, 0);
        if (qty <= 0 || current < qty) return false;
        stock.put(sku, current - qty);
        return true;
    }

    public int removeOutOfStock() {
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        int removed = 0;
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            total += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        return total;
    }

    public HashMap<String, Integer> getStockCopy() { return new HashMap<>(stock); }

    public void printStock() {
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            Product p = catalog.get(entry.getKey());
            System.out.printf(Locale.US, "%s (%s): %d шт. x %.2f = %.2f грн%n",
                    p.getSku(), p.getName(), entry.getValue(), p.getPrice(), p.getPrice() * entry.getValue());
        }
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();
        warehouse.addProduct(new Product("SKU-1", "Ноутбук Lenovo", 28000), 3);
        warehouse.addProduct(new Product("SKU-2", "Мишка Logitech", 1200), 5);
        warehouse.addProduct(new Product("SKU-3", "Клавіатура Keychron", 3500), 2);
        warehouse.addProduct(new Product("SKU-4", "Кабель USB-C", 250), 4);
        System.out.println("СКЛАД ТОВАРІВ");
        System.out.printf(Locale.US, "Початкова вартість: %.2f грн%n", warehouse.getTotalInventoryValue());
        assert warehouse.getTotalInventoryValue() == 98000;
        System.out.println("Поповнення SKU-2 (+3): " + warehouse.restock("SKU-2", 3));
        System.out.println("Продаж SKU-1 (1): " + warehouse.sell("SKU-1", 1));
        System.out.println("Продаж SKU-3 (2): " + warehouse.sell("SKU-3", 2));
        boolean oversell = warehouse.sell("SKU-4", 10);
        System.out.println("Продаж SKU-4 (10): " + oversell + " | Залишок: " + warehouse.getStockCopy().get("SKU-4"));
        System.out.println("Продаж SKU-4 (4): " + warehouse.sell("SKU-4", 4));
        int removed = warehouse.removeOutOfStock();
        System.out.println("Видалено нульових позицій: " + removed);
        warehouse.printStock();
        System.out.printf(Locale.US, "Підсумкова вартість: %.2f грн%n", warehouse.getTotalInventoryValue());
        assert !oversell && removed == 2 && warehouse.getStockCopy().size() == 2;
        assert warehouse.getTotalInventoryValue() == 65600;
    }
}
