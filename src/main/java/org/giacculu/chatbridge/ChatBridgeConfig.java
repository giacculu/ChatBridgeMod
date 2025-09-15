package org.giacculu.chatbridge;

import net.minecraftforge.common.ForgeConfigSpec;

public class ChatBridgeConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // --- Discord Webhooks ---
    public static final ForgeConfigSpec.ConfigValue<String> CHAT_WEBHOOK;
    public static final ForgeConfigSpec.ConfigValue<String> JOIN_WEBHOOK;
    public static final ForgeConfigSpec.ConfigValue<String> QUIT_WEBHOOK;
    public static final ForgeConfigSpec.ConfigValue<String> COMMAND_WEBHOOK;
    public static final ForgeConfigSpec.ConfigValue<String> CONSOLE_WEBHOOK;
    public static final ForgeConfigSpec.ConfigValue<String> DEATH_WEBHOOK;

    // --- Message Formats ---
    public static final ForgeConfigSpec.ConfigValue<String> CHAT_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> JOIN_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> QUIT_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> CONSOLE_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> COMMAND_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> DEATH_FORMAT;

    static {
        BUILDER.push("Discord Webhooks");

        CHAT_WEBHOOK       = BUILDER.comment("Webhook for chat messages")
                .define("chatWebhook", "");
        JOIN_WEBHOOK = BUILDER.comment("Webhook for join messages")
                .define("joinWebhook", "");
        QUIT_WEBHOOK = BUILDER.comment("Webhook for quit messages")
                .define("quitWebhook", "");
        COMMAND_WEBHOOK    = BUILDER.comment("Webhook for player command messages")
                .define("commandWebhook", "");
        CONSOLE_WEBHOOK    = BUILDER.comment("Webhook for console messages")
                .define("consoleWebhook", "");
        DEATH_WEBHOOK      = BUILDER.comment("Webhook for death messages")
                .define("deathWebhook", "");

        BUILDER.pop();

        BUILDER.push("Message Formats");

        CHAT_FORMAT    = BUILDER.comment("Format for chat messages. Variables: %player%, %message%")
                .define("chatFormat", "**%player%:** %message%");
        JOIN_FORMAT    = BUILDER.comment("Format for join messages. Variables: %player%")
                .define("joinFormat", "✅ **%player%** has joined the server!");
        QUIT_FORMAT    = BUILDER.comment("Format for quit messages. Variables: %player%")
                .define("quitFormat", "❌ **%player%** has left the server!");
        CONSOLE_FORMAT = BUILDER.comment("Format for console messages. Variables: %message%")
                .define("consoleFormat", "🖥️ [Console]: %message%");
        COMMAND_FORMAT = BUILDER.comment("Format for command messages. Variables: %player%, %message%")
                .define("commandFormat", "⌨️ [Command] **%player%**: %message%");
        DEATH_FORMAT   = BUILDER.comment("Format for death messages. Variables: %player%, %message%")
                .define("deathFormat", "💀 %message%");

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
