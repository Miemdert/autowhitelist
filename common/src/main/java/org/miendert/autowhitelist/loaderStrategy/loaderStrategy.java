package org.miendert.autowhitelist.loaderStrategy;

public interface loaderStrategy {
    public void printLog(String text, LoggerStates state);
    public String getLocalisedText(String key);
}
