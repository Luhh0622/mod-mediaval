package forja;

import net.minecraft.entity.player.PlayerEntity;
import java.util.Map;
import java.util.WeakHashMap;

/** Guarda la carga del golpe antes de que el juego la reinicie. */
public final class Charge {
    private record Hit(float charge, long time, boolean rested) {}
    private static final Map<PlayerEntity, Hit> HITS = new WeakHashMap<>();

    public static void record(PlayerEntity p) {
        Hit last = HITS.get(p);
        long now = p.getWorld().getTime();
        HITS.put(p, new Hit(p.getAttackCooldownProgress(0.5f), now, last == null || now - last.time >= 40));
    }
    public static float of(PlayerEntity p) { Hit h = HITS.get(p); return h == null ? 0 : h.charge; }
    public static boolean rested(PlayerEntity p) { Hit h = HITS.get(p); return h != null && h.rested; }
}
