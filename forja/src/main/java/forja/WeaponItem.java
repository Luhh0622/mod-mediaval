package forja;

import net.minecraft.component.type.*;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import java.util.List;

public class WeaponItem extends ToolItem {
    public final Kind kind;

    public WeaponItem(Kind kind, Metal metal, Item.Settings settings) {
        super(metal.tool, settings.attributeModifiers(modifiers(kind, metal.tool)));
        this.kind = kind;
    }

    private static AttributeModifiersComponent modifiers(Kind k, ToolMaterial m) {
        var b = AttributeModifiersComponent.builder();
        add(b, EntityAttributes.GENERIC_ATTACK_DAMAGE, Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                k.damage + m.getAttackDamage(), EntityAttributeModifier.Operation.ADD_VALUE);
        add(b, EntityAttributes.GENERIC_ATTACK_SPEED, Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                k.speed, EntityAttributeModifier.Operation.ADD_VALUE);
        if (k.reach != 0) add(b, EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, Identifier.of("forja", "reach"),
                k.reach, EntityAttributeModifier.Operation.ADD_VALUE);
        if (k.move != 0) add(b, EntityAttributes.GENERIC_MOVEMENT_SPEED, Identifier.of("forja", "weight"),
                k.move, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        return b.build();
    }

    private static void add(AttributeModifiersComponent.Builder b, RegistryEntry<EntityAttribute> a,
                            Identifier id, double v, EntityAttributeModifier.Operation op) {
        b.add(a, new EntityAttributeModifier(id, v, op), AttributeModifierSlot.MAINHAND);
    }

    @Override
    public float getBonusAttackDamage(Entity target, float base, DamageSource source) {
        if (!(source.getAttacker() instanceof PlayerEntity p) || !(target instanceof LivingEntity t)) return 0;
        boolean charged = Charge.of(p) > 0.9f;
        return switch (kind) {
            case MARTILLO -> charged ? base * Math.min(t.getArmor(), 20) * 0.02f : 0;
            case DAGA -> {
                Vec3d facing = Vec3d.fromPolar(0, t.bodyYaw);
                Vec3d toPlayer = p.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize();
                yield charged && facing.dotProduct(toPlayer) < -0.5 ? base * 0.8f : 0;
            }
            case LANZA -> {
                if (p.distanceTo(t) < 2.0f) yield -base * 0.4f;
                Vec3d motion = new Vec3d(t.getX() - t.prevX, 0, t.getZ() - t.prevZ);
                Vec3d toPlayer = p.getPos().subtract(t.getPos()).multiply(1, 0, 1).normalize();
                yield charged && motion.dotProduct(toPlayer) > 0.05 ? base * 0.5f : 0;
            }
            case ESTOQUE -> charged && Charge.rested(p) ? base * 0.5f : 0;
            default -> 0;
        };
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof PlayerEntity p && Charge.of(p) > 0.9f) {
            if (kind == Kind.HACHA) {
                target.addStatusEffect(new StatusEffectInstance(Forja.SUNDER, 80, 0), p);
            }
            if (kind == Kind.MANDOBLE) {
                var near = p.getWorld().getNonSpectatingEntities(LivingEntity.class, target.getBoundingBox().expand(2, 0.5, 2));
                for (LivingEntity e : near) {
                    if (e == p || e == target || p.isTeammate(e) || p.distanceTo(e) > 4.5f) continue;
                    if (e instanceof net.minecraft.entity.passive.TameableEntity pet && pet.isOwner(p)) continue;
                    if (e instanceof net.minecraft.entity.decoration.ArmorStandEntity) continue;
                    e.damage(p.getDamageSources().playerAttack(p), 4.0f);
                }
            }
        }
        return true;
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.damage(kind == Kind.HACHA ? 2 : 1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext ctx, List<Text> tip, TooltipType type) {
        tip.add(Text.translatable("ability.forja." + kind.id).formatted(Formatting.GOLD));
    }
}
