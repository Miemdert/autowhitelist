package org.miendert.autowhitelist;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jspecify.annotations.NonNull;
import org.miendert.localize.Localize;

import java.time.Duration;
import java.util.*;

public final class Autowhitelist extends JavaPlugin implements CommandExecutor {
    HttpClient client = HttpClient.newHttpClient();
    ObjectMapper mapper = new ObjectMapper();
    Localize localize;

    Map<String, Boolean> fetchedPlayers = new HashMap<>();

    //Insert link to your spreadsheet here

    URI uri = URI.create("");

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

    public String getPremiumUUID(String nickname){
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.mojang.com/minecraft/profile/lookup/name/" + nickname))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .header("Accept", "application/json")
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if(response.statusCode() == 404 || response.statusCode()==204){
                return null;
            }
            if(response.statusCode() == 200){
                UUIDpost post = mapper.readValue(response.body(), UUIDpost.class);
                String rawUuid = post.getId();
                return rawUuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
            } else {
                getLogger().warning(localize.getText("apiunknown") + response.statusCode());
            }
        } catch (
               IOException | IllegalArgumentException | InterruptedException e) {
           getLogger().warning(localize.getText("apierror") + e.getMessage());
        }
        return null;
    }

    public List<String> parseCSV(URI tableAddress){
        URL url ;
        List<String> processedStrings = new ArrayList<>();

        try {
            url = tableAddress.toURL();
        } catch (MalformedURLException e) {
            getLogger().warning(localize.getText("urlexception") + e.getMessage());
            return null;
        }

        try(CSVReader reader = new CSVReader(new InputStreamReader(url.openStream()))){
            String[] header = reader.readNext();
            String[] line = reader.readNext();

            while(line!= null){
                if(line.length < 2){
                    line=reader.readNext();
                    continue;
                }

                String name = line[1].toLowerCase();
                processedStrings.add(name);
                line=reader.readNext();
            }
            return processedStrings;

        }catch (IOException e){
            getLogger().warning(localize.getText("ioexception") + e.getMessage());
            return null;
        } catch (CsvValidationException e) {
            getLogger().warning(localize.getText("csvexception") + e.getMessage());
            return null;
        }
    }

    public void fetchWhitelist(boolean showAlreadyAdded) {
        List<String> collectedNames = getNicknames(Bukkit.getWhitelistedPlayers());
        List<String> processedStrings = parseCSV(uri);

        if(processedStrings==null) return;

        for(String name : processedStrings) {

            String playerUUID = getPremiumUUID(name);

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
