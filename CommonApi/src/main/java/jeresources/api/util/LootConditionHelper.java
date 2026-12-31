package jeresources.api.util;

import jeresources.api.conditionals.Conditional;
import jeresources.api.drop.LootDrop;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class LootConditionHelper {
    public static void applyCondition(LootItemCondition condition, LootDrop lootDrop) {
        if (condition instanceof LootItemKilledByPlayerCondition) {
            lootDrop.addConditional(Conditional.playerKill);
        } else if (condition instanceof LootItemRandomChanceCondition randomChance) {
            if (randomChance.chance() instanceof ConstantValue chance)
                lootDrop.chance *= chance.getFloat(null);
        } else if (condition instanceof LootItemRandomChanceWithEnchantedBonusCondition enchantedChance) {
            lootDrop.chance *= enchantedChance.unenchantedChance();
            lootDrop.addConditional(Conditional.affectedByLooting);
        } else if (condition instanceof LootItemBlockStatePropertyCondition) {
            /*
            for (EntityProperty property : ((EntityHasProperty) condition).properties) {
                if (property instanceof Fire)
                    lootDrop.addConditional(Conditional.burning);
            }
            */
        }
    }
}
