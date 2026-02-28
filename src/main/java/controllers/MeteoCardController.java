package controllers;

import entities.Excursion;
import services.OpenWeatherService;
import services.WeatherInfo;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;

public class MeteoCardController implements Initializable {

    @FXML private VBox mainCard;
    @FXML private Label lblExcursion;
    @FXML private Label lblLieu;
    @FXML private Label lblDate;
    @FXML private Label lblCoord;
    @FXML private Label lblStatus;
    @FXML private GridPane weatherGrid;
    @FXML private VBox windBox;
    @FXML private VBox tempMinBox;
    @FXML private VBox tempMaxBox;
    @FXML private HBox tempAvgBox;
    @FXML private Label lblWindValue;
    @FXML private Label lblTempMinValue;
    @FXML private Label lblTempMaxValue;
    @FXML private Label lblTempAvgValue;
    @FXML private Label lblSource;

    private OpenWeatherService weatherService;
    private Excursion currentExcursion;
    private LocalDate currentDate;
    private Timeline loadingAnimation;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        weatherService = new OpenWeatherService();

        // Animation d'entrée de la carte
        animateCardEntrance();
    }

    /**
     * Animation d'entrée de la carte
     */
    private void animateCardEntrance() {
        // État initial
        mainCard.setOpacity(0);
        mainCard.setTranslateY(30);

        // Animation d'apparition
        Timeline entranceTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(mainCard.opacityProperty(), 0),
                        new KeyValue(mainCard.translateYProperty(), 30)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(mainCard.opacityProperty(), 1),
                        new KeyValue(mainCard.translateYProperty(), 0)
                )
        );
        entranceTimeline.setDelay(Duration.millis(100));
        entranceTimeline.play();
    }

    /**
     * Configure l'excursion et charge les données météo
     */
    public void setExcursion(Excursion excursion, LocalDate date) {
        this.currentExcursion = excursion;
        this.currentDate = date;

        updateBasicInfo(excursion, date);
        loadWeatherData();
    }

    /**
     * Met à jour les informations de base
     */
    private void updateBasicInfo(Excursion excursion, LocalDate date) {
        // Animation de texte pour chaque champ
        animateTextChange(lblExcursion, safe(excursion.getNom()));
        animateTextChange(lblLieu, safe(excursion.getLieu()));
        animateTextChange(lblDate, formatDate(date));

        lblCoord.setText("Chargement des coordonnées...");
        lblStatus.setText("⛅ Récupération des données météo...");

        // Démarrer l'animation de chargement
        startLoadingAnimation();
    }

    /**
     * Anime le changement de texte d'un label
     */
    private void animateTextChange(Label label, String newText) {
        // Animation de fondu
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), label);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        fadeOut.setOnFinished(e -> {
            label.setText(newText);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(150), label);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });

        fadeOut.play();
    }

    /**
     * Démarre l'animation de chargement
     */
    private void startLoadingAnimation() {
        // Animation de pulsation pour les indicateurs
        loadingAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(windBox.opacityProperty(), 0.6),
                        new KeyValue(tempMinBox.opacityProperty(), 0.6),
                        new KeyValue(tempMaxBox.opacityProperty(), 0.6),
                        new KeyValue(tempAvgBox.opacityProperty(), 0.6),
                        new KeyValue(windBox.scaleXProperty(), 0.95),
                        new KeyValue(windBox.scaleYProperty(), 0.95),
                        new KeyValue(tempMinBox.scaleXProperty(), 0.95),
                        new KeyValue(tempMinBox.scaleYProperty(), 0.95),
                        new KeyValue(tempMaxBox.scaleXProperty(), 0.95),
                        new KeyValue(tempMaxBox.scaleYProperty(), 0.95),
                        new KeyValue(tempAvgBox.scaleXProperty(), 0.98),
                        new KeyValue(tempAvgBox.scaleYProperty(), 0.98)
                ),
                new KeyFrame(Duration.millis(800),
                        new KeyValue(windBox.opacityProperty(), 1.0),
                        new KeyValue(tempMinBox.opacityProperty(), 1.0),
                        new KeyValue(tempMaxBox.opacityProperty(), 1.0),
                        new KeyValue(tempAvgBox.opacityProperty(), 1.0),
                        new KeyValue(windBox.scaleXProperty(), 1.0),
                        new KeyValue(windBox.scaleYProperty(), 1.0),
                        new KeyValue(tempMinBox.scaleXProperty(), 1.0),
                        new KeyValue(tempMinBox.scaleYProperty(), 1.0),
                        new KeyValue(tempMaxBox.scaleXProperty(), 1.0),
                        new KeyValue(tempMaxBox.scaleYProperty(), 1.0),
                        new KeyValue(tempAvgBox.scaleXProperty(), 1.0),
                        new KeyValue(tempAvgBox.scaleYProperty(), 1.0)
                )
        );
        loadingAnimation.setCycleCount(Timeline.INDEFINITE);
        loadingAnimation.setAutoReverse(true);
        loadingAnimation.play();
    }

    /**
     * Arrête l'animation de chargement
     */
    private void stopLoadingAnimation() {
        if (loadingAnimation != null) {
            loadingAnimation.stop();
        }

        // Reset des propriétés
        windBox.setOpacity(1.0);
        tempMinBox.setOpacity(1.0);
        tempMaxBox.setOpacity(1.0);
        tempAvgBox.setOpacity(1.0);
        windBox.setScaleX(1.0);
        windBox.setScaleY(1.0);
        tempMinBox.setScaleX(1.0);
        tempMinBox.setScaleY(1.0);
        tempMaxBox.setScaleX(1.0);
        tempMaxBox.setScaleY(1.0);
        tempAvgBox.setScaleX(1.0);
        tempAvgBox.setScaleY(1.0);
    }

    /**
     * Charge les données météo depuis l'API
     */
    private void loadWeatherData() {
        String city = extractMainCity(currentExcursion.getLieu());

        weatherService.geocodeCity(city)
                .thenCompose(coords -> {
                    // Animation de confirmation pour les coordonnées
                    javafx.application.Platform.runLater(() -> {
                        animateTextChange(lblCoord, String.format("%.5f, %.5f", coords[0], coords[1]));
                    });
                    return weatherService.getForecastForDate(coords[0], coords[1], currentDate);
                })
                .thenAccept(this::updateWeatherInfo)
                .exceptionally(this::handleError);
    }

    /**
     * Met à jour l'interface avec les informations météo
     */
    private void updateWeatherInfo(WeatherInfo info) {
        javafx.application.Platform.runLater(() -> {
            // Arrêter l'animation de chargement
            stopLoadingAnimation();

            // Animer le badge météo
            animateBadgeUpdate(info.getSummary());

            // Animer les indicateurs avec un délai progressif
            animateValueUpdate(lblWindValue, String.format("%.0f", info.getWind()), "km/h", 0);
            animateValueUpdate(lblTempMinValue, String.format("%.0f°", info.getTempMin()), "", 150);
            animateValueUpdate(lblTempMaxValue, String.format("%.0f°", info.getTempMax()), "", 300);
            animateValueUpdate(lblTempAvgValue, String.format("%.0f°", info.getTemp()), "", 450);

            // Animation pour la source
            animateSourceUpdate(info.getSource());
        });
    }

    /**
     * Anime la mise à jour du badge météo
     */
    private void animateBadgeUpdate(String newText) {
        // Animation de rotation et fondu
        RotateTransition rotate = new RotateTransition(Duration.millis(400), lblStatus);
        rotate.setFromAngle(0);
        rotate.setToAngle(360);
        rotate.setCycleCount(1);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), lblStatus);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), lblStatus);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        // Séquencer les animations
        fadeOut.setOnFinished(e -> {
            lblStatus.setText(newText);
            fadeIn.play();
        });

        ParallelTransition parallel = new ParallelTransition(rotate, fadeOut);
        parallel.play();
    }

    /**
     * Anime la mise à jour d'une valeur avec effet de "compteur"
     */
    private void animateValueUpdate(Label label, String newValue, String unit, long delay) {
        PauseTransition pause = new PauseTransition(Duration.millis(delay));
        pause.setOnFinished(e -> {
            // Animation de scale
            ScaleTransition scale = new ScaleTransition(Duration.millis(300), label);
            scale.setFromX(1);
            scale.setFromY(1);
            scale.setToX(1.5);        // Retour à la taille normale, pas plus petit
            scale.setToY(1.5);        // Retour à la taille normale, pas plus petit

            scale.setCycleCount(2);
            scale.setAutoReverse(true);

            // Animation de couleur via Timeline
            Timeline colorTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(label.styleProperty(), "-fx-text-fill: #1e293b;")
                    ),
                    new KeyFrame(Duration.millis(150),
                            new KeyValue(label.styleProperty(), "-fx-text-fill: #3a4f8c; -fx-font-weight: 900;")
                    ),
                    new KeyFrame(Duration.millis(300),
                            new KeyValue(label.styleProperty(), "-fx-text-fill: #1e293b; -fx-font-weight: 800;")
                    )
            );

            // Mise à jour du texte
            String displayValue = unit.isEmpty() ? newValue : newValue + " " + unit;
            label.setText(displayValue);

            // Jouer les animations en parallèle
            ParallelTransition parallel = new ParallelTransition(scale, colorTimeline);
            parallel.play();
        });
        pause.play();
    }

    /**
     * Anime la mise à jour de la source
     */
    private void animateSourceUpdate(String source) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), lblSource);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        fadeOut.setOnFinished(e -> {
            lblSource.setText("Source: " + source);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), lblSource);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });

        fadeOut.play();
    }

    /**
     * Gère les erreurs de chargement
     */
    private Void handleError(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null) root = root.getCause();

        String errorMsg = root.getMessage();
        if (errorMsg == null || errorMsg.isBlank()) errorMsg = "Erreur inconnue";

        final String finalErrorMsg = errorMsg;
        javafx.application.Platform.runLater(() -> {
            // Arrêter l'animation de chargement
            stopLoadingAnimation();

            // Animation d'erreur (secousses)
            Timeline errorShake = new Timeline(
                    new KeyFrame(Duration.millis(50), new KeyValue(lblStatus.translateXProperty(), 10)),
                    new KeyFrame(Duration.millis(100), new KeyValue(lblStatus.translateXProperty(), -10)),
                    new KeyFrame(Duration.millis(150), new KeyValue(lblStatus.translateXProperty(), 7)),
                    new KeyFrame(Duration.millis(200), new KeyValue(lblStatus.translateXProperty(), -7)),
                    new KeyFrame(Duration.millis(250), new KeyValue(lblStatus.translateXProperty(), 3)),
                    new KeyFrame(Duration.millis(300), new KeyValue(lblStatus.translateXProperty(), -3)),
                    new KeyFrame(Duration.millis(350), new KeyValue(lblStatus.translateXProperty(), 0))
            );
            errorShake.setCycleCount(1);
            errorShake.play();

            // Mise à jour des textes d'erreur
            lblStatus.setText("❌ " + finalErrorMsg);
            lblStatus.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-border-color: #fecaca;");

            // Désactiver les animations sur les indicateurs
            windBox.setOpacity(0.5);
            tempMinBox.setOpacity(0.5);
            tempMaxBox.setOpacity(0.5);
            tempAvgBox.setOpacity(0.5);
        });
        return null;
    }

    /**
     * Extrait la ville principale du lieu
     */
    private String extractMainCity(String lieu) {
        String s = safe(lieu);
        if (s.contains(",")) s = s.split(",")[0].trim();
        if (s.contains(" et ")) s = s.split(" et ")[0].trim();
        if (s.isBlank()) s = "Tunis";
        return s;
    }

    /**
     * Méthode safe pour éviter les null
     */
    private String safe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Formate la date en français
     */
    private String formatDate(LocalDate date) {
        if (date == null) return "Date non définie";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
        return date.format(formatter);
    }

    /**
     * Animation supplémentaire : faire briller les indicateurs
     */
    private void addSparkleEffect() {
        Timeline sparkle = new Timeline(
                new KeyFrame(Duration.millis(1000),
                        new KeyValue(windBox.effectProperty(), null),
                        new KeyValue(tempMinBox.effectProperty(), null),
                        new KeyValue(tempMaxBox.effectProperty(), null),
                        new KeyValue(tempAvgBox.effectProperty(), null)
                )
        );
        sparkle.setCycleCount(2);
        sparkle.play();
    }


}