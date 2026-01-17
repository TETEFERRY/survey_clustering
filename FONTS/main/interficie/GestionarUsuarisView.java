package interficie;

import controladors.ControladorPresentacio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.ArrayList;

import java.util.Optional;

/**
 * @class GestionarUsuarisView
 * @brief Vista per gestionar usuaris (només accessible per Admins)
 *
 *        Permet als administradors visualitzar tots els usuaris registrats
 *        i eliminar-los amb confirmació.
 *
 * @author FerranC
 */
public class GestionarUsuarisView extends BorderPane {

    private ControladorPresentacio controladorPresentacio;
    private SessionManager sessionManager;
    private VBox userListContainer;
    private Label messageLabel;
    private TextField searchField;
    private ArrayList<String> allUsers; // Tots els usuaris
    private static final int PREVIEW_LIMIT = 20; // Nombre d'usuaris a mostrar inicialment

    /**
     * @brief Constructora de la vista de gestió d'usuaris
     */
    public GestionarUsuarisView() {
        controladorPresentacio = ControladorPresentacio.getInstance();
        sessionManager = SessionManager.getInstance();
        initializeUI();
        carregarUsuaris();
        System.out.println("Vista de gestió d'usuaris inicialitzada.");
    }

    /**
     * @brief Inicialitza tots els components de la interfície
     */
    private void initializeUI() {
        this.getStyleClass().add("main-page-container");

        // ===== TOP: Títol i botó tornar =====
        HBox topBar = createTopBar();
        this.setTop(topBar);

        // ===== CENTER: Llista d'usuaris =====
        VBox centerContent = createCenterContent();
        this.setCenter(centerContent);

        // ===== BOTTOM: Navigation bar =====
        HBox navBar = createNavigationBar();
        this.setBottom(navBar);
    }

    /**
     * @brief Crea la barra superior amb títol i botó tornar
     */
    private HBox createTopBar() {
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(20));

        // Icona d'usuari
        ImageView userIcon = new ImageView();
        try {
            Image userImage = new Image(getClass().getResourceAsStream("usuario1.png"));
            userIcon.setImage(userImage);
            userIcon.setFitWidth(28);
            userIcon.setFitHeight(28);
            userIcon.setPreserveRatio(true);

            // Clip circular
            javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(14, 14, 14);
            userIcon.setClip(clip);
        } catch (Exception e) {
            System.out.println("No s'ha pogut carregar usuario1.png");
            e.printStackTrace();
        }

        Label userName = new Label(sessionManager.getUsuariActual());
        userName.setFont(Font.font("System", FontWeight.NORMAL, 14));
        userName.getStyleClass().add("user-name-clickable");

        // Crear menú desplegable
        ContextMenu userMenu = new ContextMenu();
        MenuItem logoutItem = new MenuItem("Cerrar sessió");
        logoutItem.setOnAction(e -> handleLogout());
        userMenu.getItems().add(logoutItem);

        // Mostrar menú al fer clic
        userName.setOnMouseClicked(e -> {
            userMenu.show(userName, e.getScreenX(), e.getScreenY());
        });

        // Afegir badge "ADMIN" si és administrador (sempre true en aquesta vista)
        if (controladorPresentacio.esAdmin().equals("true")) {
            // Text blanc per veure's bé amb el fons fosc
            userName.setStyle("-fx-text-fill: white; -fx-cursor: hand;");

            Label adminBadge = new Label("ADMIN");
            adminBadge.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; " +
                    "-fx-padding: 2 8 2 8; -fx-background-radius: 10; " +
                    "-fx-font-size: 10; -fx-font-weight: bold;");
            topBar.getChildren().addAll(userIcon, userName, adminBadge);
            // Color fosc per la top bar d'Admin
            topBar.setStyle("-fx-background-color: #2c3e50;");
        } else {
            topBar.getChildren().addAll(userIcon, userName);
        }

        return topBar;
    }

    /**
     * @brief Crea el contingut central amb títol i llista d'usuaris
     */
    private VBox createCenterContent() {
        VBox centerContent = new VBox(20);
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setPadding(new Insets(30));

        // Títol de la secció
        Label titleLabel = new Label("Gestionar Usuaris");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.getStyleClass().add("main-title");

        // Barra de cerca
        HBox searchBox = createSearchBox();

        // Missatge d'informació/error
        messageLabel = new Label("");
        messageLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        messageLabel.setVisible(false);

        // Contenidor scrollable per la llista d'usuaris
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background-color: transparent;");

        userListContainer = new VBox(10);
        userListContainer.setPadding(new Insets(10));
        userListContainer.setAlignment(Pos.TOP_CENTER);

        scrollPane.setContent(userListContainer);

        centerContent.getChildren().addAll(titleLabel, searchBox, messageLabel, scrollPane);
        return centerContent;
    }

    /**
     * @brief Crea la barra de cerca
     */
    private HBox createSearchBox() {
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER);
        searchBox.setPadding(new Insets(10));
        searchBox.setMaxWidth(600);

        Label searchLabel = new Label("Cercar usuari:");
        searchLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

        searchField = new TextField();
        searchField.setPromptText("Escriu el nom d'usuari...");
        searchField.setPrefWidth(400);
        searchField.setStyle("-fx-font-size: 14; -fx-padding: 8;");

        // Listener per filtrar en temps real
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarUsuaris(newValue);
        });

        searchBox.getChildren().addAll(searchLabel, searchField);
        return searchBox;
    }

    /**
     * @brief Carrega la llista d'usuaris des del controlador
     */
    private void carregarUsuaris() {
        userListContainer.getChildren().clear();

        allUsers = controladorPresentacio.carregarBDUsuaris();

        if (allUsers == null || allUsers.isEmpty()) {
            mostrarMissatge("No hi ha usuaris registrats.", false);
            return;
        }

        // Mostrar només els primers PREVIEW_LIMIT usuaris inicialment
        mostrarUsuaris(allUsers, PREVIEW_LIMIT);
    }

    /**
     * @brief Mostra una llista d'usuaris amb un límit opcional
     */
    private void mostrarUsuaris(ArrayList<String> usuaris, int limit) {
        userListContainer.getChildren().clear();

        int count = 0;
        for (String username : usuaris) {
            if (username != null && !username.trim().isEmpty()) {
                HBox userRow = createUserRow(username.trim());
                userListContainer.getChildren().add(userRow);
                count++;
                if (limit > 0 && count >= limit) {
                    break;
                }
            }
        }

        // Actualitzar missatge amb informació de preview
        if (limit > 0 && usuaris.size() > limit) {
            mostrarMissatge("Mostrant " + count + " de " + usuaris.size()
                    + " usuaris. Utilitza la cerca per trobar usuaris específics.", false);
        } else {
            mostrarMissatge("Total d'usuaris: " + count, false);
        }
    }

    /**
     * @brief Filtra els usuaris segons el text de cerca
     */
    private void filtrarUsuaris(String searchText) {
        if (allUsers == null || allUsers.isEmpty()) {
            return;
        }

        if (searchText == null || searchText.trim().isEmpty()) {
            // Si no hi ha text de cerca, mostrar preview inicial
            mostrarUsuaris(allUsers, PREVIEW_LIMIT);
            return;
        }

        // Filtrar usuaris que continguin el text de cerca (case-insensitive)
        ArrayList<String> filteredUsers = new ArrayList<>();
        String searchLower = searchText.toLowerCase().trim();

        for (String username : allUsers) {
            if (username != null && username.toLowerCase().contains(searchLower)) {
                filteredUsers.add(username);
            }
        }

        // Mostrar tots els usuaris filtrats (sense límit)
        if (filteredUsers.isEmpty()) {
            userListContainer.getChildren().clear();
            mostrarMissatge("No s'han trobat usuaris que coincideixin amb '" + searchText + "'", false);
        } else {
            mostrarUsuaris(filteredUsers, -1); // -1 = sense límit
            mostrarMissatge("Trobats " + filteredUsers.size() + " usuaris", false);
        }
    }

    /**
     * @brief Crea una fila per un usuari amb botó eliminar
     */
    private HBox createUserRow(String username) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(15));
        row.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 5;");
        row.setPrefWidth(600);

        // Nom d'usuari
        Label usernameLabel = new Label(username);
        usernameLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        usernameLabel.setStyle("-fx-text-fill: #333333;");

        // Spacer
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Botó eliminar
        Button btnEliminar = new Button("Eliminar");

        // Protegir l'admin predefinit
        if (username.equals("admin")) {
            btnEliminar.setDisable(true);
            btnEliminar.setStyle("-fx-background-color: #cccccc; -fx-text-fill: #666666; -fx-font-weight: bold;");
            btnEliminar.setTooltip(new Tooltip("L'administrador predefinit no es pot eliminar"));
        } else {
            btnEliminar.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
            btnEliminar.setOnAction(e -> handleEliminarUsuari(username));
        }

        row.getChildren().addAll(usernameLabel, spacer, btnEliminar);
        return row;
    }

    /**
     * @brief Gestiona l'eliminació d'un usuari amb confirmació
     */
    private void handleEliminarUsuari(String username) {
        // Mostrar diàleg de confirmació
        boolean confirmat = mostrarConfirmacio(username);

        if (confirmat) {
            String resultat = controladorPresentacio.eliminarUsuari(username);

            if (resultat.equals("Tot correcte")) {
                mostrarMissatge("Usuari '" + username + "' eliminat correctament.", false);
                carregarUsuaris(); // Recarregar la llista
            } else {
                mostrarMissatge(resultat, true);
            }
        }
    }

    /**
     * @brief Mostra un diàleg de confirmació
     * @return true si l'usuari confirma, false altrament
     */
    private boolean mostrarConfirmacio(String username) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminació");
        alert.setHeaderText("Segur que vols eliminar a " + username + "?");
        alert.setContentText("Aquesta acció no es pot desfer.");

        ButtonType btnSi = new ButtonType("Sí");
        ButtonType btnNo = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnSi, btnNo);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == btnSi;
    }

    /**
     * @brief Mostra un missatge a l'usuari
     */
    private void mostrarMissatge(String missatge, boolean isError) {
        messageLabel.setText(missatge);
        messageLabel.setStyle(isError ? "-fx-text-fill: #dc3545;" : "-fx-text-fill: #28a745;");
        messageLabel.setVisible(true);
    }

    /**
     * @brief Crea la barra de navegació inferior
     */
    private HBox createNavigationBar() {
        HBox navBar = new HBox(0);
        navBar.setAlignment(Pos.CENTER);
        navBar.setPadding(new Insets(0));
        navBar.getStyleClass().add("nav-bar");

        Button btnEnquestes = new Button("Enquestes");
        Button btnRespostes = new Button("Respostes");
        Button btnAnalisi = new Button("Anàlisi");
        Button btnGestionarUsuaris = new Button("Gestionar Usuaris");

        // Fer que els botons ocupin el mateix ample
        btnEnquestes.setMaxWidth(Double.MAX_VALUE);
        btnRespostes.setMaxWidth(Double.MAX_VALUE);
        btnAnalisi.setMaxWidth(Double.MAX_VALUE);
        btnGestionarUsuaris.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnEnquestes, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(btnRespostes, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(btnAnalisi, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(btnGestionarUsuaris, javafx.scene.layout.Priority.ALWAYS);

        // Marcar "Gestionar Usuaris" com actiu
        btnGestionarUsuaris.getStyleClass().add("nav-button-active");

        // Navegació
        btnEnquestes.setOnAction(e -> navigateToMainPage());
        btnAnalisi.setOnAction(e -> navigateToAnalisiView());
        btnRespostes.setOnAction(e -> navigateToGestioRespostesView());
        ;

        navBar.getChildren().addAll(btnEnquestes, btnRespostes, btnAnalisi, btnGestionarUsuaris);
        return navBar;
    }

    /**
     * @brief Navega a la vista d'anàlisi
     */
    private void navigateToAnalisiView() {
        AnalisisView analisiView = new AnalisisView();
        Scene scene = new Scene(analisiView, 1000, 700);

        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("Advertència: No s'ha pogut carregar styles.css");
        }

        Stage stage = (Stage) this.getScene().getWindow();
        stage.setScene(scene);
    }

    /**
     * @brief Navega de tornada a la pàgina principal
     */
    private void navigateToMainPage() {
        MainPage mainPage = new MainPage();
        Scene scene = new Scene(mainPage, 1000, 700);

        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("Advertència: No s'ha pogut carregar styles.css");
        }

        Stage stage = (Stage) this.getScene().getWindow();
        stage.setScene(scene);
    }

    /**
     * @brief Gestiona el logout de l'usuari
     */
    private void handleLogout() {
        sessionManager.logout();
        controladorPresentacio.logOutUsuari();
        navigateToLogin();
    }

    /**
     * @brief Navega a la vista de login
     */
    private void navigateToLogin() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView, 1000, 700);

        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("Advertència: No s'ha pogut carregar styles.css");
        }

        Stage stage = (Stage) this.getScene().getWindow();
        stage.setScene(scene);
    }

    /**
     * @brief Navega a la vista de gestió de respostes
     */
    private void navigateToGestioRespostesView() {
        GestioRespostesView gestioRespostesView = new GestioRespostesView();
        Scene scene = new Scene(gestioRespostesView, 1000, 700);

        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("Advertència: No s'ha pogut carregar styles.css");
        }

        Stage stage = (Stage) this.getScene().getWindow();
        stage.setScene(scene);
    }
}
