package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

abstract class Shape {
    private final String id;
    private final String color;

    public Shape(String id, String color) {
        this.id = Objects.requireNonNull(id);
        this.color = Objects.requireNonNull(color);
    }

    public String getId() { return id; }
    public String getColor() { return color; }
    public abstract String getType();
    public abstract double getArea();

    @Override
    public String toString() {
        return String.format(Locale.US, "%s [%s, площа = %.2f]", getType(), color, getArea());
    }
}

class Circle extends Shape {
    private final double radius;

    public Circle(String id, String color, double radius) {
        super(id, color);
        if (!Double.isFinite(radius) || radius <= 0) throw new IllegalArgumentException("Радіус має бути додатним");
        this.radius = radius;
    }

    @Override
    public String getType() { return "Коло"; }

    @Override
    public double getArea() { return Math.PI * radius * radius; }
}

class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(String id, String color, double width, double height) {
        super(id, color);
        if (!Double.isFinite(width) || !Double.isFinite(height) || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Сторони мають бути додатними");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public String getType() { return "Прямокутник"; }

    @Override
    public double getArea() { return width * height; }
}

class ShapeRegistry {
    private final HashMap<String, Shape> shapesById = new HashMap<>();

    public boolean addShape(Shape s) {
        if (s == null || shapesById.containsKey(s.getId())) return false;
        shapesById.put(s.getId(), s);
        return true;
    }

    public Shape findById(String id) { return shapesById.get(id); }

    public int removeSmallShapes(double minArea) {
        Iterator<Map.Entry<String, Shape>> it = shapesById.entrySet().iterator();
        int removed = 0;
        while (it.hasNext()) {
            if (it.next().getValue().getArea() < minArea) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalArea() {
        double total = 0;
        for (Shape s : shapesById.values()) total += s.getArea();
        return total;
    }

    public HashMap<String, Double> getAreaByType() {
        HashMap<String, Double> areas = new HashMap<>();
        for (Shape s : shapesById.values()) {
            areas.put(s.getType(), areas.getOrDefault(s.getType(), 0.0) + s.getArea());
        }
        return areas;
    }

    public HashMap<String, Integer> countByColor() {
        HashMap<String, Integer> counts = new HashMap<>();
        for (Shape s : shapesById.values()) {
            counts.put(s.getColor(), counts.getOrDefault(s.getColor(), 0) + 1);
        }
        return counts;
    }

    public HashMap<String, Shape> getShapesCopy() { return new HashMap<>(shapesById); }
}

public class Task3GeometryRegistry {
    public static void main(String[] args) {
        ShapeRegistry registry = new ShapeRegistry();
        registry.addShape(new Circle("C-1", "Синій", 3));
        registry.addShape(new Circle("C-2", "Червоний", 1.5));
        registry.addShape(new Rectangle("R-1", "Синій", 5, 4));
        registry.addShape(new Rectangle("R-2", "Зелений", 2, 3));
        registry.addShape(new Rectangle("R-3", "Червоний", 6, 3));
        boolean duplicate = registry.addShape(new Circle("C-1", "Жовтий", 10));
        System.out.println("РЕЄСТР ГЕОМЕТРИЧНИХ ФІГУР\nДублікат C-1 прийнято: " + duplicate);
        System.out.printf(Locale.US, "До очищення: %d фігур | Загальна площа: %.2f%n",
                registry.getShapesCopy().size(), registry.getTotalArea());
        System.out.println("Пошук R-1: " + registry.findById("R-1"));
        assert !duplicate && registry.getShapesCopy().size() == 5;
        assert Math.abs(registry.getTotalArea() - (11.25 * Math.PI + 44)) < 0.000001;
        int removed = registry.removeSmallShapes(10);
        System.out.println("Видалено фігур із площею < 10: " + removed);
        System.out.printf(Locale.US, "Залишилось: %d | Загальна площа: %.2f%n",
                registry.getShapesCopy().size(), registry.getTotalArea());
        System.out.println("Площа за типом:");
        for (Map.Entry<String, Double> entry : registry.getAreaByType().entrySet()) {
            System.out.printf(Locale.US, "  %s: %.2f%n", entry.getKey(), entry.getValue());
        }
        System.out.println("Кількість за кольором: " + registry.countByColor());
        assert removed == 2 && registry.getShapesCopy().size() == 3;
        assert Math.abs(registry.getTotalArea() - (9 * Math.PI + 38)) < 0.000001;
        assert registry.countByColor().get("Синій") == 2;
    }
}
