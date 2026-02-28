package services;

public enum WeatherIcon {
    CLEAR("☀️"),
    CLOUDS("☁️"),
    RAIN("🌧️"),
    SNOW("❄️"),
    THUNDER("⛈️"),
    DRIZZLE("🌦️"),
    MIST("🌫️"),
    DEFAULT("⛅");

    private final String icon;

    WeatherIcon(String icon) { this.icon = icon; }

    public String getIcon() { return icon; }

    public static String getIconForDescription(String desc) {
        if (desc == null) return DEFAULT.getIcon();

        String lowerDesc = desc.toLowerCase();
        if (lowerDesc.contains("clair") || lowerDesc.contains("soleil")) return CLEAR.getIcon();
        if (lowerDesc.contains("nuage")) return CLOUDS.getIcon();
        if (lowerDesc.contains("pluie")) return RAIN.getIcon();
        if (lowerDesc.contains("neige")) return SNOW.getIcon();
        if (lowerDesc.contains("orage")) return THUNDER.getIcon();
        if (lowerDesc.contains("bruine")) return DRIZZLE.getIcon();
        if (lowerDesc.contains("brouillard") || lowerDesc.contains("brume")) return MIST.getIcon();
        return DEFAULT.getIcon();
    }
}