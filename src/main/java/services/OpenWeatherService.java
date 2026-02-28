package services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class OpenWeatherService {

    //  Mets ta clé ici (ou mieux: variable d'environnement)
    private static final String API_KEY = "69c0b049f5fdafdae0ea866ee85b7054";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // -------- 1) Geocoding : ville -> lat/lon --------
    public CompletableFuture<double[]> geocodeCity(String city) {
        String q = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = "https://api.openweathermap.org/geo/1.0/direct?q=" + q
                + "&limit=1&appid=" + API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    try {
                        JsonNode arr = mapper.readTree(resp.body());
                        if (!arr.isArray() || arr.size() == 0) {
                            throw new RuntimeException("Lieu introuvable: " + city);
                        }
                        JsonNode first = arr.get(0);
                        double lat = first.get("lat").asDouble();
                        double lon = first.get("lon").asDouble();
                        return new double[]{lat, lon};
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    // -------- 2) Forecast : météo pour une date (5 jours max) --------
    public CompletableFuture<WeatherInfo> getForecastForDate(double lat, double lon, LocalDate date) {

        String url = "https://api.openweathermap.org/data/2.5/forecast?"
                + "lat=" + lat
                + "&lon=" + lon
                + "&units=metric"
                + "&lang=fr"
                + "&appid=" + API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    try {
                        JsonNode root = mapper.readTree(resp.body());
                        JsonNode list = root.get("list");
                        if (list == null || !list.isArray()) {
                            throw new RuntimeException("Réponse météo invalide.");
                        }

                        // OpenWeather forecast = 5 jours / 3h => on filtre par date
                        List<JsonNode> sameDay = new ArrayList<>();
                        for (JsonNode item : list) {
                            String dtTxt = item.get("dt_txt").asText(); // "2026-02-18 12:00:00"
                            if (dtTxt.startsWith(date.toString())) {
                                sameDay.add(item);
                            }
                        }

                        if (sameDay.isEmpty()) {
                            throw new RuntimeException("Date hors plage (OpenWeather = ~5 jours).");
                        }

                        double min = Double.POSITIVE_INFINITY;
                        double max = Double.NEGATIVE_INFINITY;
                        double sum = 0;
                        double windMax = 0;

                        // on prend description de l'entrée la plus proche de 12:00 si possible
                        String summary = null;
                        JsonNode best = sameDay.get(0);
                        for (JsonNode item : sameDay) {
                            JsonNode main = item.get("main");
                            double t = main.get("temp").asDouble();
                            double tMin = main.get("temp_min").asDouble();
                            double tMax = main.get("temp_max").asDouble();
                            min = Math.min(min, tMin);
                            max = Math.max(max, tMax);
                            sum += t;

                            JsonNode wind = item.get("wind");
                            if (wind != null && wind.get("speed") != null) {
                                // m/s => km/h
                                double kmh = wind.get("speed").asDouble() * 3.6;
                                windMax = Math.max(windMax, kmh);
                            }

                            String dtTxt = item.get("dt_txt").asText();
                            if (dtTxt.contains("12:00:00")) best = item;
                        }

                        JsonNode weatherArr = best.get("weather");
                        if (weatherArr != null && weatherArr.isArray() && weatherArr.size() > 0) {
                            summary = weatherArr.get(0).get("description").asText();
                        }
                        if (summary == null) summary = "Météo";

                        double avg = sum / sameDay.size();

                        return new WeatherInfo(
                                "⛅ " + capitalize(summary),
                                avg,
                                min,
                                max,
                                windMax,
                                lat,
                                lon,
                                "OpenWeather"
                        );

                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    private static String capitalize(String s) {
        if (s == null || s.isBlank()) return "";
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

}
