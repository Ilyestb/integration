package controllers;

import entities.Excursion;
import entities.GuideLocal;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import services.ServiceExcursion;
import services.ServiceGuideLocal;


import javafx.concurrent.Task;


import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;




public class ExcursionBackController {

    @FXML private FlowPane excursionsContainer;
    @FXML private Label lblNoExcursions;

    @FXML private TextField tfNom, tfLieu, tfDuree, tfPrix, tfImage;
    @FXML private TextArea tfDescription;
    @FXML private DatePicker dpDateDebut;

    @FXML private ComboBox<GuideLocal> cbGuide;

    @FXML private ImageView imagePreview;
    @FXML private VBox previewContainer;

    @FXML private Button btnAjouter;
    @FXML private Button btnAnnuler;

    @FXML private ScrollPane formScroll;
    @FXML private VBox formPanel;

    @FXML private ProgressIndicator piGen;


    private final ServiceExcursion serviceExcursion = new ServiceExcursion();
    private final ServiceGuideLocal serviceGuide = new ServiceGuideLocal();

    private final Map<Integer, GuideLocal> guideById = new HashMap<>();


    private final HuggingFaceImageService imageService = new HuggingFaceImageService();




    private Excursion selectedExcursion = null;

    // ------------------------------------------------------------------ //
    @FXML
    public void initialize() {
        initGuideCombo();     // remplit cbGuide + guideById
        //setAddMode();
        chargerExcursions();
        formScroll.setVisible(false);
        formScroll.setManaged(false);
    }

    // ------------------------------------------------------------------ //
    private void setAddMode() {
        selectedExcursion = null;
        btnAjouter.setText("➕ Ajouter");
        clearFields();
    }

    @FXML
    public void afficherFormulaire() {
        formScroll.setVisible(true);
        formScroll.setManaged(true);
        setAddMode(); // remet en mode ajout
    }

    private void setEditMode() {
        btnAjouter.setText("✏️ Modifier");
    }

    // ------------------------------------------------------------------ //
    private void initGuideCombo() {
        try {
            List<GuideLocal> guides = serviceGuide.recuperer();

            cbGuide.getItems().setAll(guides);

            guideById.clear();
            for (GuideLocal g : guides) {
                guideById.put(g.getIdGuide(), g);
            }
            cbGuide.setVisibleRowCount(4);  // 👈 seulement 5 éléments visibles


            cbGuide.setConverter(new StringConverter<GuideLocal>() {
                @Override
                public String toString(GuideLocal g) {
                    if (g == null) return "";
                    return formatGuideFull(g);
                }
                @Override
                public GuideLocal fromString(String s) { return null; }
            });

            cbGuide.setCellFactory(list -> new ListCell<GuideLocal>() {

                @Override
                protected void updateItem(GuideLocal g, boolean empty) {
                    super.updateItem(g, empty);

                    if (empty || g == null) {
                        setText(null);
                        setGraphic(null);
                    } else {

                        VBox container = new VBox(4);
                        container.getStyleClass().add("guide-item-container");

                        Label nom = new Label("🧑 " + g.getNom());
                        nom.getStyleClass().add("guide-item-nom");

                        Label info = new Label("🌍 " + g.getLangue() + "   ⭐ " + g.getExperience() + " ans");
                        info.getStyleClass().add("guide-item-info");

                        Label contact = new Label("📱 " + g.getContact());
                        contact.getStyleClass().add("guide-item-contact");

                        Label dispo = new Label(
                                g.isDisponibilite() ? "🟢 Disponible" : "🔴 Indisponible"
                        );
                        dispo.getStyleClass().add(
                                g.isDisponibilite()
                                        ? "guide-item-dispo-ok"
                                        : "guide-item-dispo-no"
                        );

                        container.getChildren().addAll(nom, info, contact, dispo);

                        setGraphic(container);
                        setText(null);
                    }
                }
            });



            cbGuide.setButtonCell(new ListCell<GuideLocal>() {
                @Override
                protected void updateItem(GuideLocal g, boolean empty) {
                    super.updateItem(g, empty);

                    if (empty || g == null) {
                        setText(null);
                        setGraphic(null);
                    } else {

                        Label simple = new Label("🧑 " + g.getNom());
                        simple.getStyleClass().add("guide-selected-item");

                        setGraphic(simple);
                        setText(null);
                    }
                }
            });


        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les guides : " + e.getMessage());
        }
    }

    private String formatGuideFull(GuideLocal g) {
        String dispo = g.isDisponibilite() ? "🟢 Disponible" : "🔴 Indisponible";
        return "🧑 " + g.getNom()
                + " | 🌍 " + g.getLangue()
                + " | ⭐ " + g.getExperience() + " ans"
                + " | 📞 " + g.getContact()
                + " | " + dispo;
    }

    // ------------------------------------------------------------------ //
    @FXML
    public void chargerExcursions() {
        try {
            // si guides changent, on garde la map à jour
            initGuideCombo();

            List<Excursion> excursions = serviceExcursion.recuperer();
            excursionsContainer.getChildren().clear();

            if (excursions == null || excursions.isEmpty()) {
                lblNoExcursions.setVisible(true);
                lblNoExcursions.setManaged(true);
                return;
            }

            lblNoExcursions.setVisible(false);
            lblNoExcursions.setManaged(false);

            for (Excursion e : excursions) {
                excursionsContainer.getChildren().add(createExcursionCard(e));
            }

        } catch (SQLException e) {
            showAlert("Erreur chargement", "Impossible de charger les excursions : " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ //
    private VBox createExcursionCard(Excursion e) {
        VBox card = new VBox(10);
        card.getStyleClass().add("excursion-card");
        card.setPrefWidth(400);

        // IMAGE
        ImageView imageView = new ImageView();
        imageView.setFitHeight(150);
        imageView.setFitWidth(250);
        imageView.setPreserveRatio(true);
        imageView.getStyleClass().add("card-image");
        try {
            if (e.getImage() != null && !e.getImage().isEmpty()) {
                Image image = new Image(e.getImage(), 250, 150, true, true);
                if (!image.isError()) imageView.setImage(image);
                else setDefaultImage(imageView);
            } else {
                setDefaultImage(imageView);
            }
        } catch (Exception ex) {
            setDefaultImage(imageView);
        }

        // TITRE & LIEU
        Label titleLabel = new Label(e.getNom());
        titleLabel.getStyleClass().add("card-title");
        titleLabel.setWrapText(true);

        Label lieuLabel = new Label("📍 " + e.getLieu());
        lieuLabel.getStyleClass().add("card-lieu");
        lieuLabel.setWrapText(true);

        // DURÉE & PRIX
        HBox infoBox = new HBox(70);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        Label dureeLabel = new Label("⏳ " + e.getDuree() + " h");
        dureeLabel.getStyleClass().add("card-duree");

        Label prixLabel = new Label(String.format("💰 %.2f DT", e.getPrix()));
        prixLabel.getStyleClass().add("card-prix");

        infoBox.getChildren().addAll(dureeLabel, prixLabel);

        // DESCRIPTION TRONQUÉE
        String description = e.getDescription();
        if (description != null && description.length() > 80) description = description.substring(0, 77) + "...";
        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("card-description");
        descLabel.setWrapText(true);

        // ✅ GUIDE DETAILS au lieu de l'ID
        GuideLocal guide = guideById.get(e.getIdGuide());
        String guideText = (guide != null)
                ? "    \uD83E\uDDD1\u200D\uD83D\uDCBC " + guide.getNom() + "     |     📞 " + guide.getContact()
                : "\uD83E\uDDD1\u200D\uD83D\uDCBC  Guide introuvable (ID=" + e.getIdGuide() + ")";

        Label guideLabel = new Label(guideText);
        guideLabel.getStyleClass().add("card-guide");
        guideLabel.setWrapText(true);


        // DATE
        Label dateLabel = new Label("📅 " + formatDate(e.getDateDebut()));
        dateLabel.getStyleClass().add("card-date");
        dateLabel.setWrapText(true);

        // ================= ACTIONS =================
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);
        actions.getStyleClass().add("guide-actions-minimal");

        // 🔵 Bouton Modifier
        Button btnEdit = new Button("✏ Modifier");
        btnEdit.getStyleClass().addAll("guide-btn-minimal-edit", "edit");

        // empêcher le clic de déclencher la sélection de la carte
        btnEdit.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, ev -> ev.consume());

        btnEdit.setOnAction(ev -> {
            ouvrirFormulaireModification(e);
        });

        // 🔴 Bouton Supprimer
        Button btnDelete = new Button("🗑 Supprimer");
        btnDelete.getStyleClass().addAll("guide-btn-minimal", "delete");

        btnDelete.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, ev -> ev.consume());
        btnDelete.setOnAction(ev -> supprimerDepuisCarte(e));

        actions.getChildren().addAll(btnEdit, btnDelete);
        card.getChildren().addAll(
                imageView,
                titleLabel,
                lieuLabel,
                infoBox,
                descLabel,
                guideLabel,
                dateLabel,
                actions
        );



        return card;
    }

    // ------------------------------------------------------------------ //
    private void supprimerDepuisCarte(Excursion e) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'excursion");
        confirm.setContentText("Voulez-vous vraiment supprimer '" + e.getNom() + "' ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    serviceExcursion.supprimer(e);
                    chargerExcursions();

                    if (selectedExcursion == e) setAddMode();

                    showAlert("Succès", "Excursion supprimée !");
                } catch (SQLException ex) {
                    showAlert("Erreur suppression", ex.getMessage());
                }
            }
        });
    }

    // ------------------------------------------------------------------ //
    private void selectExcursion(Excursion excursion) {
        selectedExcursion = excursion;

        tfNom.setText(excursion.getNom());
        tfLieu.setText(excursion.getLieu());
        tfDuree.setText(String.valueOf(excursion.getDuree()));
        tfPrix.setText(String.valueOf(excursion.getPrix()));
        tfDescription.setText(excursion.getDescription());
        dpDateDebut.setValue(excursion.getDateDebut() != null ? LocalDate.parse(excursion.getDateDebut()) : null);

        tfImage.setText(excursion.getImage());
        previewImage(excursion.getImage());

        selectGuideInCombo(excursion.getIdGuide());
    }

    private void selectGuideInCombo(int idGuide) {
        GuideLocal g = guideById.get(idGuide);
        if (g != null) cbGuide.getSelectionModel().select(g);
        else cbGuide.getSelectionModel().clearSelection();
    }

    // ------------------------------------------------------------------ //
    private boolean validateFields() {
        String nom = tfNom.getText().trim();
        String lieu = tfLieu.getText().trim();
        String duree = tfDuree.getText().trim();
        String prix = tfPrix.getText().trim();
        String description = tfDescription.getText().trim();
        String image = tfImage.getText().trim();
        LocalDate dateDebut = dpDateDebut.getValue();
        GuideLocal guide = cbGuide.getValue();

        if (nom.isEmpty() || lieu.isEmpty() || duree.isEmpty() || prix.isEmpty()
                || description.isEmpty() || guide == null || dateDebut == null || image.isEmpty()) {
            showAlert("Champs manquants", "Tous les champs doivent être remplis !");
            return false;
        }

        if (nom.length() < 3) { showAlert("Nom invalide", "Le nom doit contenir au moins 3 caractères !"); return false; }
        if (lieu.length() < 3) { showAlert("Lieu invalide", "Le lieu doit contenir au moins 3 caractères !"); return false; }
        if (description.length() < 10) { showAlert("Description invalide", "La description doit contenir au moins 10 caractères !"); return false; }

        int dureeInt;
        try {
            dureeInt = Integer.parseInt(duree);
            if (dureeInt <= 0) { showAlert("Durée invalide", "La durée doit être un entier positif !"); return false; }
        } catch (NumberFormatException e) { showAlert("Durée invalide", "La durée doit être un entier !"); return false; }

        double prixDouble;
        try {
            prixDouble = Double.parseDouble(prix);
            if (prixDouble < 0) { showAlert("Prix invalide", "Le prix doit être un nombre positif !"); return false; }
        } catch (NumberFormatException e) { showAlert("Prix invalide", "Le prix doit être un nombre !"); return false; }

        if (dateDebut.isBefore(LocalDate.now())) {
            showAlert("Date invalide", "La date de début ne peut pas être dans le passé !");
            return false;
        }

        String img = image.toLowerCase().trim();

        // Si c'est encore un prompt (pas une image)
        if (!looksLikeFileOrUrl(img)) {
            showAlert("Image invalide",
                    "Veuillez générer l'image avant d'ajouter l'excursion.");
            return false;
        }

        // Vérifie uniquement l'extension
        if (!img.endsWith(".png") &&
                !img.endsWith(".jpg") &&
                !img.endsWith(".jpeg") &&
                !img.endsWith(".gif") &&
                !img.endsWith(".webp")) {

            showAlert("Image invalide",
                    "L'image doit être PNG, JPG, JPEG, GIF ou WEBP !");
            return false;
        }



        return true;
    }

    // ------------------------------------------------------------------ //
    @FXML
    public void ajouterOuModifierExcursion() {
        if (!validateFields()) return;

        try {
            int guideId = cbGuide.getValue().getIdGuide();

            if (selectedExcursion == null) {
                Excursion excursion = new Excursion(
                        tfNom.getText().trim(),
                        tfLieu.getText().trim(),
                        Integer.parseInt(tfDuree.getText().trim()),
                        Double.parseDouble(tfPrix.getText().trim()),
                        tfDescription.getText().trim(),
                        guideId,
                        dpDateDebut.getValue() != null ? dpDateDebut.getValue().toString() : null,
                        tfImage.getText().trim()
                );

                serviceExcursion.ajouter(excursion);
                showAlert("Succès", "Excursion ajoutée avec succès !");
            } else {
                selectedExcursion.setNom(tfNom.getText().trim());
                selectedExcursion.setLieu(tfLieu.getText().trim());
                selectedExcursion.setDuree(Integer.parseInt(tfDuree.getText().trim()));
                selectedExcursion.setPrix(Double.parseDouble(tfPrix.getText().trim()));
                selectedExcursion.setDescription(tfDescription.getText().trim());
                selectedExcursion.setIdGuide(guideId);
                selectedExcursion.setDateDebut(dpDateDebut.getValue() != null ? dpDateDebut.getValue().toString() : null);
                selectedExcursion.setImage(tfImage.getText().trim());

                serviceExcursion.modifier(selectedExcursion);
                showAlert("Succès", "Excursion modifiée avec succès !");
            }

            chargerExcursions();
            setAddMode();
            formScroll.setVisible(false);
            formScroll.setManaged(false);

        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void ouvrirFormulaireModification(Excursion excursion) {

        selectedExcursion = excursion;

        // remplir champs
        tfNom.setText(excursion.getNom());
        tfLieu.setText(excursion.getLieu());
        tfDuree.setText(String.valueOf(excursion.getDuree()));
        tfPrix.setText(String.valueOf(excursion.getPrix()));
        tfDescription.setText(excursion.getDescription());
        dpDateDebut.setValue(
                excursion.getDateDebut() != null
                        ? LocalDate.parse(excursion.getDateDebut())
                        : null
        );

        tfImage.setText(excursion.getImage());
        previewImage(excursion.getImage());

        selectGuideInCombo(excursion.getIdGuide());

        // changer bouton en mode modifier
        btnAjouter.setText("✏ Modifier");

        // afficher formulaire
        formScroll.setVisible(true);
        formScroll.setManaged(true);
    }

    // ------------------------------------------------------------------ //
    @FXML
    public void annulerModification() {
        setAddMode();
        formScroll.setVisible(false);
        formScroll.setManaged(false);
    }

    // ------------------------------------------------------------------ //
    @FXML
    public void choisirImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            String path = file.toURI().toString();
            tfImage.setText(path);
            previewImage(path);
        }
    }

    private void previewImage(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                Image image = new Image(imagePath, 150, 100, true, true);
                if (!image.isError()) {
                    imagePreview.setImage(image);
                    previewContainer.setVisible(true);
                    previewContainer.setManaged(true);
                    return;
                }
            } catch (Exception ignored) {}
        }
        previewContainer.setVisible(false);
        previewContainer.setManaged(false);
    }

    private void clearFields() {
        tfNom.clear();
        tfLieu.clear();
        tfDuree.clear();
        tfPrix.clear();
        tfDescription.clear();
        dpDateDebut.setValue(null);
        tfImage.clear();
        cbGuide.getSelectionModel().clearSelection();

        previewContainer.setVisible(false);
        previewContainer.setManaged(false);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setDefaultImage(ImageView imageView) {
        imageView.setStyle("-fx-background-color: #bdc3c7; -fx-background-radius: 8;");
        imageView.setImage(null);
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "Date non définie";
        try {
            LocalDate date = LocalDate.parse(dateStr);
            return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return dateStr;
        }
    }


    //---------Hugging Face----------------------//
    @FXML
    public void genererImageDepuisPrompt() {
        String prompt = tfImage.getText() == null ? "" : tfImage.getText().trim();

        if (prompt.isEmpty()) {
            showAlert("Prompt vide", "Écris une description (prompt) dans le champ image.");
            return;
        }

        // Si l'utilisateur a mis une URL/chemin, on preview seulement
        if (looksLikeFileOrUrl(prompt)) {
            previewImage(prompt);
            return;
        }

        setGenUi(true);

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return imageService.generateToFileUri(prompt);
            }
        };

        task.setOnSucceeded(ev -> {
            String fileUri = task.getValue();
            tfImage.setText(fileUri);
            previewImage(fileUri);
            setGenUi(false);
            showAlert("Succès", "Image générée ✅");
        });

        task.setOnFailed(ev -> {
            setGenUi(false);
            Throwable ex = task.getException();

            String msg;
            if (ex == null) msg = "Erreur inconnue";
            else msg = ex.getClass().getName() + " : " + ex.getMessage();

            showAlert("Erreur génération", msg);
            ex.printStackTrace(); // regarde aussi la console IntelliJ
        });


        new Thread(task, "hf-image-gen").start();
    }

    private void setGenUi(boolean generating) {
        if (piGen != null) {
            piGen.setVisible(generating);
            piGen.setManaged(generating);
        }
        btnAjouter.setDisable(generating);
        btnAnnuler.setDisable(generating);
    }

    private boolean looksLikeFileOrUrl(String s) {
        String lower = s.toLowerCase();
        return lower.startsWith("http://")
                || lower.startsWith("https://")
                || lower.startsWith("file:/")
                || lower.matches(".*\\.(png|jpg|jpeg|gif|webp)$");
    }


}
