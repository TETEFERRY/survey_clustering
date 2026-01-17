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
 * @class LoginView
 * @brief Vista de login de l'aplicació
 *
 *        Permet a l'usuari introduir el seu nom d'usuari i contrasenya.
 *        Crea una instància de Persona i la guarda a la sessió.
 *
 * @author FerranC
 */
public class LoginView extends VBox {

    private ControladorPresentacio controladorPresentacio;
    private SessionManager sessionManager;

    private TextField usernameField;
    private PasswordField passwordField;
    private TextField passwordFieldVisible;
    private Button togglePasswordButton;
    private boolean passwordVisible = false;
    private Button loginButton;
    private Label messageLabel;

    /**
     * @brief Constructora de la vista de login
     */
    public LoginView() {
        controladorPresentacio = ControladorPresentacio.getInstance();
        sessionManager = SessionManager.getInstance();
        initializeUI();
        System.out.println("Vista de login inicialitzada correctament.");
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
        Label titleLabel = new Label("Login");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 42));
        titleLabel.getStyleClass().add("login-title");

        // Subtítol
        Label subtitleLabel = new Label("Introdueix les teves credencials");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.getStyleClass().add("login-subtitle");

        // Camp d'usuari
        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(350);
        usernameField.getStyleClass().add("login-field");

        // Camp de contrasenya amb botó de mostrar/ocultar
        HBox passwordContainer = createPasswordField();

        // Botó de login
        loginButton = new Button("LOGIN");
        loginButton.setFont(Font.font("System", FontWeight.BOLD, 16));
        loginButton.getStyleClass().add("login-button");
        loginButton.setOnAction(e -> handleLogin());
        VBox.setMargin(loginButton, new Insets(10, 0, 0, 0));

        // Label per a missatges
        messageLabel = new Label("");
        messageLabel.getStyleClass().add("message-label");
        messageLabel.setVisible(false);

        // Link per crear compte
        Label signUpLabel = new Label("No tens compte? Registra't");
        signUpLabel.getStyleClass().add("signup-link");
        signUpLabel.setOnMouseClicked(e -> navigateToSignUp());
        signUpLabel.setStyle("-fx-cursor: hand; -fx-text-fill: #2196F3; -fx-underline: true;");
        VBox.setMargin(signUpLabel, new Insets(10, 0, 0, 0));

        // Afegir tots els components
        this.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                usernameField,
                passwordContainer,
                loginButton,
                messageLabel,
                signUpLabel);
    }

    /**
     * @brief Crea el camp de contrasenya amb botó de mostrar/ocultar
     */
    private HBox createPasswordField() {
        // PasswordField (ocult per defecte)
        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(310);
        passwordField.getStyleClass().add("login-field");

        // TextField visible (inicialment ocult)
        passwordFieldVisible = new TextField();
        passwordFieldVisible.setPromptText("Password");
        passwordFieldVisible.setPrefWidth(310);
        passwordFieldVisible.getStyleClass().add("login-field");
        passwordFieldVisible.setVisible(false);
        passwordFieldVisible.setManaged(false);

        // Sincronitzar els dos camps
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

        // StackPane per superposar els dos camps
        StackPane fieldStack = new StackPane();
        fieldStack.getChildren().addAll(passwordField, passwordFieldVisible);
        fieldStack.setMaxWidth(310);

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
            System.out.println("No s'ha pogut carregar la imatge ocultar.png");
        }

        togglePasswordButton.setOnAction(e -> togglePasswordVisibility());

        // Contenidor amb el camp i el botó
        HBox container = new HBox(5);
        container.setAlignment(Pos.CENTER);
        container.setMaxWidth(350);
        container.getChildren().addAll(fieldStack, togglePasswordButton);

        return container;
    }

    /**
     * @brief Alterna la visibilitat de la contrasenya
     */
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            // Mostrar contrasenya
            passwordFieldVisible.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordFieldVisible.setVisible(true);
            passwordFieldVisible.setManaged(true);
            passwordFieldVisible.requestFocus();
            passwordFieldVisible.positionCaret(passwordFieldVisible.getText().length());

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
            // Ocultar contrasenya
            passwordField.setText(passwordFieldVisible.getText());
            passwordFieldVisible.setVisible(false);
            passwordFieldVisible.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());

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
     * @brief Gestiona l'event del botó Login
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordVisible ? passwordFieldVisible.getText() : passwordField.getText();

        // Validar que els camps no estiguin buits
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Si us plau, omple tots els camps", false);
            return;
        }

        // Login a través del controlador de presentació
        String resultat = controladorPresentacio.loginUsuari(username, password);

        if (resultat.equals("Tot correcte")) {
            // Guardar només el username al SessionManager
            sessionManager.setUsuariActual(username);

            showMessage("Login exitós! Benvingut " + username, true);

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
     * @brief Navega a la vista de registre (SignUpView)
     */
    private void navigateToSignUp() {
        SignUpView signUpView = new SignUpView();
        Scene scene = new Scene(signUpView, 1000, 700);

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
