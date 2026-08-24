package org.miendert.autowhitelist;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.miendert.autowhitelist.loaderStrategy.LoggerStates;
import org.miendert.autowhitelist.loaderStrategy.loaderStrategy;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class MojangAPIHandler {
    private loaderStrategy loader;
    HttpClient client = HttpClient.newHttpClient();
    ObjectMapper mapper = new ObjectMapper();

    public MojangAPIHandler(loaderStrategy loader) {
        this.loader = loader;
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
                loader.printLog(loader.getLocalisedText("apiunknown") + response.statusCode(), LoggerStates.WARN);
            }
        } catch (
                IOException | IllegalArgumentException | InterruptedException e) {
            loader.printLog(loader.getLocalisedText("apierror") + e.getMessage(), LoggerStates.ERROR);
        }
        return null;
    }
}
