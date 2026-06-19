package net.bastty.hitboxes.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

public class BasttyModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("Bastty Hitboxes"))
                    .setSavingRunnable(BasttyHitboxesConfig::save);

            ConfigEntryBuilder entry = builder.entryBuilder();
            ConfigCategory general = builder.getOrCreateCategory(Text.literal("Bastty Settings"));

            general.addEntry(entry.startBooleanToggle(Text.literal("Enabled"), BasttyHitboxesConfig.INSTANCE.enabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.enabled = value)
                    .build());

            general.addEntry(entry.startBooleanToggle(Text.literal("Recolour F3+B Hitboxes"), BasttyHitboxesConfig.INSTANCE.recolourVanillaHitboxes)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.recolourVanillaHitboxes = value)
                    .build());

            general.addEntry(entry.startBooleanToggle(Text.literal("Always Show Hitboxes"), BasttyHitboxesConfig.INSTANCE.alwaysShowHitboxes)
                    .setDefaultValue(false)
                    .setTooltip(Text.literal("Shows Bastty hitboxes even when F3+B is off."))
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.alwaysShowHitboxes = value)
                    .build());

            general.addEntry(entry.startFloatField(Text.literal("Hitbox Thickness"), BasttyHitboxesConfig.INSTANCE.hitboxThickness)
                    .setDefaultValue(2.0f)
                    .setMin(0.25f)
                    .setMax(10.0f)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.hitboxThickness = value)
                    .build());

            general.addEntry(entry.startStrField(Text.literal("Enemy Colour"), BasttyHitboxesConfig.INSTANCE.enemyHex)
                    .setDefaultValue("#FF5555")
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.enemyHex = value)
                    .build());

            general.addEntry(entry.startStrField(Text.literal("Ally Colour"), BasttyHitboxesConfig.INSTANCE.allyHex)
                    .setDefaultValue("#00AAAA")
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.allyHex = value)
                    .build());

            general.addEntry(entry.startStrField(Text.literal("Nation Colour"), BasttyHitboxesConfig.INSTANCE.nationHex)
                    .setDefaultValue("#0066FF")
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.nationHex = value)
                    .build());

            general.addEntry(entry.startStrField(Text.literal("Town Colour"), BasttyHitboxesConfig.INSTANCE.townHex)
                    .setDefaultValue("#55FF55")
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.townHex = value)
                    .build());

            general.addEntry(entry.startStrField(Text.literal("Neutral Colour"), BasttyHitboxesConfig.INSTANCE.neutralHex)
                    .setDefaultValue("#FFAA00")
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.neutralHex = value)
                    .build());

            general.addEntry(entry.startBooleanToggle(Text.literal("Cache Last Known Relation"), BasttyHitboxesConfig.INSTANCE.cacheFallback)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.cacheFallback = value)
                    .build());

            general.addEntry(entry.startBooleanToggle(Text.literal("Fuzzy Colour Matching"), BasttyHitboxesConfig.INSTANCE.fuzzyMatching)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.fuzzyMatching = value)
                    .build());

            general.addEntry(entry.startIntField(Text.literal("Fuzzy Threshold"), BasttyHitboxesConfig.INSTANCE.fuzzyThreshold)
                    .setDefaultValue(95)
                    .setMin(0)
                    .setMax(255)
                    .setSaveConsumer(value -> BasttyHitboxesConfig.INSTANCE.fuzzyThreshold = value)
                    .build());

            return builder.build();
        };
    }
}
