package dungeonforge.damage;

public class DefenseStep implements DamageStep {

    @Override
    public int apply(Hit hit, int amount) { return amount - hit.defender().getDefense(); }
}
