package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

class StudentGradeBook {
    private final String studentName;
    private final HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) { this.studentName = studentName; }
    public String getStudentName() { return studentName; }

    public boolean setGrade(String subject, int score) {
        if (subject == null || subject.trim().isEmpty() || score < 0 || score > 100) return false;
        grades.put(subject, score);
        return true;
    }

    public int getGrade(String subject) { return grades.getOrDefault(subject, 0); }

    public double getAverageGrade() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (int score : grades.values()) sum += score;
        return sum / grades.size();
    }

    public String getBestSubject() {
        String best = "Немає";
        int highest = -1;
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > highest) {
                highest = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }

    public int removeFailingSubjects(int minPassScore) {
        Iterator<Map.Entry<String, Integer>> it = grades.entrySet().iterator();
        int removed = 0;
        while (it.hasNext()) {
            if (it.next().getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() { return new HashMap<>(grades); }
}

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book = new StudentGradeBook("Олександр Коваленко");
        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);
        System.out.println("ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА\nСтудент: " + book.getStudentName());
        boolean accepted = book.setGrade("Java", 120);
        System.out.println("Оцінку Java -> 120 прийнято: " + accepted);
        System.out.printf(Locale.US, "До відсіву: %d предметів | Середній бал: %.2f%n",
                book.getGradesCopy().size(), book.getAverageGrade());
        System.out.println("Найкращий предмет: " + book.getBestSubject() + " (" + book.getGrade(book.getBestSubject()) + ")");
        System.out.println("Оцінка з англійської: " + book.getGrade("Англійська"));
        assert !accepted && book.getGrade("Java") == 95;
        assert Math.abs(book.getAverageGrade() - 73.6) < 0.000001;
        int removed = book.removeFailingSubjects(60);
        System.out.println("Видалено нескладених предметів: " + removed);
        System.out.printf(Locale.US, "Залишилось: %d | Новий середній бал: %.2f%n",
                book.getGradesCopy().size(), book.getAverageGrade());
        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();
        System.out.println("Розмір копії: " + copy.size() + " | Розмір у журналі: " + book.getGradesCopy().size());
        assert removed == 2 && book.getGradesCopy().size() == 3;
        assert Math.abs(book.getAverageGrade() - 266.0 / 3) < 0.000001;
    }
}
