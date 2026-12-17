package semester1.practice11.homework;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Collections;
import java.util.Random;

public class Task4ArrayListVsLinkedListPerformance {

    private static final int ELEMENT_COUNT = 20000;

    public static double measureInsertion(
            List<Integer> list, boolean insertInMiddle) {

        long start = System.nanoTime();

        for (int i = 0; i < ELEMENT_COUNT; i++) {
            int index = insertInMiddle ? list.size() / 2 : 0;
            list.add(index, i);
        }

        long end = System.nanoTime();

        return (end - start) / 1_000_000.0;
    }

    public static void runBenchmark(boolean insertInMiddle) {

        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        for (int i = 0; i < ELEMENT_COUNT; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        double arrayTime = measureInsertion(
                arrayList, insertInMiddle);

        double linkedTime = measureInsertion(
                linkedList, insertInMiddle);

        System.out.println(insertInMiddle
                ? "\nВСТАВКА В СЕРЕДИНУ СПИСКУ:"
                : "\nВСТАВКА НА ПОЧАТОК СПИСКУ:");

        System.out.printf("ArrayList: %.3f мс%n", arrayTime);
        System.out.printf("LinkedList: %.3f мс%n", linkedTime);

        if (arrayTime < linkedTime) {
            System.out.printf(
                    "ArrayList швидше у %.2f раза%n",
                    linkedTime / arrayTime);
        } else {
            System.out.printf(
                    "LinkedList швидше у %.2f раза%n",
                    arrayTime / linkedTime);
        }

        System.out.println("Розмір ArrayList: " + arrayList.size());
        System.out.println("Розмір LinkedList: " + linkedList.size());
        System.out.println("Списки однакові: "
                + arrayList.equals(linkedList));
    }

    public static void demonstrateSortingAndSubList() {

        List<Integer> numbers = new ArrayList<>();
        Random random = new Random(42);

        for (int i = 0; i < 10; i++) {
            numbers.add(random.nextInt(100));
        }

        System.out.println("\n2. СОРТУВАННЯ СПИСКУ:");
        System.out.println("До сортування: " + numbers);

        Collections.sort(numbers);

        System.out.println("Після сортування: " + numbers);

        System.out.println("\n3. РОБОТА З subList():");

        List<Integer> sub = numbers.subList(1, 4);

        System.out.println("Оригінальний список: " + numbers);
        System.out.println("Підсписок (1, 4): " + sub);

        sub.set(0, 999);

        System.out.println("Змінений підсписок: " + sub);
        System.out.println("Оновлений оригінал: " + numbers);

        System.out.println("Зміна відобразилася в оригіналі: "
                + numbers.get(1).equals(999));
    }

    public static void main(String[] args) {

        System.out.println(
                "=== БЕНЧМАРК ТА РОБОТА ЗІ СПИСКАМИ ===");

        System.out.println("\n1. ПОРІВНЯННЯ ПРОДУКТИВНОСТІ:");
        System.out.println("Початкова кількість елементів: "
                + ELEMENT_COUNT);

        System.out.println("Кількість вставок: "
                + ELEMENT_COUNT);

        runBenchmark(false);
        runBenchmark(true);

        System.out.println("\nТЕОРЕТИЧНИЙ ВИСНОВОК:");
        System.out.println(
                "ArrayList: вставка на початок і в середину O(N).");
        System.out.println(
                "LinkedList: вставка на початок O(1).");
        System.out.println(
                "LinkedList: вставка в середину за індексом O(N).");

        demonstrateSortingAndSubList();

        System.out.println("\n=== ДОСЛІДЖЕННЯ ЗАВЕРШЕНО ===");
    }
}
