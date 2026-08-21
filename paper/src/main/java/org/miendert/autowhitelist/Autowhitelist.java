package org.miendert.autowhitelist;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.net.URI;
import org.jspecify.annotations.NonNull;
import org.miendert.autowhitelist.loaderStrategy.PaperStrategy;
import org.miendert.localize.Localize;
import java.util.*;

public final class Autowhitelist extends JavaPlugin implements CommandExecutor {
    Localize localize;
   CSVparser parser;
   MojangAPIHandler mojangAPIHandler;

    Map<String, Boolean> fetchedPlayers = new HashMap<>();

    //Insert link to your spreadsheet here

    URI uri = URI.create("https://docs.google.com/spreadsheets/d/1_6aSyAaOrfF-cnEIAF2wufbKETTWzqdLDtdXoRzXXiY/export?format=csv&gid=781607805");

    @Override
    public void onEnable() {

        if(!getDataFolder().exists()) {
            getDataFolder().mkdir();
        }

        if(!new File(getDataFolder(), "locales").exists()) {
            new File(getDataFolder(), "locales").mkdir();
        }

        localize = Localize.newBuilder()
                .setLocale("en")
                .setPlugin(this)
                .setFilePath("locales")
                .addReplacement("usage","info.commandusage")
                .addReplacement("sfetch","info.startfetching")
                .addReplacement("lreloaded","info.langreloaded")
                .addReplacement("laset","error.langerror")
                .addReplacement("ul", "error.unknownlocale")
                .addReplacement("laset", "error.localealreadyset")
                .addReplacement("ffetch","info.finishedfetching")
                .addReplacement("apiunknown","warning.api.unknownreturncode")
                .addReplacement("apierror","warning.api.errorconnecting")
                .addReplacement("ioexception", "warning.ioexception")
                .addReplacement("urlexception", "warning.urlexception")
                .addReplacement("csvexception", "warning.csvvalidationexception")
                .addReplacement("alreadyin", "info.user.alreadyinwhitelist")
                .addReplacement("addprem", "info.user.addedaspremium")
                .addReplacement("add","info.user.added")
                .build();

       if(getCommand("autowhitelist") !=null) {
            getCommand("autowhitelist").setExecutor(this);
        }

        parser = new CSVparser(new PaperStrategy(this, localize));
        mojangAPIHandler = new MojangAPIHandler(new PaperStrategy(this, localize));

        startTask();
    }

    @Override
    public void onDisable() {
        Bukkit.reloadWhitelist();

    }


    public List<String> getNicknames(Set<OfflinePlayer> whitelisted){
       return whitelisted.stream().map(OfflinePlayer::getName).toList();
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command cmd, @NonNull String label, String[] args) {

        if(args.length == 0){
            getLogger().info(localize.getText("usage"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "fetch":
                Bukkit.getScheduler().runTaskAsynchronously(this, () ->{
                    getLogger().info(localize.getText("sfetch"));
                    fetchWhitelist(true);
                    getLogger().info(localize.getText("ffetch"));
                });
            case "lang":
                if(args.length == 2){
                    if(localize.getAvailableLocales().contains(args[1]) || !localize.getSelectedLocale().equals(args[1])){
                        localize.setSelectedLocale(args[1]);
                        Bukkit.getScheduler().runTaskAsynchronously(this, () ->{
                            localize.reload();
                            getLogger().info(localize.getText("lreloaded"));
                        });
                    }else{
                        sender.sendMessage(localize.getText("lerr" +
                                (localize.getSelectedLocale().equals(args[1])?localize.getText("laset"):localize.getText("ul"))));
                    }
                }
        }


        return true;
    }


    public void fetchWhitelist(boolean showAlreadyAdded) {
        List<String> collectedNames = getNicknames(Bukkit.getWhitelistedPlayers());
        List<String> processedStrings = parser.parseCSV(uri);

        if(processedStrings==null) return;

        for(String name : processedStrings) {

            String playerUUID = mojangAPIHandler.getPremiumUUID(name);

            if (collectedNames.contains(name)) {
                if (showAlreadyAdded) {
                    getLogger().warning(localize.getText("alreadyin"));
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

        new BukkitRunnable() {
            @Override
            public void run() {
                addToWhitelist(fetchedPlayers);
                Bukkit.reloadWhitelist();
            }
        }.runTask(this);
    }

    public void addToWhitelist(Map<String, Boolean> playerList){
        playerList.forEach((n,b)->{
            if(b){
                Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "minecraft:whitelist add " + n);
                getLogger().info(n + localize.getText("addprem"));
            }else{
                Bukkit.getOfflinePlayer(n).setWhitelisted(true);
                getLogger().info(n +  localize.getText("add"));
            }
        });
    }

    public void startTask(){
       new BukkitRunnable(){
           @Override
           public void run() {
               getLogger().info(localize.getText("sfetch"));
               fetchWhitelist(false);
               getLogger().info(localize.getText("ffetch"));
           }
       }.runTaskTimerAsynchronously(this,0,24000);
    }


}
