package jeresources.api.util;

import jeresources.api.conditionals.Conditional;
import jeresources.api.drop.LootDrop;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue;

public class LootConditionHelper {
    public static void applyCondition(LootItemCondition condition, LootDrop lootDrop) {
        if (condition instanceof LootItemKilledByPlayerCondition) {
            lootDrop.addConditional(Conditional.playerKill);
        } else if (condition instanceof LootItemRandomChanceCondition randomChance) {
            if (randomChance.chance().value() instanceof ConstantValue chance)
                lootDrop.chance *= chance.getFloat(null);
        } else if (condition instanceof LootItemRandomChanceWithEnchantedBonusCondition enchantedChance) {
            lootDrop.chance *= enchantedChance.unenchantedChance();
            lootDrop.addConditional(Conditional.affectedByLooting);
        }
    }
}
