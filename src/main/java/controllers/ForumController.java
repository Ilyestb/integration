package controllers;

import entities.ForumPost;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import services.ServiceForumCommentaire;
import services.ServiceForumPost;
import utils.BadWordsFilter;

import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ForumController implements Initializable {

    @FXML
    private TextField searchField;
    @FXML
    private VBox annoncesContainer;
    @FXML
    private VBox discussionsContainer;

    // Nouveaux éléments pour les filtres
    @FXML
    private DatePicker dateDebutPicker;
    @FXML
    private DatePicker dateFinPicker;
    @FXML
    private ComboBox<String> periodeCombo;
    @FXML
    private ToggleGroup alphabetGroup;
    @FXML
    private Button btnFiltreLettreA;
    @FXML
    private Button btnFiltreLettreB;
    @FXML
    private Button btnFiltreLettreC;
    @FXML
    private Button btnFiltreLettreD;
    @FXML
    private Button btnFiltreLettreE;
    @FXML
    private Button btnFiltreLettreF;
    @FXML
    private Button btnFiltreLettreG;
    @FXML
    private Button btnFiltreLettreH;
    @FXML
    private Button btnFiltreLettreI;
    @FXML
    private Button btnFiltreLettreJ;
    @FXML
    private Button btnFiltreLettreK;
    @FXML
    private Button btnFiltreLettreL;
    @FXML
    private Button btnFiltreLettreM;
    @FXML
    private Button btnFiltreLettreN;
    @FXML
    private Button btnFiltreLettreO;
    @FXML
    private Button btnFiltreLettreP;
    @FXML
    private Button btnFiltreLettreQ;
    @FXML
    private Button btnFiltreLettreR;
    @FXML
    private Button btnFiltreLettreS;
    @FXML
    private Button btnFiltreLettreT;
    @FXML
    private Button btnFiltreLettreU;
    @FXML
    private Button btnFiltreLettreV;
    @FXML
    private Button btnFiltreLettreW;
    @FXML
    private Button btnFiltreLettreX;
    @FXML
    private Button btnFiltreLettreY;
    @FXML
    private Button btnFiltreLettreZ;
    @FXML
    private Button btnFiltreLettreAll;
    @FXML
    private Label filtreStatsLabel;
    @FXML
    private Button btnEffacerFiltres;

    private ServiceForumPost servicePost;
    private ServiceForumCommentaire serviceCommentaire;
    private int currentUserId = 1;
    private String currentUserEmail = "user@example.com";

    // Variables pour les filtres
    private String selectedLetter = null;
    private LocalDate dateDebut = null;
    private LocalDate dateFin = null;
    private List<ForumPost> allPosts;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        servicePost = new ServiceForumPost();
        serviceCommentaire = new ServiceForumCommentaire();

        // Initialiser les composants de filtre
        initializeFilters();

        // Charger les données
        loadForumData();
    }

    private void initializeFilters() {
        // Initialiser le ComboBox des périodes
        periodeCombo.getItems().addAll("Aujourd'hui", "Cette semaine", "Ce mois", "Cette année");
        periodeCombo.setOnAction(e -> handlePeriodeFilter());

        // Ajouter des listeners pour les DatePicker
        dateDebutPicker.setOnAction(e -> {
            dateDebut = dateDebutPicker.getValue();
            periodeCombo.setValue(null);
            applyFilters();
        });

        dateFinPicker.setOnAction(e -> {
            dateFin = dateFinPicker.getValue();
            periodeCombo.setValue(null);
            applyFilters();
        });

        // Initialiser les boutons de filtre alphabétique
        initializeLetterButtons();

        // Bouton effacer les filtres
        btnEffacerFiltres.setOnAction(e -> clearFilters());
    }

    private void initializeLetterButtons() {
        // Liste de tous les boutons de lettres
        Button[] letterButtons = {
                btnFiltreLettreA, btnFiltreLettreB, btnFiltreLettreC, btnFiltreLettreD,
                btnFiltreLettreE, btnFiltreLettreF, btnFiltreLettreG, btnFiltreLettreH,
                btnFiltreLettreI, btnFiltreLettreJ, btnFiltreLettreK, btnFiltreLettreL,
                btnFiltreLettreM, btnFiltreLettreN, btnFiltreLettreO, btnFiltreLettreP,
                btnFiltreLettreQ, btnFiltreLettreR, btnFiltreLettreS, btnFiltreLettreT,
                btnFiltreLettreU, btnFiltreLettreV, btnFiltreLettreW, btnFiltreLettreX,
                btnFiltreLettreY, btnFiltreLettreZ, btnFiltreLettreAll
        };

        for (Button btn : letterButtons) {
            btn.setOnAction(e -> {
                // Réinitialiser le style de tous les boutons
                for (Button b : letterButtons) {
                    b.getStyleClass().remove("active-letter-filter");
                }

                // Ajouter la classe active au bouton cliqué
                btn.getStyleClass().add("active-letter-filter");

                // Définir la lettre sélectionnée
                if (btn == btnFiltreLettreAll) {
                    selectedLetter = null;
                } else {
                    selectedLetter = btn.getText();
                }

                applyFilters();
            });
        }

        // Activer "Tous" par défaut
        btnFiltreLettreAll.getStyleClass().add("active-letter-filter");
    }

    private void handlePeriodeFilter() {
        String periode = periodeCombo.getValue();
        if (periode == null) return;

        LocalDate today = LocalDate.now();

        switch (periode) {
            case "Aujourd'hui":
                dateDebutPicker.setValue(today);
                dateFinPicker.setValue(today);
                break;
            case "Cette semaine":
                dateDebutPicker.setValue(today.minusDays(7));
                dateFinPicker.setValue(today);
                break;
            case "Ce mois":
                dateDebutPicker.setValue(today.minusMonths(1));
                dateFinPicker.setValue(today);
                break;
            case "Cette année":
                dateDebutPicker.setValue(today.minusYears(1));
                dateFinPicker.setValue(today);
                break;
        }

        dateDebut = dateDebutPicker.getValue();
        dateFin = dateFinPicker.getValue();
        applyFilters();
    }

    private void clearFilters() {
        // Réinitialiser les DatePicker
        dateDebutPicker.setValue(null);
        dateFinPicker.setValue(null);
        dateDebut = null;
        dateFin = null;

        // Réinitialiser le ComboBox
        periodeCombo.setValue(null);

        // Réinitialiser la recherche
        searchField.clear();

        // Réinitialiser le filtre alphabétique
        selectedLetter = null;
        Button[] letterButtons = {
                btnFiltreLettreA, btnFiltreLettreB, btnFiltreLettreC, btnFiltreLettreD,
                btnFiltreLettreE, btnFiltreLettreF, btnFiltreLettreG, btnFiltreLettreH,
                btnFiltreLettreI, btnFiltreLettreJ, btnFiltreLettreK, btnFiltreLettreL,
                btnFiltreLettreM, btnFiltreLettreN, btnFiltreLettreO, btnFiltreLettreP,
                btnFiltreLettreQ, btnFiltreLettreR, btnFiltreLettreS, btnFiltreLettreT,
                btnFiltreLettreU, btnFiltreLettreV, btnFiltreLettreW, btnFiltreLettreX,
                btnFiltreLettreY, btnFiltreLettreZ, btnFiltreLettreAll
        };

        for (Button b : letterButtons) {
            b.getStyleClass().remove("active-letter-filter");
        }
        btnFiltreLettreAll.getStyleClass().add("active-letter-filter");

        // Recharger les données
        loadForumData();
    }

    private void applyFilters() {
        if (allPosts == null) {
            allPosts = servicePost.afficherForumPosts();
        }

        // Filtrer les posts
        List<ForumPost> filteredPosts = allPosts.stream()
                .filter(this::filterByDate)
                .filter(this::filterByLetter)
                .filter(this::filterBySearch)
                .collect(Collectors.toList());

        // Mettre à jour l'affichage
        updateDisplay(filteredPosts);

        // Mettre à jour les statistiques
        updateFilterStats(filteredPosts.size(), allPosts.size());
    }

    private boolean filterByDate(ForumPost post) {
        if (dateDebut == null && dateFin == null) {
            return true;
        }

        LocalDate postDate = post.getDate_creation().toLocalDateTime().toLocalDate();

        if (dateDebut != null && dateFin != null) {
            return !postDate.isBefore(dateDebut) && !postDate.isAfter(dateFin);
        } else if (dateDebut != null) {
            return !postDate.isBefore(dateDebut);
        } else if (dateFin != null) {
            return !postDate.isAfter(dateFin);
        }

        return true;
    }

    private boolean filterByLetter(ForumPost post) {
        if (selectedLetter == null || selectedLetter.isEmpty()) {
            return true;
        }

        String titre = post.getTitre();
        if (titre == null || titre.isEmpty()) {
            return false;
        }

        return titre.substring(0, 1).equalsIgnoreCase(selectedLetter);
    }

    private boolean filterBySearch(ForumPost post) {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            return true;
        }

        return post.getTitre().toLowerCase().contains(searchText.toLowerCase()) ||
                post.getContenu().toLowerCase().contains(searchText.toLowerCase());
    }

    private void updateDisplay(List<ForumPost> posts) {
        annoncesContainer.getChildren().clear();
        discussionsContainer.getChildren().clear();

        for (ForumPost post : posts) {
            if ("annonce".equalsIgnoreCase(post.getCategorie())) {
                addAnnonceItem(post);
            } else {
                addDiscussionItem(post);
            }
        }
    }

    private void updateFilterStats(int filteredCount, int totalCount) {
        if (filtreStatsLabel != null) {
            filtreStatsLabel.setText(filteredCount + " posts sur " + totalCount + " affichés");
        }
    }

    public void setCurrentUserEmail(String email) {
        this.currentUserEmail = email;
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    private void loadForumData() {
        allPosts = servicePost.afficherForumPosts();
        updateDisplay(allPosts);
        updateFilterStats(allPosts.size(), allPosts.size());
    }

    private void addAnnonceItem(ForumPost post) {
        HBox item = createDiscussionItem(post, "📌");
        annoncesContainer.getChildren().add(item);
    }

    private void addDiscussionItem(ForumPost post) {
        String icon = getIconForCategory(post.getCategorie());
        HBox item = createDiscussionItem(post, icon);
        discussionsContainer.getChildren().add(item);
    }

    private String getIconForCategory(String categorie) {
        if (categorie == null) return "💬";
        switch (categorie.toLowerCase()) {
            case "Post": return "💬";
            case "annonce": return "📌";
            default: return "💬";
        }
    }

    private HBox createDiscussionItem(ForumPost post, String icon) {
        HBox container = new HBox(15);
        container.getStyleClass().add("discussion-item");
        container.setPadding(new Insets(15, 20, 15, 20));
        container.setAlignment(Pos.CENTER_LEFT);

        // Icône
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("discussion-icon");
        if (icon.equals("📌")) iconLabel.getStyleClass().add("icon-pin-red");

        // Contenu
        VBox content = new VBox(5);
        HBox.setHgrow(content, Priority.ALWAYS);

        Label titleLabel = new Label(post.getTitre());
        titleLabel.getStyleClass().add("discussion-title");
        titleLabel.setOnMouseClicked(e -> openPostDetail(post));

        Label metaLabel = new Label("Par : Utilisateur " + post.getId_utilisateur() +
                " • " + formatDate(post.getDate_creation()));
        metaLabel.getStyleClass().add("discussion-meta");

        content.getChildren().addAll(titleLabel, metaLabel);

        // Stats
        HBox stats = new HBox(20);
        stats.getStyleClass().add("discussion-stats");
        stats.setAlignment(Pos.CENTER_RIGHT);

        VBox responses = createStatItem(String.valueOf(getCommentCount(post.getId_post())), "RÉPONSES");
        VBox views = createStatItem(String.valueOf(post.getLikes()), "VUES");

        stats.getChildren().addAll(responses, views);

        // Dernier message
        VBox lastMessage = new VBox(5);
        lastMessage.setMinWidth(200);
        Label lastMsgLabel = new Label("Par : l'utilisateur");
        lastMsgLabel.getStyleClass().add("last-message");
        Label lastMsgDate = new Label(formatDate(post.getDate_creation()));
        lastMsgDate.getStyleClass().add("last-message");
        lastMessage.getChildren().addAll(lastMsgLabel, lastMsgDate);

        // BOUTONS MODIFIER ET SUPPRIMER
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER);
        actionButtons.setPadding(new Insets(0, 10, 0, 10));

        // Bouton Modifier
        Button btnEdit = new Button("✏");
        btnEdit.getStyleClass().add("btn-edit");
        btnEdit.setTooltip(new Tooltip("Modifier le post"));
        btnEdit.setOnAction(e -> openEditPostDialog(post));

        // Bouton Supprimer
        Button btnDelete = new Button("🗑");
        btnDelete.getStyleClass().add("btn-delete");
        btnDelete.setTooltip(new Tooltip("Supprimer le post"));
        btnDelete.setOnAction(e -> deletePost(post));

        actionButtons.getChildren().addAll(btnEdit, btnDelete);

        container.getChildren().addAll(iconLabel, content, stats, lastMessage, actionButtons);

        return container;
    }

    private VBox createStatItem(String value, String label) {
        VBox stat = new VBox(2);
        stat.setAlignment(Pos.CENTER);
        stat.getStyleClass().add("stat-item");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        Label labelLabel = new Label(label);
        labelLabel.getStyleClass().add("stat-label");

        stat.getChildren().addAll(valueLabel, labelLabel);
        return stat;
    }

    private void openEditPostDialog(ForumPost post) {
        Dialog<ForumPost> dialog = new Dialog<>();
        dialog.setTitle("Modifier le post");
        dialog.setHeaderText("Modifier: " + post.getTitre());

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titreField = new TextField(post.getTitre());
        titreField.setPromptText("Titre");
        titreField.setPrefWidth(400);

        TextArea contenuArea = new TextArea(post.getContenu());
        contenuArea.setPromptText("Contenu");
        contenuArea.setPrefRowCount(5);
        contenuArea.setPrefWidth(400);

        ComboBox<String> categorieCombo = new ComboBox<>();
        categorieCombo.getItems().addAll("General", "Technique", "Présentation", "Annonce");
        categorieCombo.setValue(post.getCategorie());

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titreField, 1, 0);
        grid.add(new Label("Catégorie:"), 0, 1);
        grid.add(categorieCombo, 1, 1);
        grid.add(new Label("Contenu:"), 0, 2);
        grid.add(contenuArea, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (!validatePostContent(titreField.getText(), contenuArea.getText())) {
                    return null;
                }

                post.setTitre(titreField.getText());
                post.setContenu(contenuArea.getText());
                post.setCategorie(categorieCombo.getValue());
                return post;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updatedPost -> {
            try {
                servicePost.modifierForumPost(updatedPost);
                showAlert("Succès", "Post modifié avec succès!", Alert.AlertType.INFORMATION);
                loadForumData();
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de modifier le post: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        });
    }

    private int getCommentCount(int postId) {
        return serviceCommentaire.getCommentairesByPost(postId).size();
    }

    private String formatDate(Timestamp timestamp) {
        if (timestamp == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy HH:mm");
        return sdf.format(timestamp);
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            // Si la recherche est vide, réappliquer tous les filtres
            applyFilters();
            return;
        }

        // Filtrer les posts par titre ET/OU contenu
        List<ForumPost> filteredPosts = allPosts.stream()
                .filter(post -> {
                    // Recherche dans le titre
                    boolean inTitle = post.getTitre().toLowerCase().contains(searchText);
                    // Recherche dans le contenu (optionnel)
                    boolean inContent = post.getContenu().toLowerCase().contains(searchText);

                    // Retourne true si trouvé dans titre OU contenu
                    return inTitle || inContent;
                })
                .collect(Collectors.toList());

        // Mettre à jour l'affichage
        updateDisplay(filteredPosts);

        // Mettre à jour les statistiques
        updateFilterStats(filteredPosts.size(), allPosts.size());

        // Afficher un message si aucun résultat
        if (filteredPosts.isEmpty()) {
            showAlert("Recherche", "Aucun post ne correspond à votre recherche : \"" + searchText + "\"", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void showDiscussion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sendMessage.fxml"));
            Parent root = loader.load();

            SendMessageController controller = loader.getController();
            controller.setCurrentUserEmail(currentUserEmail);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de discussion", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void openNewDiscussionDialog() {
        Dialog<ForumPost> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle discussion");
        dialog.setHeaderText("Créer une nouvelle discussion");

        ButtonType createButtonType = new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titreField = new TextField();
        titreField.setPromptText("Titre");
        titreField.setPrefWidth(400);

        TextArea contenuArea = new TextArea();
        contenuArea.setPromptText("Contenu");
        contenuArea.setPrefRowCount(5);
        contenuArea.setPrefWidth(400);

        ComboBox<String> categorieCombo = new ComboBox<>();
        categorieCombo.getItems().addAll("Post", "Annonce");
        categorieCombo.setValue("Post");

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titreField, 1, 0);
        grid.add(new Label("Catégorie:"), 0, 1);
        grid.add(categorieCombo, 1, 1);
        grid.add(new Label("Contenu:"), 0, 2);
        grid.add(contenuArea, 1, 2);

        Label warningLabel = new Label("⚠️ Veuillez respecter la charte du forum");
        warningLabel.setStyle("-fx-text-fill: #f97316; -fx-font-size: 12px;");
        grid.add(warningLabel, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Node createButton = dialog.getDialogPane().lookupButton(createButtonType);
        createButton.setDisable(true);

        titreField.textProperty().addListener((obs, old, newVal) -> {
            createButton.setDisable(newVal.trim().isEmpty() || contenuArea.getText().trim().isEmpty());
        });

        contenuArea.textProperty().addListener((obs, old, newVal) -> {
            createButton.setDisable(newVal.trim().isEmpty() || titreField.getText().trim().isEmpty());
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                if (!validatePostContent(titreField.getText(), contenuArea.getText())) {
                    return null;
                }

                String censoredTitre = BadWordsFilter.censorBadWords(titreField.getText());
                String censoredContenu = BadWordsFilter.censorBadWords(contenuArea.getText());

                ForumPost post = new ForumPost(
                        censoredTitre,
                        censoredContenu,
                        categorieCombo.getValue(),
                        currentUserId
                );
                return post;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(post -> {
            servicePost.ajouterForumPost(post);
            loadForumData();
            showAlert("Succès", "Votre post a été publié avec succès!", Alert.AlertType.INFORMATION);
        });
    }

    private void deletePost(ForumPost post) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer le post");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer le post \"" + post.getTitre() + "\" ?\n\nCette action est irréversible.");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                servicePost.supprimerForumPost(post.getId_post());
                showAlert("Succès", "Post supprimé avec succès!", Alert.AlertType.INFORMATION);
                loadForumData();
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de supprimer le post: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    private boolean validatePostContent(String titre, String contenu) {
        if (BadWordsFilter.containsBadWords(titre)) {
            showAlert("Contenu inapproprié",
                    "Le titre contient des mots inappropriés. Veuillez reformuler votre titre.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (BadWordsFilter.containsBadWords(contenu)) {
            List<String> foundWords = BadWordsFilter.getFoundBadWords(contenu);
            String message = "Votre message contient des mots inappropriés";
            if (!foundWords.isEmpty()) {
                message += " : " + String.join(", ", foundWords);
            }
            message += "\n\nVeuillez respecter la charte du forum.";

            showAlert("Contenu inapproprié", message, Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void openPostDetail(ForumPost post) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/postDetail.fxml"));
            Parent root = loader.load();

            PostDetailController controller = loader.getController();
            if (controller != null) {
                controller.setPost(post);
            }

            Stage stage = new Stage();
            stage.setTitle("Post: " + post.getTitre());
            stage.setScene(new Scene(root, 1000, 800));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le post: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void showForum(ActionEvent event) {
        loadForumData();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}