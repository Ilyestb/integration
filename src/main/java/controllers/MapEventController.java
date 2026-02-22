package controllers;

import entities.Event;
import services.ServiceEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class MapEventController implements Initializable {

    @FXML
    private WebView mapWebView;

    private WebEngine webEngine;
    private ServiceEvent serviceEvent = new ServiceEvent();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        webEngine = mapWebView.getEngine();
        loadMap();
    }

    private void loadMap() {
        try {
            List<Event> events = serviceEvent.getAllEvents();
            String html = buildMapHtml(events);
            webEngine.loadContent(html);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String buildMapHtml(List<Event> events) {
        StringBuilder markers = new StringBuilder();

        for (Event event : events) {
            String lieu = event.getLieu().replace("'", "\\'").replace("\n", " ");
            String titre = event.getTitre().replace("'", "\\'");
            String statut = event.getStatut() != null ? event.getStatut() : "";
            String date = event.getDateEvent() != null ? event.getDateEvent().toString() : "N/A";
            double prix = event.getPrix();

            // Couleur selon statut
            String color;
            if ("active".equalsIgnoreCase(statut)) {
                color = "#4caf50";
            } else if ("inactive".equalsIgnoreCase(statut)) {
                color = "#f44336";
            } else {
                color = "#7b9ef0";
            }

            // On utilise Nominatim pour géocoder le lieu (via JS fetch dans le HTML)
            markers.append(String.format(
                    "geocodeAndAddMarker('%s', '%s', '%s', '%s', %.2f, '%s');\n",
                    lieu, lieu, titre, date, prix, color
            ));
        }

        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "  <meta charset='utf-8'/>\n" +
                "  <title>Event Map</title>\n" +
                "  <link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>\n" +
                "  <script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>\n" +
                "  <style>\n" +
                "    * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "    body { font-family: 'Segoe UI', sans-serif; background: #0f1117; }\n" +
                "    #map { width: 100%; height: 100vh; }\n" +
                "    .custom-popup .leaflet-popup-content-wrapper {\n" +
                "      background: #16181f;\n" +
                "      color: #e8e8f0;\n" +
                "      border: 1px solid #2a2d3a;\n" +
                "      border-radius: 10px;\n" +
                "      box-shadow: 0 4px 20px rgba(0,0,0,0.5);\n" +
                "    }\n" +
                "    .custom-popup .leaflet-popup-tip { background: #16181f; }\n" +
                "    .popup-titre { font-size: 15px; font-weight: 700; color: #7b9ef0; margin-bottom: 6px; }\n" +
                "    .popup-lieu { font-size: 12px; color: #8890aa; margin-bottom: 4px; }\n" +
                "    .popup-info { font-size: 12px; color: #d0d4e8; margin-bottom: 2px; }\n" +
                "    .popup-prix { font-size: 14px; font-weight: 700; color: #c9a96e; margin-top: 6px; }\n" +
                "    .loading-info { position: absolute; top: 10px; right: 10px; z-index: 1000;\n" +
                "      background: #16181f; color: #8890aa; padding: 8px 14px;\n" +
                "      border-radius: 8px; border: 1px solid #2a2d3a; font-size: 12px; }\n" +
                "  </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div id='map'></div>\n" +
                "  <div class='loading-info' id='loadingInfo'>📍 Chargement des événements...</div>\n" +
                "  <script>\n" +
                "    var map = L.map('map', {\n" +
                "      center: [33.8869, 9.5375],\n" +  // Centre Tunisie
                "      zoom: 6\n" +
                "    });\n" +
                "\n" +
                "    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "      attribution: '© OpenStreetMap contributors',\n" +
                "      maxZoom: 19\n" +
                "    }).addTo(map);\n" +
                "\n" +
                "    var markers = [];\n" +
                "    var geocodeQueue = [];\n" +
                "    var geocodeIndex = 0;\n" +
                "\n" +
                "    function createMarkerIcon(color) {\n" +
                "      return L.divIcon({\n" +
                "        className: '',\n" +
                "        html: '<div style=\"width:18px;height:18px;background:' + color + ';border-radius:50%;border:3px solid white;box-shadow:0 2px 8px rgba(0,0,0,0.5);\"></div>',\n" +
                "        iconSize: [18, 18],\n" +
                "        iconAnchor: [9, 9],\n" +
                "        popupAnchor: [0, -12]\n" +
                "      });\n" +
                "    }\n" +
                "\n" +
                "    function geocodeAndAddMarker(lieu, displayLieu, titre, date, prix, color) {\n" +
                "      geocodeQueue.push({lieu, displayLieu, titre, date, prix, color});\n" +
                "    }\n" +
                "\n" +
                "    function processQueue() {\n" +
                "      if (geocodeIndex >= geocodeQueue.length) {\n" +
                "        document.getElementById('loadingInfo').textContent = '✦ ' + geocodeQueue.length + ' événement(s) affiché(s)';\n" +
                "        if (markers.length > 0) {\n" +
                "          var group = L.featureGroup(markers);\n" +
                "          map.fitBounds(group.getBounds().pad(0.3));\n" +
                "        }\n" +
                "        return;\n" +
                "      }\n" +
                "      var item = geocodeQueue[geocodeIndex];\n" +
                "      var url = 'https://nominatim.openstreetmap.org/search?format=json&q=' + encodeURIComponent(item.lieu) + '&limit=1';\n" +
                "\n" +
                "      fetch(url, { headers: { 'Accept-Language': 'fr' } })\n" +
                "        .then(r => r.json())\n" +
                "        .then(data => {\n" +
                "          if (data && data.length > 0) {\n" +
                "            var lat = parseFloat(data[0].lat);\n" +
                "            var lon = parseFloat(data[0].lon);\n" +
                "            var marker = L.marker([lat, lon], { icon: createMarkerIcon(item.color) }).addTo(map);\n" +
                "            var popupHtml = '<div>' +\n" +
                "              '<div class=\"popup-titre\">📅 ' + item.titre + '</div>' +\n" +
                "              '<div class=\"popup-lieu\">📍 ' + item.displayLieu + '</div>' +\n" +
                "              '<div class=\"popup-info\">🗓 ' + item.date + '</div>' +\n" +
                "              '<div class=\"popup-prix\">' + item.prix.toFixed(2) + ' TND</div>' +\n" +
                "              '</div>';\n" +
                "            marker.bindPopup(popupHtml, { className: 'custom-popup' });\n" +
                "            markers.push(marker);\n" +
                "          }\n" +
                "          geocodeIndex++;\n" +
                "          setTimeout(processQueue, 1100);\n" +  // Respecter rate limit Nominatim (1 req/s)
                "        })\n" +
                "        .catch(err => {\n" +
                "          console.error('Geocode error:', err);\n" +
                "          geocodeIndex++;\n" +
                "          setTimeout(processQueue, 1100);\n" +
                "        });\n" +
                "    }\n" +
                "\n" +
                "    // Ajouter les événements depuis Java\n" +
                markers.toString() +
                "\n" +
                "    // Démarrer le géocodage\n" +
                "    processQueue();\n" +
                "  </script>\n" +
                "</body>\n" +
                "</html>";
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/listevent.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mapWebView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}