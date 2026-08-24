package org.miendert.autowhitelist.loaderStrategy;

import org.slf4j.Logger;
import org.miendert.localize.Localize;



public class FabricStrategy implements loaderStrategy {

    private final Logger LOGGER;
    private final Localize localize;

    public FabricStrategy(Logger logger, Localize localize) {
        this.LOGGER = logger;
        this.localize = localize;
    }

    @Override
    public String getLocalisedText(String key) {
        return localize.getText(key);
    }

    @Override
    public void printLog(String text, LoggerStates state) {
        switch (state) {
            case INFO:
                LOGGER.info(text);
                break;
            case WARN:
                LOGGER.warn(text);
                break;
            case DEBUG:
                LOGGER.debug(text);
                break;
            case ERROR:
                LOGGER.error(text);
                break;
        }
    }

}
