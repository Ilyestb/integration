package controllers;

import entities.Utilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import services.ServiceUtilisateur;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UtilisateursBackController {

    @FXML private TableView<Utilisateur> usersTable;
    @FXML private TableColumn<Utilisateur, String> nomColumn;
    @FXML private TableColumn<Utilisateur, String> prenomColumn;
    @FXML private TableColumn<Utilisateur, String> emailColumn;
    @FXML private TableColumn<Utilisateur, String> telephoneColumn;
    @FXML private TableColumn<Utilisateur, Utilisateur.Role> roleColumn;
    @FXML private TableColumn<Utilisateur, Void> actionsColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilterComboBox;
    @FXML private Label totalLabel;
    @FXML private Label lblNoUsers;

    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();

    @FXML
    public void initialize() {
        System.out.println("=== DÉBUT INITIALISATION ===");
        setupTableColumns();
        setupRoleFilter();
        setupSearchListener();
        chargerUtilisateurs();
        System.out.println("=== FIN INITIALISATION ===");
    }

    private void setupTableColumns() {
        System.out.println("Configuration des colonnes...");

        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prenomColumn.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        telephoneColumn.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        // Colonne rôle
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Utilisateur.Role role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) {
                    setText(null);
                } else {
                    setText(role.name());
                }
            }
        });

        // Colonne des actions
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox pane = new HBox(btnSupprimer);

            {
                btnSupprimer.getStyleClass().addAll("action-button", "delete-button");
                btnSupprimer.setPrefWidth(90);
                btnSupprimer.setMaxWidth(90);

                btnSupprimer.setOnAction(event -> {
                    Utilisateur user = getTableView().getItems().get(getIndex());
                    handleSupprimer(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        System.out.println("Colonnes configurées");
    }

    private void setupRoleFilter() {
        roleFilterComboBox.getItems().addAll("Tous", "admin", "agent", "client");
        roleFilterComboBox.setValue("Tous");
        roleFilterComboBox.setOnAction(event -> {
            System.out.println("Filtre changé: " + roleFilterComboBox.getValue());
            filterUsers();
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            System.out.println("Recherche: " + newValue);
            filterUsers();
        });
    }

    @FXML
    public void handleRefresh() {
        System.out.println("Rafraîchissement manuel");
        chargerUtilisateurs();
        searchField.clear();
        roleFilterComboBox.setValue("Tous");
    }

    private void chargerUtilisateurs() {
        try {
            System.out.println("Chargement des utilisateurs...");
            List<Utilisateur> utilisateurs = serviceUtilisateur.afficher();
            System.out.println("Nombre d'utilisateurs reçus: " + utilisateurs.size());

            usersTable.getItems().clear();

            if (utilisateurs.isEmpty()) {
                System.out.println("Aucun utilisateur trouvé");
                lblNoUsers.setVisible(true);
                lblNoUsers.setManaged(true);
                totalLabel.setText("Total: 0 utilisateur");
            } else {
                System.out.println("Ajout de " + utilisateurs.size() + " utilisateurs au tableau");
                usersTable.getItems().addAll(utilisateurs);
                lblNoUsers.setVisible(false);
                lblNoUsers.setManaged(false);
                updateTotalLabel(utilisateurs.size());

                // Forcer le rafraîchissement du tableau
                usersTable.refresh();
            }

        } catch (SQLException e) {
            System.out.println("ERREUR SQL: " + e.getMessage());
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors du chargement : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void filterUsers() {
        String searchText = searchField.getText().toLowerCase().trim();
        String selectedRole = roleFilterComboBox.getValue();

        try {
            List<Utilisateur> allUsers = serviceUtilisateur.afficher();

            List<Utilisateur> filteredUsers = allUsers.stream()
                    .filter(user -> {
                        boolean matchesSearch = searchText.isEmpty() ||
                                (user.getNom() != null && user.getNom().toLowerCase().contains(searchText)) ||
                                (user.getPrenom() != null && user.getPrenom().toLowerCase().contains(searchText)) ||
                                (user.getEmail() != null && user.getEmail().toLowerCase().contains(searchText)) ||
                                (user.getTelephone() != null && user.getTelephone().toLowerCase().contains(searchText));

                        boolean matchesRole = selectedRole.equals("Tous") ||
                                (user.getRole() != null && user.getRole().name().equals(selectedRole));

                        return matchesSearch && matchesRole;
                    })
                    .toList();

            usersTable.getItems().setAll(filteredUsers);
            updateTotalLabel(filteredUsers.size());

        } catch (SQLException e) {
            showAlert("Erreur", "Erreur lors du filtrage : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateTotalLabel(int count) {
        String label = count + " utilisateur" + (count > 1 ? "s" : "");
        totalLabel.setText("Total: " + label);
    }

    private void handleSupprimer(Utilisateur user) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'utilisateur");
        confirm.setContentText("Voulez-vous vraiment supprimer '" + user.getPrenom() + " " + user.getNom() + "' ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                serviceUtilisateur.supprimer(user.getId_utilisateur());
                showAlert("Succès", "Utilisateur supprimé avec succès !", Alert.AlertType.INFORMATION);
                chargerUtilisateurs();
            } catch (SQLException e) {
                showAlert("Erreur", "Erreur lors de la suppression : " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}