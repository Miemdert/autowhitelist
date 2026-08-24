package org.miendert.autowhitelist;


import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteListEntry;
import org.miendert.autowhitelist.loaderStrategy.*;
import org.miendert.localize.Localize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;


import java.net.URI;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Autowhitelist implements ModInitializer {

    private final Logger LOGGER = LoggerFactory.getLogger("autowhitelist");
    private Localize localize;
    private loaderStrategy loader;
    private CSVparser parser;
    private MojangAPIHandler mojangAPIHandler;
    private MinecraftServer minecraftServer;
    private CommandSourceStack source;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Map<String, Boolean> fetchedPlayers = new HashMap<>();

    //insert your spreadsheet's url here
    private URI uri = URI.create("");

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            minecraftServer = server;
            source = minecraftServer.createCommandSourceStack()
                    .withPermission(PermissionSet.ALL_PERMISSIONS)
                    .withSuppressedOutput();
            startTask();
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            minecraftServer = null;
        });

        CommandRegistrationCallback.EVENT.register((CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) -> {
            dispatcher.register(
                    Commands.literal("autowhitelist")
                            .then(Commands.literal("fetch")
                                    .executes((CommandContext<CommandSourceStack> context) -> AutowhitelistCommands.fetchWhitelist(context, this))
                            )
                            .then(Commands.literal("lang")
                                    .then(Commands.argument("value", StringArgumentType.string()))
                                    .executes((CommandContext<CommandSourceStack> context) -> AutowhitelistCommands.dummyCommand(context, this))
                            )
                            .executes((CommandContext<CommandSourceStack> context) -> AutowhitelistCommands.dummyCommand(context, this))
            );
        });

        initializeLocalize();

        loader = new FabricStrategy(LOGGER, localize);
        parser = new CSVparser(loader);
        mojangAPIHandler = new MojangAPIHandler(loader);
    }

    public void initializeLocalize() {
        localize = Localize.newBuilder()
                .setLocale("en")
                .setLogger(LOGGER)
                .setModName("autowhitelist")
                .setFilePath("locales")
                .addReplacement("usage", "info.commandusage")
                .addReplacement("sfetch", "info.startfetching")
                .addReplacement("lreloaded", "info.langreloaded")
                .addReplacement("laerror", "error.langerror")
                .addReplacement("ul", "error.unknownlocale")
                .addReplacement("laset", "error.localealreadyset")
                .addReplacement("ffetch", "info.finishedfetching")
                .addReplacement("apiunknown", "warning.api.unknownreturncode")
                .addReplacement("apierror", "warning.api.errorconnecting")
                .addReplacement("ioexception", "warning.ioexception")
                .addReplacement("urlexception", "warning.urlexception")
                .addReplacement("csvexception", "warning.csvvalidationexception")
                .addReplacement("alreadyin", "info.user.alreadyinwhitelist")
                .addReplacement("addprem", "info.user.addedaspremium")
                .addReplacement("add", "info.user.added")
                .build();
    }

    public void addToWhitelist(Map<String, Boolean> playerList) {
        playerList.forEach((n, b) -> {
            if (b) {
                minecraftServer.getCommands().performPrefixedCommand(source, "whitelist add " + n);
                LOGGER.info("{}{}", n, localize.getText("addprem"));
            } else {
                minecraftServer.getPlayerList().getWhiteList().add(new UserWhiteListEntry(NameAndId.createOffline(n)));
                LOGGER.info("{}{}", n, localize.getText("add"));
            }
        });
    }

    public void fetchWhitelist(boolean showAlreadyAdded) {
        List<String> collectedNames = Arrays.asList(minecraftServer.getPlayerList().getWhiteListNames());
        List<String> processedStrings = parser.parseCSV(uri);

        if (processedStrings == null) return;

        for (String name : processedStrings) {

            String playerUUID = mojangAPIHandler.getPremiumUUID(name);

            if (collectedNames.contains(name)) {
                if (showAlreadyAdded) {
                    LOGGER.warn(localize.getText("alreadyin"));
                }
                continue;
            }

            if (playerUUID != null) {
                fetchedPlayers.put(name, true);
            } else {
                fetchedPlayers.put(name, false);
            }

            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        new Thread() {
            @Override
            public void run() {
                addToWhitelist(fetchedPlayers);
            }
        }.start();
    }

    public void startTask() {
        scheduler.scheduleAtFixedRate(() -> {
            LOGGER.info(localize.getText("sfetch"));
            fetchWhitelist(false);
            LOGGER.info(localize.getText("ffetch"));
        }, 0, 20, TimeUnit.MINUTES);
    }

    public Localize getLocalize() {
        return localize;
    }

}
