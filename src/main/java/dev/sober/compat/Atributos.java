package dev.sober.compat;

import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;

/** Substitui AttributeModifiersComponent.applyOperations. */
public final class Atributos {
    private Atributos() {
    }

    public static double aplicar(AttributeModifiersComponent componente, RegistryEntry<EntityAttribute> atributo,
                                 double base, EquipmentSlot espaco) {
        double[] total = {base};
        componente.applyModifiers(espaco, (qual, mod) -> {
            if (qual.equals(atributo)) {
                total[0] += mod.operation() == EntityAttributeModifier.Operation.ADD_VALUE ? mod.value()
                    : mod.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE ? mod.value() * base
                    : mod.value() * total[0];
            }
        });
        return total[0];
    }
}
