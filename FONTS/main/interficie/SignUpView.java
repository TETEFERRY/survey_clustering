package interficie;

import controladors.ControladorPresentacio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * @class SignUpView
 * @brief Vista de registre de l'aplicació
 *
 *        Permet a l'usuari crear un nou compte amb nom d'usuari i contrasenya.
 *        Utilitza el ControladorPresentacio per respectar l'arquitectura de 3
 *        capes.
 *
 * @author FerranC
 */
public class SignUpView extends VBox {

    private ControladorPresentacio controladorPresentacio;
    private SessionManager sessionManager;

    private TextField usernameField;
    private PasswordField passwordField;
    private TextField passwordFieldVisible;
    private PasswordField confirmPasswordField;
    private TextField confirmPasswordFieldVisible;
    private Button togglePasswordButton;
    private boolean passwordVisible = false;
    private Button signUpButton;
    private Label messageLabel;

    /**
     * @brief Constructora de la vista de registre
     */
    public SignUpView() {
        controladorPresentacio = ControladorPresentacio.getInstance();
        sessionManager = SessionManager.getInstance();
        initializeUI();
        System.out.println("Vista de registre inicialitzada correctament.");
    }

    /**
     * @brief Inicialitza tots els components de la interfície
     */
    private void initializeUI() {
        // Configuració del contenidor principal
        this.setAlignment(Pos.CENTER);
        this.setSpacing(20);
        this.setPadding(new Insets(50));
        this.getStyleClass().add("login-container");

        // Títol
        Label titleLabel = new Label("Sign Up");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 42));
        titleLabel.getStyleClass().add("login-title");

        // Subtítol
        Label subtitleLabel = new Label("Crea el teu compte");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.getStyleClass().add("login-subtitle");

        // Camp d'usuari
        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(350);
        usernameField.getStyleClass().add("login-field");

        // Camps de contrasenya (sense botons individuals)
        VBox passwordFields = createPasswordFields();

        // Botó únic per mostrar/ocultar ambdues contrasenyes
        HBox toggleButtonContainer = createToggleButton();

        // Botó de registre
        signUpButton = new Button("REGISTER");
        signUpButton.setFont(Font.font("System", FontWeight.BOLD, 16));
        signUpButton.getStyleClass().add("login-button");
        signUpButton.setOnAction(e -> handleSignUp());
        VBox.setMargin(signUpButton, new Insets(10, 0, 0, 0));

        // Label per a missatges
        messageLabel = new Label("");
        messageLabel.getStyleClass().add("message-label");
        messageLabel.setVisible(false);

        // Link per tornar a login
        Label loginLabel = new Label("Ja tens compte? Inicia sessió");
        loginLabel.getStyleClass().add("signup-link");
        loginLabel.setOnMouseClicked(e -> navigateToLogin());
        loginLabel.setStyle("-fx-cursor: hand; -fx-text-fill: #2196F3; -fx-underline: true;");
        VBox.setMargin(loginLabel, new Insets(10, 0, 0, 0));

        // Afegir tots els components (sense adminCheckBox)
        this.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                usernameField,
                passwordFields,
                toggleButtonContainer,
                signUpButton,
                messageLabel,
                loginLabel);
    }

    /**
     * @brief Crea els camps de contrasenya sense botons individuals
     */
    private VBox createPasswordFields() {
        VBox container = new VBox(15);
        container.setAlignment(Pos.CENTER);

        // PasswordField per a contrasenya (ocult per defecte)
        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(350);
        passwordField.getStyleClass().add("login-field");

        // TextField visible per a contrasenya (inicialment ocult)
        passwordFieldVisible = new TextField();
        passwordFieldVisible.setPromptText("Password");
        passwordFieldVisible.setMaxWidth(350);
        passwordFieldVisible.getStyleClass().add("login-field");
        passwordFieldVisible.setVisible(false);
        passwordFieldVisible.setManaged(false);

        // Sincronitzar els camps de contrasenya
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!passwordVisible) {
                passwordFieldVisible.setText(newVal);
            }
        });
        passwordFieldVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (passwordVisible) {
                passwordField.setText(newVal);
            }
        });

        // StackPane per superposar password i passwordVisible
        StackPane passwordStack = new StackPane();
        passwordStack.getChildren().addAll(passwordField, passwordFieldVisible);
        passwordStack.setMaxWidth(350);

        // PasswordField per a confirmació (ocult per defecte)
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        confirmPasswordField.setMaxWidth(350);
        confirmPasswordField.getStyleClass().add("login-field");

        // TextField visible per a confirmació (inicialment ocult)
        confirmPasswordFieldVisible = new TextField();
        confirmPasswordFieldVisible.setPromptText("Confirm Password");
        confirmPasswordFieldVisible.setMaxWidth(350);
        confirmPasswordFieldVisible.getStyleClass().add("login-field");
        confirmPasswordFieldVisible.setVisible(false);
        confirmPasswordFieldVisible.setManaged(false);

        // Sincronitzar els camps de confirmació
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!passwordVisible) {
                confirmPasswordFieldVisible.setText(newVal);
            }
        });
        confirmPasswordFieldVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (passwordVisible) {
                confirmPasswordField.setText(newVal);
            }
        });

        // StackPane per superposar confirmPassword i confirmPasswordVisible
        StackPane confirmPasswordStack = new StackPane();
        confirmPasswordStack.getChildren().addAll(confirmPasswordField, confirmPasswordFieldVisible);
        confirmPasswordStack.setMaxWidth(350);

        container.getChildren().addAll(passwordStack, confirmPasswordStack);
        return container;
    }

    /**
     * @brief Crea el botó únic per mostrar/ocultar ambdues contrasenyes
     */
    private HBox createToggleButton() {
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(0, 0, 10, 0));

        // Botó amb icona per mostrar/ocultar
        togglePasswordButton = new Button();
        togglePasswordButton.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-cursor: hand; " +
                        "-fx-padding: 8 10 8 10; " +
                        "-fx-border-width: 0;");

        try {
            Image ocultarIcon = new Image(getClass().getResourceAsStream("ocultar.png"));
            ImageView iconView = new ImageView(ocultarIcon);
            iconView.setFitWidth(24);
            iconView.setFitHeight(24);
            iconView.setPreserveRatio(true);
            togglePasswordButton.setGraphic(iconView);
        } catch (Exception e) {
            togglePasswordButton.setText("👁");
            togglePasswordButton.setFont(Font.font(20));
        }

        togglePasswordButton.setOnAction(e -> togglePasswordVisibility());

        // Label explicatiu
        Label toggleLabel = new Label("Mostrar contrasenyes");
        toggleLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        toggleLabel.setStyle("-fx-text-fill: #666666;");

        container.getChildren().addAll(togglePasswordButton, toggleLabel);
        container.setSpacing(8);

        return container;
    }

    /**
     * @brief Alterna la visibilitat d'ambdues contrasenyes simultàniament
     */
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            // Mostrar ambdues contrasenyes
            passwordFieldVisible.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordFieldVisible.setVisible(true);
            passwordFieldVisible.setManaged(true);

            confirmPasswordFieldVisible.setText(confirmPasswordField.getText());
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);
            confirmPasswordFieldVisible.setVisible(true);
            confirmPasswordFieldVisible.setManaged(true);

            // Canviar icona a "mostrar"
            try {
                Image mostrarIcon = new Image(getClass().getResourceAsStream("mostrar.png"));
                ImageView iconView = new ImageView(mostrarIcon);
                iconView.setFitWidth(24);
                iconView.setFitHeight(24);
                iconView.setPreserveRatio(true);
                togglePasswordButton.setGraphic(iconView);
            } catch (Exception e) {
                togglePasswordButton.setText("🙈");
            }
        } else {
            // Ocultar ambdues contrasenyes
            passwordField.setText(passwordFieldVisible.getText());
            passwordFieldVisible.setVisible(false);
            passwordFieldVisible.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            confirmPasswordField.setText(confirmPasswordFieldVisible.getText());
            confirmPasswordFieldVisible.setVisible(false);
            confirmPasswordFieldVisible.setManaged(false);
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

            // Canviar icona a "ocultar"
            try {
                Image ocultarIcon = new Image(getClass().getResourceAsStream("ocultar.png"));
                ImageView iconView = new ImageView(ocultarIcon);
                iconView.setFitWidth(24);
                iconView.setFitHeight(24);
                iconView.setPreserveRatio(true);
                togglePasswordButton.setGraphic(iconView);
            } catch (Exception e) {
                togglePasswordButton.setText("👁");
            }
        }
    }

    /**
     * 
     * @brief Gestiona l'event del botó Sign Up
     */
    private void handleSignUp() {
        String username = usernameField.getText().trim();
        String password = passwordVisible ? passwordFieldVisible.getText() : passwordField.getText();
        String confirmPassword = passwordVisible ? confirmPasswordFieldVisible.getText()
                : confirmPasswordField.getText();

        // Validar que els camps no estiguin buits
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Si us plau, omple tots els camps", false);
            return;
        }

        // Validar que les contrasenyes coincideixin
        if (!password.equals(confirmPassword)) {
            showMessage("Les contrasenyes no coincideixen", false);
            return;
        }

        // Validar longitud mínima de contrasenya
        if (password.length() < 4) {
            showMessage("La contrasenya ha de tenir almenys 4 caràcters", false);
            return;
        }

        // Registrar a través del controlador de presentació
        // Sempre registrar com a Usuari normal
        String resultat = controladorPresentacio.registrarUsuari(username, password);

        if (resultat.equals("Tot correcte")) {
            // Guardar només el username al SessionManager
            sessionManager.setUsuariActual(username);

            showMessage("Registre exitós! Benvingut " + username, true);

            // Navegar a MainPage
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> navigateToMainPage());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            // Mostrar error
            showMessage(resultat, false);
        }
    }

    /**
     * @brief Mostra un missatge a l'usuari
     * @param message El missatge a mostrar
     * @param success Si és un missatge d'èxit (true) o error (false)
     */
    private void showMessage(String message, boolean success) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);

        if (success) {
            messageLabel.setStyle("-fx-text-fill: #4CAF50;"); // Verd
        } else {
            messageLabel.setStyle("-fx-text-fill: #f44336;"); // Vermell
        }
    }

    /**
     * @brief Navega a la vista principal (MainPage)
     */
    private void navigateToMainPage() {
        MainPage mainPage = new MainPage();
        Scene scene = new Scene(mainPage, 1000, 700);

        // Afegir CSS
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
     * @brief Navega a la vista de login
     */
    private void navigateToLogin() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView, 1000, 700);

        // Afegir CSS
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
