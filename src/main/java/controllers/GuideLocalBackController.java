package controllers;

import entities.GuideLocal;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import services.ServiceGuideLocal;

import java.sql.SQLException;
import java.util.List;

public class GuideLocalBackController {

    @FXML private FlowPane guidesContainer;
    @FXML private Label lblNoGuides;

    @FXML private TextField tfNomGuide;
    @FXML private TextField tfLangue;
    @FXML private TextField tfExperience;
    @FXML private TextField tfContact;
    @FXML private CheckBox cbDisponibilite;

    @FXML private Button btnAjouter;

    private final ServiceGuideLocal serviceGuide = new ServiceGuideLocal();
    private GuideLocal selectedGuide = null;

    // Initialisation de la vue
    @FXML
    public void initialize() {
        setAddMode(); // Mode d'ajout par défaut
        chargerGuides(); // Charger la liste des guides
    }

    // Mode Ajout
    private void setAddMode() {
        selectedGuide = null; // Aucun guide sélectionné pour l'édition
        btnAjouter.setText("➕ Ajouter"); // Le bouton affiche "Ajouter"
        clearFields(); // Vider les champs du formulaire
        clearCardSelection(); // Réinitialiser la sélection des cartes
    }

    // Mode Modification
    private void setEditMode() {
        btnAjouter.setText("✏️ Modifier"); // Le bouton affiche "Modifier"
    }

    // Réinitialiser la sélection des cartes
    private void clearCardSelection() {
        for (Node n : guidesContainer.getChildren()) {
            n.getStyleClass().remove("active"); // Optionnel si tu utilises "active"
        }
    }

    // Sélectionner une carte
    private void selectCard(Node card) {
        clearCardSelection();
        card.getStyleClass().add("active"); // Marquer la carte comme sélectionnée
    }

    // Afficher le formulaire quand on clique sur "Ajouter Guide"
    @FXML
    public void showAddForm() {
        // Accéder directement au ScrollPane en utilisant son ID
        ScrollPane formContainer = (ScrollPane) tfNomGuide.getScene().lookup("#formContainer");

        if (formContainer != null) {
            formContainer.setVisible(true);  // Rendre le formulaire visible
            formContainer.setManaged(true);  // Le gérer comme un composant

            // Passer en mode ajout ou modification selon la situation
            if (selectedGuide == null) {
                setAddMode(); // Mode ajout si aucun guide sélectionné
            } else {
                setEditMode(); // Mode édition si un guide est sélectionné
            }

            tfNomGuide.requestFocus(); // Mettre le focus sur le champ "Nom"
        }
    }

    // Charger les guides dans la vue
    @FXML
    public void chargerGuides() {
        try {
            guidesContainer.getChildren().clear();
            List<GuideLocal> guides = serviceGuide.recuperer();

            if (guides.isEmpty()) {
                lblNoGuides.setVisible(true);
                lblNoGuides.setManaged(true);
                return;
            }

            lblNoGuides.setVisible(false);
            lblNoGuides.setManaged(false);

            for (GuideLocal g : guides) {
                guidesContainer.getChildren().add(createGuideCard(g));
            }

        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Créer la carte pour chaque guide
    private VBox createGuideCard(GuideLocal g) {
        VBox card = new VBox(10);
        card.getStyleClass().add("guide-card");
        card.setPrefWidth(260);

        // --- Header ---
        HBox header = new HBox(10);
        header.getStyleClass().add("guide-header-minimal");

        Label initials = new Label(g.getNom().substring(0, 1).toUpperCase());
        initials.getStyleClass().add("guide-initials-minimal");

        Label name = new Label(g.getNom());
        name.getStyleClass().add("guide-name-minimal");

        header.getChildren().addAll(initials, name);

        // --- Content ---
        VBox content = new VBox(5);
        content.getStyleClass().add("guide-content-minimal");

        Label langue = new Label("\uD83D\uDDE3 " + g.getLangue());
        langue.getStyleClass().add("guide-langue-minimal");

        Label exp = new Label("★ " + g.getExperience() + " ans");
        exp.getStyleClass().add("guide-experience-minimal");

        Label contact = new Label("📞 " + g.getContact());
        contact.getStyleClass().add("guide-contact-minimal");

        Label dispo = new Label(g.isDisponibilite() ? "✔ Disponible" : "✖ Indisponible");
        dispo.getStyleClass().add("guide-badge-minimal");

        if (!g.isDisponibilite()) {
            dispo.getStyleClass().add("indisponible");
        }

        content.getChildren().addAll(langue, exp, contact, dispo);

        // --- Action : boutons Supprimer et Modifier ---
        HBox actions = new HBox(8);
        actions.getStyleClass().add("guide-actions-minimal");

        // --- Bouton Modifier ---
        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.getStyleClass().addAll("guide-btn-minimal", "modify");
        btnModifier.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, e -> e.consume());

        btnModifier.setOnAction(e -> {
            // Afficher le formulaire avec les informations du guide pour modification
            selectedGuide = g;
            remplirChamps(g);  // Remplir le formulaire avec les informations du guide
            setEditMode();     // Passer en mode modification
            showAddForm();     // Afficher le formulaire
        });

        // --- Bouton Supprimer ---
        Button btnDelete = new Button("🗑 Supprimer");
        btnDelete.getStyleClass().addAll("guide-btn-minimal", "delete");
        btnDelete.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, e -> e.consume());

        btnDelete.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation");
            confirm.setHeaderText("Supprimer le guide");
            confirm.setContentText("Voulez-vous vraiment supprimer '" + g.getNom() + "' ?");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        serviceGuide.supprimer(g);
                        showAlert("Succès", "Guide supprimé avec succès !", Alert.AlertType.INFORMATION);
                        chargerGuides();  // Recharger les guides après suppression
                    } catch (SQLException ex) {
                        showAlert("Erreur", ex.getMessage(), Alert.AlertType.ERROR);
                    }
                }
            });
        });

        actions.getChildren().addAll(btnModifier, btnDelete); // Ajouter les 2 boutons à la carte

        card.setOnMouseClicked(event -> {
            selectedGuide = g;
            remplirChamps(g);
            setEditMode();
            selectCard(card);
        });

        card.getChildren().addAll(header, content, actions);
        return card;
    }

    // Remplir les champs du formulaire
    private void remplirChamps(GuideLocal g) {
        tfNomGuide.setText(g.getNom());
        tfLangue.setText(g.getLangue());
        tfExperience.setText(String.valueOf(g.getExperience()));
        tfContact.setText(g.getContact());
        cbDisponibilite.setSelected(g.isDisponibilite());
    }

    // Vider les champs du formulaire
    private void clearFields() {
        tfNomGuide.clear();
        tfLangue.clear();
        tfExperience.clear();
        tfContact.clear();
        cbDisponibilite.setSelected(false);
    }

    // Afficher une alerte
    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // Valider les champs
    private boolean validerChamps() {
        String nom = tfNomGuide.getText().trim();
        String langue = tfLangue.getText().trim();
        String experienceStr = tfExperience.getText().trim();
        String contact = tfContact.getText().trim();

        if (nom.isEmpty() || langue.isEmpty() || experienceStr.isEmpty() || contact.isEmpty()) {
            showAlert("Champs manquants", "Tous les champs doivent être remplis !", Alert.AlertType.WARNING);
            return false;
        }

        if (!nom.matches("[a-zA-Z ]{3,}")) {
            showAlert("Nom invalide", "Le nom doit contenir au moins 3 lettres !", Alert.AlertType.WARNING);
            return false;
        }

        if (!langue.matches("[a-zA-Z ]{2,}")) {
            showAlert("Langue invalide", "La langue doit contenir au moins 2 lettres !", Alert.AlertType.WARNING);
            return false;
        }

        int experience;
        try {
            experience = Integer.parseInt(experienceStr);
            if (experience < 0) {
                showAlert("Expérience invalide", "L'expérience doit être un entier positif !", Alert.AlertType.WARNING);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Expérience invalide", "L'expérience doit être un nombre entier !", Alert.AlertType.WARNING);
            return false;
        }

        if (!contact.matches("^[0-9+\\- ]{6,20}$") && !contact.matches("^.+@.+\\..+$")) {
            showAlert("Contact invalide", "Le contact doit être un numéro valide ou un email !", Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    // Ajouter ou modifier un guide
    @FXML
    public void ajouterOuModifierGuide() {
        if (!validerChamps()) return;

        try {
            if (selectedGuide == null) {
                // AJOUT
                GuideLocal newGuide = new GuideLocal(
                        tfNomGuide.getText().trim(),
                        tfLangue.getText().trim(),
                        Integer.parseInt(tfExperience.getText().trim()),
                        tfContact.getText().trim(),
                        cbDisponibilite.isSelected()
                );

                serviceGuide.ajouter(newGuide);
                showAlert("Succès", "Guide ajouté avec succès !", Alert.AlertType.INFORMATION);
            } else {
                // MODIFICATION
                selectedGuide.setNom(tfNomGuide.getText().trim());
                selectedGuide.setLangue(tfLangue.getText().trim());
                selectedGuide.setExperience(Integer.parseInt(tfExperience.getText().trim()));
                selectedGuide.setContact(tfContact.getText().trim());
                selectedGuide.setDisponibilite(cbDisponibilite.isSelected());

                serviceGuide.modifier(selectedGuide);
                showAlert("Succès", "Guide modifié avec succès !", Alert.AlertType.INFORMATION);
            }

            chargerGuides();
            setAddMode();

        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Annuler l'édition
    @FXML
    public void annulerGuide() {
        // Cacher le formulaire
        ScrollPane formContainer = (ScrollPane) tfNomGuide.getScene().lookup("#formContainer");
        if (formContainer != null) {
            formContainer.setVisible(false);  // Rendre le formulaire invisible
            formContainer.setManaged(false);  // Ne pas gérer le formulaire (l'empêcher de prendre de la place)
        }

        // Réinitialiser le mode d'ajout
        setAddMode();
    }
}