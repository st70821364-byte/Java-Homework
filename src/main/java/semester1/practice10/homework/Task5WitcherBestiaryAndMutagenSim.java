package semester1.practice10.homework;

interface FlyingMonster {
    boolean isAirborne();
    void knockDownToGround();
}

interface RegeneratingMonster {
    int regenerateHealth();
    void applyMoonDustBomb();
}

interface SpectralPhantom {
    boolean isIncorporeal();
    void bindWithYrdenSign();
}

abstract class AbstractMonster {
    private final String name;
    private final String bestiaryCategory;
    protected int hp;
    protected final int maxHp;

    public AbstractMonster(String name, String category, int hp) {
        this.name = name;
        this.bestiaryCategory = category;
        this.hp = hp;
        this.maxHp = hp;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public abstract int calculateMonsterAttack();
    public abstract String getBattleCry();

    public final boolean isAlive() {
        return hp > 0;
    }

    public void receiveDamage(int dmg) {
        hp = Math.max(0, hp - Math.max(0, dmg));
    }

    @Override
    public String toString() {
        int filled = (int) Math.ceil(10.0 * hp / maxHp);

        return name + " [" + bestiaryCategory + "] "
                + "[" + "#".repeat(filled)
                + "-".repeat(10 - filled) + "] "
                + hp + "/" + maxHp + " HP";
    }
}

class RoyalGriffin extends AbstractMonster
        implements FlyingMonster {

    private boolean airborne = true;

    public RoyalGriffin() {
        super("Королівський Грифон", "Гібриди", 400);
    }

    public boolean isAirborne() {
        return airborne;
    }

    public void knockDownToGround() {
        airborne = false;
    }

    @Override
    public void receiveDamage(int dmg) {
        super.receiveDamage(airborne ? dmg / 2 : dmg);
    }

    public int calculateMonsterAttack() {
        return 85;
    }

    public String getBattleCry() {
        return "Пронизливий крик грифона!";
    }
}

class Noonwraith extends AbstractMonster
        implements SpectralPhantom {

    private boolean incorporeal = true;

    public Noonwraith() {
        super("Полудниця з Білого Саду", "Примари", 300);
    }

    public boolean isIncorporeal() {
        return incorporeal;
    }

    public void bindWithYrdenSign() {
        incorporeal = false;
    }

    @Override
    public void receiveDamage(int dmg) {
        super.receiveDamage(incorporeal ? dmg / 5 : dmg);
    }

    public int calculateMonsterAttack() {
        return 65;
    }

    public String getBattleCry() {
        return "Моторошний шепіт примари!";
    }
}

class HigherVampire extends AbstractMonster
        implements FlyingMonster, RegeneratingMonster {

    private boolean airborne = true;
    private boolean regenBlocked = false;

    public HigherVampire() {
        super("Вищий Вампір Детлафф", "Вампіри", 650);
    }

    public boolean isAirborne() {
        return airborne;
    }

    public void knockDownToGround() {
        airborne = false;
    }

    public int regenerateHealth() {
        if (regenBlocked || !isAlive()) return 0;

        int restored = Math.min(120, maxHp - hp);
        hp += restored;
        return restored;
    }

    public void applyMoonDustBomb() {
        regenBlocked = true;
    }

    @Override
    public void receiveDamage(int dmg) {
        super.receiveDamage(airborne ? dmg / 2 : dmg);
    }

    public int calculateMonsterAttack() {
        return 150;
    }

    public String getBattleCry() {
        return "Лють вищого вампіра!";
    }
}

final class AncientLeshen extends AbstractMonster
        implements RegeneratingMonster {

    private boolean regenBlocked = false;

    public AncientLeshen() {
        super("Прадавній Лісовик", "Релікти", 550);
    }

    public int regenerateHealth() {
        if (regenBlocked || !isAlive()) return 0;

        int restored = Math.min(80, maxHp - hp);
        hp += restored;
        return restored;
    }

    public void applyMoonDustBomb() {
        regenBlocked = true;
    }

    public int calculateMonsterAttack() {
        return 110;
    }

    public String getBattleCry() {
        return "Гуркіт стародавнього лісу!";
    }
}

class WitcherHunter {
    private final String name;
    private final int silverSwordAttack;

    public WitcherHunter(String name, int attack) {
        this.name = name;
        this.silverSwordAttack = attack;
    }

    public void applyBestiaryTactics(AbstractMonster target) {

        if (target instanceof SpectralPhantom sp
                && sp.isIncorporeal()) {
            sp.bindWithYrdenSign();
            System.out.println("[ІРДЕН] Примару матеріалізовано!");
        }

        if (target instanceof FlyingMonster fm
                && fm.isAirborne()) {
            fm.knockDownToGround();
            System.out.println("[ААРД] Монстра збито на землю!");
        }

        if (target instanceof RegeneratingMonster rm) {
            rm.applyMoonDustBomb();
            System.out.println("[МІСЯЧНИЙ ПИЛ] Регенерацію заблоковано!");
        }
    }

    public final int executeSilverStrike(AbstractMonster target) {
        if (!target.isAlive()) return 0;

        applyBestiaryTactics(target);

        int damage = silverSwordAttack;

        if (target instanceof FlyingMonster) damage += 30;
        if (target instanceof SpectralPhantom) damage += 40;
        if (target instanceof RegeneratingMonster) damage += 80;

        int before = target.getHp();
        target.receiveDamage(damage);

        int actualDamage = before - target.getHp();

        System.out.println("[СРІБНИЙ МЕЧ] Завдано "
                + actualDamage + " шкоди!");

        return actualDamage;
    }

    @Override
    public String toString() {
        return name + " | Школа Вовка | Срібний меч: "
                + silverSwordAttack + " ATK";
    }
}

public class Task5WitcherBestiaryAndMutagenSim {

    public static void main(String[] args) {

        WitcherHunter geralt =
                new WitcherHunter("Ґеральт із Рівії", 220);

        AbstractMonster[] contracts = {
            new RoyalGriffin(),
            new Noonwraith(),
            new HigherVampire(),
            new AncientLeshen()
        };

        System.out.println("=== ВІДЬМАК 3: ПОЛІМОРФНЕ ПОЛЮВАННЯ ===");
        System.out.println(geralt);

        int completed = 0;

        for (int i = 0; i < contracts.length; i++) {
            AbstractMonster monster = contracts[i];

            System.out.println("\n--- КОНТРАКТ №" + (i + 1) + " ---");
            System.out.println(monster);
            System.out.println(monster.getBattleCry());
            System.out.println("Атака монстра: "
                    + monster.calculateMonsterAttack());

            int turn = 1;

            while (monster.isAlive()) {
                System.out.println("\nРаунд " + turn++);

                geralt.executeSilverStrike(monster);
                System.out.println(monster);

                if (monster.isAlive()
                        && monster instanceof RegeneratingMonster rm) {
                    System.out.println("Відновлено HP: "
                            + rm.regenerateHealth());
                }
            }

            completed++;
            System.out.println("Контракт виконано!");
        }

        System.out.println("\n=== ПІДСУМОК ПОЛЮВАННЯ ===");
        System.out.println("Виконано контрактів: "
                + completed + "/" + contracts.length);
    }
}
