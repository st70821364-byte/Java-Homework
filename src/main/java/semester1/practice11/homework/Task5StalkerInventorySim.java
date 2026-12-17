package semester1.practice11.homework;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Arrays;

abstract class ZoneItem {
    private final String id;
    private final String name;
    private final double weightKg;

    public ZoneItem(String id, String name, double weightKg) {
        if (weightKg <= 0 || !Double.isFinite(weightKg)) {
            throw new IllegalArgumentException("Некоректна вага");
        }

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.weightKg = weightKg;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public abstract String getItemType();
    public abstract boolean isUsable();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ZoneItem item)) return false;
        return id.equals(item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s [%.2f кг]", name, weightKg);
    }
}

class Artifact extends ZoneItem {
    private final double radiation;
    private final int protection;

    public Artifact(String id, String name, double weight,
                    double radiation, int protection) {
        super(id, name, weight);
        this.radiation = radiation;
        this.protection = protection;
    }

    public double getRadiation() {
        return radiation;
    }

    public int getProtection() {
        return protection;
    }

    public String getItemType() {
        return "Артефакт";
    }

    public boolean isUsable() {
        return true;
    }

    @Override
    public String toString() {
        return String.format(
            "%s | Радіація: %+.1f | Захист: +%d%%",
            super.toString(), radiation, protection);
    }
}

class Medkit extends ZoneItem {
    private int usesLeft;

    public Medkit(String id, String name, double weight,
                  int usesLeft) {
        super(id, name, weight);
        this.usesLeft = Math.max(0, usesLeft);
    }

    public boolean use() {
        if (usesLeft > 0) {
            usesLeft--;
            return true;
        }
        return false;
    }

    public int getUsesLeft() {
        return usesLeft;
    }

    public String getItemType() {
        return "Аптечка";
    }

    public boolean isUsable() {
        return usesLeft > 0;
    }

    @Override
    public String toString() {
        return super.toString() + " | Зарядів: " + usesLeft;
    }
}

class Detector extends ZoneItem {
    private final int batteryPercent;

    public Detector(String id, String name, double weight,
                    int batteryPercent) {
        super(id, name, weight);

        this.batteryPercent =
            Math.max(0, Math.min(100, batteryPercent));
    }

    public int getBatteryPercent() {
        return batteryPercent;
    }

    public String getItemType() {
        return "Детектор";
    }

    public boolean isUsable() {
        return batteryPercent > 0;
    }

    @Override
    public String toString() {
        return super.toString()
            + " | Батарея: " + batteryPercent + "%";
    }
}

class Stalker {
    private final String callSign;

    private final HashSet<Artifact> artifactBelt =
        new HashSet<>();

    private final ArrayList<ZoneItem> backpack =
        new ArrayList<>();

    private final HashSet<String> visitedLocations =
        new HashSet<>();

    public Stalker(String callSign) {
        this.callSign = callSign;
    }

    public boolean equipArtifact(Artifact art) {
        if (art == null) return false;

        if (artifactBelt.contains(art)) {
            System.out.println("Дублікат відхилено: "
                + art.getName());
            return false;
        }

        if (artifactBelt.size() >= 4) {
            System.out.println("Пояс заповнений!");
            return false;
        }

        artifactBelt.add(art);
        System.out.println("Надіто: " + art);
        return true;
    }

    public void addToBackpack(ZoneItem item) {
        if (item != null) {
            backpack.add(item);
        }
    }

    public int cleanBackpack() {
        Iterator<ZoneItem> it = backpack.iterator();
        int removed = 0;

        while (it.hasNext()) {
            ZoneItem item = it.next();

            if (!item.isUsable()) {
                System.out.println("Викинуто ["
                    + item.getItemType() + "]: " + item);

                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public double getTotalWeightKg() {
        double total = 0;

        for (Artifact art : artifactBelt) {
            total += art.getWeightKg();
        }

        for (ZoneItem item : backpack) {
            total += item.getWeightKg();
        }

        return total;
    }

    public double getNetRadiation() {
        double total = 0;

        for (Artifact art : artifactBelt) {
            total += art.getRadiation();
        }

        return total;
    }

    public int getTotalProtection() {
        int total = 0;

        for (Artifact art : artifactBelt) {
            total += art.getProtection();
        }

        return total;
    }

    public void visitLocation(String location) {
        visitedLocations.add(location);
    }

    public HashSet<String> getVisitedLocationsCopy() {
        return new HashSet<>(visitedLocations);
    }

    public HashSet<Artifact> getArtifactBeltCopy() {
        return new HashSet<>(artifactBelt);
    }

    public ArrayList<ZoneItem> getBackpackCopy() {
        return new ArrayList<>(backpack);
    }

    public HashSet<String> getCommonLocations(
            HashSet<String> ally) {

        HashSet<String> result =
            new HashSet<>(visitedLocations);

        result.retainAll(ally);
        return result;
    }

    public HashSet<String> getNewLocationsFromAlly(
            HashSet<String> ally) {

        HashSet<String> result = new HashSet<>(ally);
        result.removeAll(visitedLocations);

        return result;
    }

    public void printStatus() {
        System.out.println("Сталкер: " + callSign);
        System.out.println("Артефактів на поясі: "
            + artifactBelt.size());

        System.out.println("Сумарний захист: "
            + getTotalProtection() + "%");

        System.out.printf("Радіація: %+.2f мЗв/хв%n",
            getNetRadiation());

        System.out.println("Предметів у рюкзаку: "
            + backpack.size());

        for (ZoneItem item : backpack) {
            System.out.println("  " + item);
        }

        System.out.printf("Загальна вага: %.2f кг%n",
            getTotalWeightKg());
    }
}

public class Task5StalkerInventorySim {

    public static void main(String[] args) {
        Stalker skif = new Stalker("Скіф");

        System.out.println(
            "=== S.T.A.L.K.E.R. 2: СПОРЯДЖЕННЯ СТАЛКЕРА ===");

        System.out.println("\n1. ПОЯС АРТЕФАКТІВ:");

        skif.equipArtifact(new Artifact(
            "ART-1", "Медуза", 0.4, -2.0, 15));

        skif.equipArtifact(new Artifact(
            "ART-2", "Душа", 0.5, 3.5, 25));

        skif.equipArtifact(new Artifact(
            "ART-1", "Медуза", 0.4, -2.0, 15));

        skif.equipArtifact(new Artifact(
            "ART-3", "Компас", 0.6, 2.5, 40));

        System.out.println("\n2. РЕВІЗІЯ РЮКЗАКА:");

        Medkit medkit = new Medkit(
            "MED-1", "Звичайна аптечка", 0.3, 1);

        medkit.use();
        skif.addToBackpack(medkit);

        skif.addToBackpack(new Medkit(
            "MED-2", "Армійська аптечка", 0.4, 2));

        skif.addToBackpack(new Detector(
            "DET-1", "Детектор Відгук", 0.5, 0));

        skif.addToBackpack(new Detector(
            "DET-2", "Детектор Велес", 0.7, 85));

        System.out.println("Видалено предметів: "
            + skif.cleanBackpack());

        System.out.println("\n3. ЗАГАЛЬНИЙ СТАН:");
        skif.printStatus();

        System.out.println("\n4. СИНХРОНІЗАЦІЯ КПК:");

        skif.visitLocation("Залісся");
        skif.visitLocation("Кордон");
        skif.visitLocation("Звалище");
        skif.visitLocation("Янтар");

        HashSet<String> ally = new HashSet<>(
            Arrays.asList("Залісся", "Янтар",
                          "Росток", "Прип'ять"));

        System.out.println("Локації Скіфа: "
            + skif.getVisitedLocationsCopy());

        System.out.println("Локації союзника: " + ally);

        System.out.println("Спільні локації: "
            + skif.getCommonLocations(ally));

        System.out.println("Нові цілі розвідки: "
            + skif.getNewLocationsFromAlly(ally));

        System.out.println("\n=== ПІДГОТОВКУ ДО РЕЙДУ ЗАВЕРШЕНО ===");
    }
}
