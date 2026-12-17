package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

abstract class GameItem {
    private final String id;
    private final String name;
    private final double unitWeight;

    public GameItem(String id, String name, double unitWeight) {
        if (unitWeight <= 0 || !Double.isFinite(unitWeight)) {
            throw new IllegalArgumentException("Некоректна вага");
        }

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.unitWeight = unitWeight;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getUnitWeight() {
        return unitWeight;
    }

    public abstract String getCategory();
}

class ResourceItem extends GameItem {

    public ResourceItem(String id, String name, double weight) {
        super(id, name, weight);
    }

    @Override
    public String getCategory() {
        return "Ресурс";
    }
}

class CraftedItem extends GameItem {
    private final int power;

    public CraftedItem(String id, String name,
                       double weight, int power) {
        super(id, name, weight);
        this.power = power;
    }

    public int getPower() {
        return power;
    }

    @Override
    public String getCategory() {
        return "Спорядження";
    }
}

class Recipe {
    private final String recipeId;
    private final CraftedItem result;

    private final HashMap<String, Integer> ingredients =
        new HashMap<>();

    public Recipe(String recipeId, CraftedItem result) {
        this.recipeId = Objects.requireNonNull(recipeId);
        this.result = Objects.requireNonNull(result);
    }

    public String getRecipeId() {
        return recipeId;
    }

    public CraftedItem getResult() {
        return result;
    }

    public void addIngredient(String itemId, int qty) {
        if (itemId != null && qty > 0) {
            ingredients.put(itemId, qty);
        }
    }

    public HashMap<String, Integer> getIngredientsCopy() {
        return new HashMap<>(ingredients);
    }
}

class PlayerInventory {

    private final HashMap<String, GameItem> catalog =
        new HashMap<>();

    private final HashMap<String, Integer> quantities =
        new HashMap<>();

    private final HashMap<String, Recipe> recipes =
        new HashMap<>();

    public void addItem(GameItem item, int count) {
        if (item == null || count <= 0) return;

        String id = item.getId();

        catalog.putIfAbsent(id, item);

        quantities.put(id,
            quantities.getOrDefault(id, 0) + count);
    }

    public void registerRecipe(Recipe recipe) {
        if (recipe != null) {
            recipes.put(recipe.getRecipeId(), recipe);
        }
    }

    public boolean canCraft(String recipeId) {
        Recipe recipe = recipes.get(recipeId);

        if (recipe == null) return false;

        for (Map.Entry<String, Integer> entry :
                recipe.getIngredientsCopy().entrySet()) {

            int available =
                quantities.getOrDefault(entry.getKey(), 0);

            if (available < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    public boolean craft(String recipeId) {
        if (!canCraft(recipeId)) {
            System.out.println("Неможливо скрафтити "
                + recipeId + ": рецепт відсутній або бракує ресурсів");
            return false;
        }

        Recipe recipe = recipes.get(recipeId);

        for (Map.Entry<String, Integer> entry :
                recipe.getIngredientsCopy().entrySet()) {

            String id = entry.getKey();
            int needed = entry.getValue();

            quantities.put(id,
                quantities.getOrDefault(id, 0) - needed);
        }

        CraftedItem result = recipe.getResult();
        addItem(result, 1);

        System.out.println("Скрафчено: " + result.getName()
            + " | Сила: " + result.getPower());

        return true;
    }

    public int cleanEmptySlots() {
        Iterator<Map.Entry<String, Integer>> it =
            quantities.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();

            if (entry.getValue() <= 0) {
                System.out.println("Очищено слот: "
                    + entry.getKey());

                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public HashMap<String, Double> getWeightByCategory() {
        HashMap<String, Double> result = new HashMap<>();

        for (Map.Entry<String, Integer> entry :
                quantities.entrySet()) {

            GameItem item = catalog.get(entry.getKey());

            String category = item.getCategory();

            double weight =
                item.getUnitWeight() * entry.getValue();

            result.put(category,
                result.getOrDefault(category, 0.0) + weight);
        }

        return result;
    }

    public HashMap<String, Integer> getQuantitiesCopy() {
        return new HashMap<>(quantities);
    }

    public void printInventory() {
        for (Map.Entry<String, Integer> entry :
                quantities.entrySet()) {

            GameItem item = catalog.get(entry.getKey());

            System.out.printf(
                "[%s] %s: %d шт. (%.2f кг)%n",
                item.getCategory(),
                item.getName(),
                entry.getValue(),
                item.getUnitWeight() * entry.getValue());
        }
    }
}

public class Task5MinecraftCraftingHub {

    public static void main(String[] args) {

        PlayerInventory inventory = new PlayerInventory();

        inventory.addItem(new ResourceItem(
            "WOOD", "Деревина", 0.5), 4);

        inventory.addItem(new ResourceItem(
            "IRON", "Залізний злиток", 1.2), 3);

        inventory.addItem(new ResourceItem(
            "COAL", "Вугілля", 0.3), 2);

        Recipe sword = new Recipe("R-SWORD",
            new CraftedItem(
                "SWORD", "Залізний меч", 2.0, 45));

        sword.addIngredient("IRON", 2);
        sword.addIngredient("WOOD", 1);

        Recipe torch = new Recipe("R-TORCH",
            new CraftedItem(
                "TORCH", "Смолоскип", 0.4, 10));

        torch.addIngredient("COAL", 2);
        torch.addIngredient("WOOD", 1);

        inventory.registerRecipe(sword);
        inventory.registerRecipe(torch);

        System.out.println(
            "=== MINECRAFT: ІНВЕНТАР ТА КРАФТ-СТІЛ ===");

        System.out.println("\nПОЧАТКОВІ РЕСУРСИ:");
        inventory.printInventory();

        System.out.println("\n1. КРАФТ ПРЕДМЕТІВ:");

        inventory.craft("R-SWORD");

        HashMap<String, Integer> before =
            inventory.getQuantitiesCopy();

        inventory.craft("R-SWORD");

        System.out.println("Інвентар після невдалого крафту "
            + "не змінився: "
            + before.equals(inventory.getQuantitiesCopy()));

        inventory.craft("R-TORCH");

        System.out.println("\n2. ОЧИЩЕННЯ ПОРОЖНІХ СЛОТІВ:");

        System.out.println("Видалено слотів: "
            + inventory.cleanEmptySlots());

        System.out.println("\n3. СТАН ІНВЕНТАРЯ:");
        inventory.printInventory();

        System.out.println("\n4. ВАГА ЗА КАТЕГОРІЯМИ:");

        double totalWeight = 0;

        for (Map.Entry<String, Double> entry :
                inventory.getWeightByCategory().entrySet()) {

            System.out.printf("%s: %.2f кг%n",
                entry.getKey(), entry.getValue());

            totalWeight += entry.getValue();
        }

        System.out.printf(
            "Загальна вага рюкзака: %.2f кг%n", totalWeight);

        System.out.println("\n5. ПЕРЕВІРКА ЗАХИСНОЇ КОПІЇ:");

        HashMap<String, Integer> copy =
            inventory.getQuantitiesCopy();

        copy.clear();

        System.out.println("Розмір копії: " + copy.size());

        System.out.println("Предметів в оригіналі: "
            + inventory.getQuantitiesCopy().size());

        System.out.println("\n=== КРАФТ ЗАВЕРШЕНО ===");
    }
}
