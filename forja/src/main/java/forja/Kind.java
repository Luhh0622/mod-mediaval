package forja;

public enum Kind {
    MANDOBLE("mandoble", 6, -3.0f, 0.5, -0.08, 4, 2, 2),
    MARTILLO("martillo", 6, -3.2f, 0.0, -0.10, 5, 3, 1),
    LANZA("lanza", 3, -2.8f, 1.5, 0.0, 1, 3, 1),
    DAGA("daga", 1, -1.4f, -0.5, 0.0, 1, 1, 1),
    HACHA("hacha", 5, -3.0f, 0.0, -0.04, 3, 2, 1),
    ESTOQUE("estoque", 2, -2.4f, 0.25, 0.0, 2, 1, 2);

    public final String id;
    public final int damage, metal, sticks, leather;
    public final float speed;
    public final double reach, move;

    Kind(String id, int damage, float speed, double reach, double move, int metal, int sticks, int leather) {
        this.id = id; this.damage = damage; this.speed = speed; this.reach = reach; this.move = move;
        this.metal = metal; this.sticks = sticks; this.leather = leather;
    }
}
