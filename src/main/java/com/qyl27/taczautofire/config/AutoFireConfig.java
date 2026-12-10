package com.qyl27.taczautofire.config;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

public final class AutoFireConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue GLOBAL;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> GLOBAL_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> GLOBAL_WHITELIST;
    public static final ForgeConfigSpec.BooleanValue GLOBAL_EXCLUDE_AUTO;
    public static final ForgeConfigSpec.BooleanValue NBT;
    public static final ForgeConfigSpec.BooleanValue EFFECT;
    public static final ForgeConfigSpec.BooleanValue ATTRIBUTE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> FIRE_INTERVAL_LIMITS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment(
                "Server-authoritative policy for TACZ semi-automatic and burst weapons.",
                "Forge synchronizes this value to clients when they join the world.",
                "When GLOBAL is true, every eligible TACZ gun can fire continuously and the other settings are ignored,",
                "unless the global blacklist, whitelist, or GLOBAL_EXCLUDE_AUTO rules change the result.",
                "Global rule priority is: blacklist, then whitelist, then GLOBAL_EXCLUDE_AUTO."
        );
        GLOBAL = builder.comment("Allow all TACZ semi-automatic and burst weapons.")
                .define("GLOBAL", true);
        GLOBAL_BLACKLIST = builder.comment(
                        "Gun IDs denied when GLOBAL is true. This has the highest priority.",
                        "Use complete TACZ IDs such as tacz:ak47. If an ID is in both lists, the blacklist wins.")
                .defineList("GLOBAL_BLACKLIST", List.of(),
                        entry -> entry instanceof String
                                && ((String) entry).indexOf(':') > 0
                                && ResourceLocation.tryParse((String) entry) != null);
        GLOBAL_WHITELIST = builder.comment(
                        "Gun IDs allowed when GLOBAL is true, before GLOBAL_EXCLUDE_AUTO is evaluated.",
                        "Use complete TACZ IDs such as tacz:ak47. These entries override GLOBAL_EXCLUDE_AUTO.")
                .defineList("GLOBAL_WHITELIST", List.of(),
                        entry -> entry instanceof String
                                && ((String) entry).indexOf(':') > 0
                                && ResourceLocation.tryParse((String) entry) != null);
        GLOBAL_EXCLUDE_AUTO = builder.comment(
                        "When GLOBAL is true, exclude TACZ guns whose configured fire mode list contains AUTO.",
                        "This only prevents GLOBAL from making their SEMI or BURST modes continuous; native AUTO remains unchanged.")
                .define("GLOBAL_EXCLUDE_AUTO", true);
        NBT = builder.comment("Allow weapons whose root ItemStack tag contains {AUTOallow:1b}.")
                .define("NBT", true);
        EFFECT = builder.comment("Allow players carrying the tacz_autofire:autofire effect.")
                .define("EFFECT", true);
        ATTRIBUTE = builder.comment(
                        "Allow players whose tacz_autofire:autofire attribute value is greater than zero.",
                        "The attribute is syncable so the client can evaluate it, e.g. set via /attribute.")
                .define("ATTRIBUTE", true);
        FIRE_INTERVAL_LIMITS = builder.comment(
                        "Minimum interval between two shots, per gun ID, in milliseconds.",
                        "Entries use the form gun_id=milliseconds, for example [\"tacz:glock_18c=300\"].",
                        "The special entry \"*=milliseconds\" is the fallback for every gun without its own entry.",
                        "A configured interval can only slow a gun down; values shorter than the gun's own TACZ RPM have no effect.",
                        "Because TACZ validates shots with the same value, the limit also applies to the server, not just to client prediction.",
                        "This setting is independent of GLOBAL: it applies to every TACZ gun, including native automatic ones.")
                .defineList("FIRE_INTERVAL_LIMITS", List.of(),
                        FireIntervalLimits::isValidEntry);
        SPEC = builder.build();
    }

    private AutoFireConfig() {
    }
}
