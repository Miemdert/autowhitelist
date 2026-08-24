package org.miendert.autowhitelist.loaderStrategy;

import org.bukkit.plugin.Plugin;
import org.miendert.localize.Localize;

public class PaperStrategy implements loaderStrategy {
    private Plugin plugin;
    private Localize localize;

    public PaperStrategy(Plugin plugin, Localize localize) {
        this.plugin = plugin;
        this.localize = localize;
    }

    @Override
    public void printLog(String text, LoggerStates state) {
        switch (state) {
            case INFO:
                plugin.getComponentLogger().info(text);
                break;
            case WARN:
                plugin.getComponentLogger().warn(text);
            case DEBUG:
                plugin.getComponentLogger().debug(text);
                break;
            case ERROR:
                plugin.getComponentLogger().error(text);

        }

    }

    @Override
    public String getLocalisedText(String key) {
        return localize.getText(key);
    }
}
