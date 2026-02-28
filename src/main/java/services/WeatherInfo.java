package services;

public class WeatherInfo {
    private final String summary;
    private final double temp;
    private final double tempMin;
    private final double tempMax;
    private final double wind;
    private final double lat;
    private final double lon;
    private final String source;
    private final String weatherIcon;

    public WeatherInfo(String summary, double temp, double tempMin, double tempMax, double wind, double lat, double lon, String source) {
        this.summary = summary;
        this.temp = temp;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.wind = wind;
        this.lat = lat;
        this.lon = lon;
        this.source = source;
        this.weatherIcon = WeatherIcon.getIconForDescription(summary);
    }

    // Getters
    public String getSummary() { return summary; }
    public double getTemp() { return temp; }
    public double getTempMin() { return tempMin; }
    public double getTempMax() { return tempMax; }
    public double getWind() { return wind; }
    public double getLat() { return lat; }
    public double getLon() { return lon; }
    public String getSource() { return source; }
    public String getWeatherIcon() { return weatherIcon; }

    // Méthode utilitaire pour obtenir l'affichage complet
    public String getDisplaySummary() {
        return weatherIcon + " " + summary;
    }
}