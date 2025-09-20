package net.nullvoid.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.nullvoid.Item.ModItems;
import org.jetbrains.annotations.NotNull;

public class ModToolTiers {





        public static final Tier SAPPHIRE = new Tier() {
            @Override
            public int getUses() {
                return 1500; // durability
            }

            @Override
            public float getSpeed() {
                return 8.0f; // mining speed
            }

            @Override
            public float getAttackDamageBonus() {
                return 3.0f; // base attack damage
            }

            @Override
            public int getLevel() {
                return 3; // mining level (like diamond)
            }

            @Override
            public int getEnchantmentValue() {
                return 20; // enchantability
            }

            @Override
            public @NotNull Ingredient getRepairIngredient() {
                return Ingredient.of(ModItems.SAPPHIRE.get());
            }
        };
    }

