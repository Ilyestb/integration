package controllers;

import entities.ForumCommentaire;
import entities.ForumPost;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import services.ServiceForumCommentaire;
import services.ServiceForumPost;
import utils.BadWordsFilter;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

public class PostDetailController {

    @FXML
    private Label postTitle;
    @FXML
    private Label authorLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private TextArea contentText;
    @FXML
    private Label likesCount;
    @FXML
    private Label commentsCount;
    @FXML
    private Label commentsCountBadge;
    @FXML
    private VBox commentsList;
    @FXML
    private TextArea commentTextarea;

    private ServiceForumCommentaire serviceCommentaire;
    private ServiceForumPost servicePost;
    private ForumPost currentPost;
    private int currentUserId = 1;
    private String currentUserEmail = "user@example.com";

    @FXML
    public void initialize() {
        serviceCommentaire = new ServiceForumCommentaire();
        servicePost = new ServiceForumPost();
    }

    public void setPost(ForumPost post) {
        this.currentPost = post;
        loadPostDetails();
        loadComments();
    }

    public void setCurrentUserEmail(String email) {
        this.currentUserEmail = email;
    }

    private void loadPostDetails() {
        if (currentPost != null) {
            postTitle.setText(currentPost.getTitre());
            authorLabel.setText("Par : Utilisateur " + currentPost.getId_utilisateur());
            dateLabel.setText(formatDate(currentPost.getDate_creation()));
            categoryLabel.setText(currentPost.getCategorie());
            contentText.setText(currentPost.getContenu());
            likesCount.setText(String.valueOf(currentPost.getLikes()));
            commentsCount.setText(String.valueOf(getCommentCount()));
            commentsCountBadge.setText(String.valueOf(getCommentCount()));
        }
    }

    private void loadComments() {
        if (currentPost != null) {
            commentsList.getChildren().clear();
            List<ForumCommentaire> commentaires = serviceCommentaire.getCommentairesByPost(currentPost.getId_post());

            for (ForumCommentaire commentaire : commentaires) {
                VBox commentItem = createCommentItem(commentaire);
                commentsList.getChildren().add(commentItem);
            }

            commentsCount.setText(String.valueOf(commentaires.size()));
            commentsCountBadge.setText(String.valueOf(commentaires.size()));
        }
    }

    // ✅ CRÉATION D'UN ITEM COMMENTAIRE AVEC NOM CLIQUABLE
    private VBox createCommentItem(ForumCommentaire commentaire) {
        VBox commentItem = new VBox(12);
        commentItem.getStyleClass().add("comment-item");

        // En-tête du commentaire
        HBox header = new HBox(12);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label authorIcon = new Label("👤");

        // ✅ NOM D'UTILISATEUR CLIQUABLE
        Label authorLabel = new Label("Utilisateur " + commentaire.getId_utilisateur());
        authorLabel.getStyleClass().add("comment-author");
        authorLabel.getStyleClass().add("clickable-author");
        authorLabel.setTooltip(new Tooltip("Cliquer pour envoyer un message"));
        authorLabel.setOnMouseClicked(e -> sendMessageToUser(commentaire.getId_utilisateur()));

        Label dateLabel = new Label("• " + formatDate(commentaire.getDate_envoi()));
        dateLabel.getStyleClass().add("comment-date");

        header.getChildren().addAll(authorIcon, authorLabel, dateLabel);

        // Contenu du commentaire
        Label contentLabel = new Label(commentaire.getContenu());
        contentLabel.getStyleClass().add("comment-content");
        contentLabel.setWrapText(true);

        // Actions (Like/Edit/Delete)
        HBox actions = new HBox(10);
        actions.getStyleClass().add("comment-actions");
        actions.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        // Bouton Like
        Button btnLike = new Button("👍 " + commentaire.getLikes());
        btnLike.getStyleClass().add("btn-like");
        btnLike.setOnAction(e -> handleLikeComment(commentaire, btnLike));

        // Bouton Modifier
        Button btnEdit = new Button("✏");
        btnEdit.getStyleClass().add("btn-edit-comment");
        btnEdit.setOnAction(e -> handleEditComment(commentaire));

        // Bouton Supprimer
        Button btnDelete = new Button("🗑");
        btnDelete.getStyleClass().add("btn-delete-comment");
        btnDelete.setOnAction(e -> handleDeleteComment(commentaire));

        actions.getChildren().addAll(btnLike, btnEdit, btnDelete);

        commentItem.getChildren().addAll(header, contentLabel, actions);
        return commentItem;
    }

    // ✅ MÉTHODE POUR ENVOYER UN MESSAGE À L'UTILISATEUR
    private void sendMessageToUser(int recipientId) {
        try {
            // Récupérer l'email du destinataire (à adapter selon votre table utilisateur)
            String recipientEmail = "utilisateur" + recipientId + "@exemple.com";

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sendMessage.fxml"));
            Parent root = loader.load();

            SendMessageController controller = loader.getController();
            controller.setCurrentUserEmail(currentUserEmail);
            controller.setRecipientEmail(recipientEmail);
            controller.setRecipientId(recipientId);

            Stage stage = new Stage();
            stage.setTitle("Nouveau Message Privé");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la page de message", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void submitComment() {
        String contenu = commentTextarea.getText().trim();

        if (contenu.isEmpty()) {
            showAlert("Erreur", "Veuillez entrer un commentaire", Alert.AlertType.WARNING);
            return;
        }

        // VALIDATION DES MAUVAIS MOTS POUR LES COMMENTAIRES
        if (BadWordsFilter.containsBadWords(contenu)) {
            showAlert("Contenu inapproprié",
                    "Votre commentaire contient des mots inappropriés. Veuillez respecter la charte du forum.",
                    Alert.AlertType.WARNING);
            return;
        }

        ForumCommentaire commentaire = new ForumCommentaire(
                currentPost.getId_post(),
                currentUserId,
                contenu,
                new Timestamp(System.currentTimeMillis()),
                0
        );

        serviceCommentaire.ajouterForumCommentaire(commentaire);
        commentTextarea.clear();
        loadComments();
        showAlert("Succès", "Commentaire publié avec succès!", Alert.AlertType.INFORMATION);
    }

    private void handleLikeComment(ForumCommentaire commentaire, Button btn) {
        boolean isLiked = btn.getStyleClass().contains("liked");

        if (isLiked) {
            btn.getStyleClass().remove("liked");
            commentaire.setLikes(commentaire.getLikes() - 1);
        } else {
            btn.getStyleClass().add("liked");
            commentaire.setLikes(commentaire.getLikes() + 1);
        }

        btn.setText("👍 " + commentaire.getLikes());
        serviceCommentaire.modifierForumCommentaire(commentaire);
    }

    private void handleEditComment(ForumCommentaire commentaire) {
        TextInputDialog dialog = new TextInputDialog(commentaire.getContenu());
        dialog.setTitle("Modifier le commentaire");
        dialog.setHeaderText("Modifier votre commentaire");
        dialog.setContentText("Nouveau contenu:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nouveauContenu -> {
            if (!nouveauContenu.trim().isEmpty()) {
                commentaire.setContenu(nouveauContenu.trim());
                serviceCommentaire.modifierForumCommentaire(commentaire);
                loadComments();
                showAlert("Succès", "Commentaire modifié avec succès!", Alert.AlertType.INFORMATION);
            }
        });
    }

    private void handleDeleteComment(ForumCommentaire commentaire) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer le commentaire");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce commentaire ?\n\nCette action est irréversible.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            serviceCommentaire.supprimerForumCommentaire(commentaire.getId_commentaire());
            loadComments();
            showAlert("Succès", "Commentaire supprimé avec succès!", Alert.AlertType.INFORMATION);
        }
    }



    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Forum.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) commentsList).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private int getCommentCount() {
        return serviceCommentaire.getCommentairesByPost(currentPost.getId_post()).size();
    }

    private String formatDate(Timestamp timestamp) {
        if (timestamp == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy à HH:mm");
        return sdf.format(timestamp);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}