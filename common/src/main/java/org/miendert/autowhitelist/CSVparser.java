package org.miendert.autowhitelist;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.miendert.autowhitelist.loaderStrategy.LoggerStates;
import org.miendert.autowhitelist.loaderStrategy.loaderStrategy;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class CSVparser {
    loaderStrategy loader;

    public CSVparser(loaderStrategy loader) {
        this.loader = loader;
    }

    public List<String> parseCSV(URI tableAddress){
        URL url ;
        List<String> processedStrings = new ArrayList<>();

        try {
            url = tableAddress.toURL();
        } catch (MalformedURLException e) {
            loader.printLog(loader.getLocalisedText("urlexception"), LoggerStates.ERROR);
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
            loader.printLog(loader.getLocalisedText("ioexception"), LoggerStates.ERROR);
            return null;
        } catch (CsvValidationException e) {
            loader.printLog(loader.getLocalisedText("csvexception"), LoggerStates.ERROR);
            return null;
        }
    }
}
