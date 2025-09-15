package org.giacculu.chatbridge;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import javax.net.ssl.HttpsURLConnection;
import java.io.OutputStream;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

@Mod(ChatBridge.MODID)
public class ChatBridge {
    public static final String MODID = "chatbridge";
    private static final Logger LOGGER = LogUtils.getLogger();

    // Config values (verranno caricati da ChatBridgeConfig.java)
    private static String chatWebhookUrl;
    private static String joinWebhookUrl;
    private static String quitWebhookUrl;
    private static String deathWebhookUrl;
    private static String commandWebhookUrl;
    private static String consoleWebhookUrl;

    private static String chatFormat;
    private static String joinFormat;
    private static String quitFormat;
    private static String deathFormat;
    private static String commandFormat;

    public ChatBridge() {
        // Registra il file di configurazione
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(this::onConfigLoad);
        net.minecraftforge.fml.ModLoadingContext.get()
                .registerConfig(ModConfig.Type.COMMON, ChatBridgeConfig.SPEC);

        // Registra gli eventi
        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("ChatBridge mod loaded!");
    }

    private void onConfigLoad(ModConfigEvent event) {
        chatWebhookUrl   = ChatBridgeConfig.CHAT_WEBHOOK.get();
        joinWebhookUrl   = ChatBridgeConfig.JOIN_WEBHOOK.get();
        quitWebhookUrl   = ChatBridgeConfig.QUIT_WEBHOOK.get();
        deathWebhookUrl  = ChatBridgeConfig.DEATH_WEBHOOK.get();
        commandWebhookUrl = ChatBridgeConfig.COMMAND_WEBHOOK.get();
        consoleWebhookUrl = ChatBridgeConfig.CONSOLE_WEBHOOK.get();

        chatFormat   = ChatBridgeConfig.CHAT_FORMAT.get();
        joinFormat   = ChatBridgeConfig.JOIN_FORMAT.get();
        quitFormat   = ChatBridgeConfig.QUIT_FORMAT.get();
        deathFormat  = ChatBridgeConfig.DEATH_FORMAT.get();
        commandFormat = ChatBridgeConfig.COMMAND_FORMAT.get();
    }

    // Evento chat
    @SubscribeEvent
    public void onPlayerChat(ServerChatEvent event) {
        String msg = chatFormat
                .replace("%player%", event.getUsername())
                .replace("%message%", event.getMessage().getString());
        sendToDiscord(chatWebhookUrl, msg);
    }

    // Join
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        String msg = joinFormat.replace("%player%", event.getEntity().getName().getString());
        sendToDiscord(joinWebhookUrl, msg);
    }

    // Quit
    @SubscribeEvent
    public void onPlayerQuit(PlayerEvent.PlayerLoggedOutEvent event) {
        String msg = quitFormat.replace("%player%", event.getEntity().getName().getString());
        sendToDiscord(quitWebhookUrl, msg);
    }

    // Death
    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() == null || event.getEntity().level().isClientSide) return;

        // Controlla se è un player o entità con nome personalizzato
        boolean isPlayer = event.getEntity() instanceof net.minecraft.world.entity.player.Player;
        boolean hasCustomName = event.getEntity().getCustomName() != null;
        if (!isPlayer && !hasCustomName) return;

        // Nome dell'entità principale
        String entityName = isPlayer
                ? event.getEntity().getName().getString()
                : event.getEntity().getCustomName().getString();

        // Ottieni il messaggio di morte locale già costruito da Minecraft
        String deathMsg = event.getSource().getLocalizedDeathMessage(event.getEntity()).getString();

        String msg = deathFormat
                .replace("%player%", entityName)
                .replace("%message%", deathMsg);

        sendToDiscord(deathWebhookUrl, msg);
    }


    // Comandi
    @SubscribeEvent
    public void onCommand(CommandEvent commandEvent) {
        String raw = commandEvent.getParseResults().getReader().getString(); // il comando completo
        String playerName;
        String url = commandWebhookUrl;

        if (commandEvent.getParseResults().getContext().getSource().getEntity() != null) {
            playerName = commandEvent.getParseResults().getContext().getSource().getEntity().getName().getString();
        } else {
            playerName = "Console";
            url = consoleWebhookUrl;
        }

        String msg = commandFormat
                .replace("%player%", playerName)
                .replace("%message%", raw);

        sendToDiscord(url, msg);
    }


    // --- Invio messaggi a Discord ---
    private void sendToDiscord(String webhookUrl, String message) {
        if (webhookUrl == null || webhookUrl.isEmpty()) return;

        CompletableFuture.runAsync(() -> {
            try {
                URL url = new URL(webhookUrl);
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.addRequestProperty("Content-Type", "application/json");
                connection.addRequestProperty("User-Agent", "Minecraft-ChatBridge-Mod");
                connection.setDoOutput(true);
                connection.setRequestMethod("POST");

                String jsonPayload = "{\"content\":\"" + message.replace("\"", "\\\"") + "\"}";

                try (OutputStream stream = connection.getOutputStream()) {
                    stream.write(jsonPayload.getBytes());
                }

                connection.getInputStream().close();
                connection.disconnect();
            } catch (Exception e) {
                LOGGER.error("Failed to send message to Discord: {}", e.getMessage());
            }
        });
    }
}
