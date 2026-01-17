package interficie;

import controladors.ControladorPresentacio;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * @class WelcomeView
 * @brief Vista de benvinguda de l'aplicació
 *
 *        Crea la interfície de benvinguda de forma programàtica.
 *        Es comunica amb ControladorPresentacio per respectar l'arquitectura de
 *        3 capes.
 *
 * @author prop33.2
 */
public class WelcomeView extends VBox {

    private ControladorPresentacio controladorPresentacio;
    private Button enterButton;

    /**
     * @brief Constructora de la vista de benvinguda
     */
    public WelcomeView() {
        controladorPresentacio = ControladorPresentacio.getInstance();
        initializeUI();
        System.out.println("Vista de benvinguda inicialitzada correctament.");
    }

    /**
     * @brief Inicialitza tots els components de la interfície
     */
    private void initializeUI() {
        // Configuració del contenidor principal
        this.setAlignment(Pos.CENTER);
        this.setSpacing(30);
        this.setPadding(new Insets(50));
        this.getStyleClass().add("welcome-container");

        // Títol principal
        Label titleLabel = new Label("Clustering de Enquestes");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 48));
        titleLabel.getStyleClass().add("title");

        // Subtítol amb el nom del grup
        Label subtitleLabel = new Label("Grup 33.2");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
        subtitleLabel.getStyleClass().add("subtitle");

        // Descripció
        Label descriptionLabel = new Label("Sistema de clustering per a l'anàlisi d'enquestes");
        descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        descriptionLabel.getStyleClass().add("description");
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(500);
        descriptionLabel.setAlignment(Pos.CENTER);

        // Botó Enter
        enterButton = new Button("ENTER");
        enterButton.setFont(Font.font("System", FontWeight.BOLD, 18));
        enterButton.getStyleClass().add("enter-button");
        enterButton.setOnAction(e -> handleEnterButton());
        VBox.setMargin(enterButton, new Insets(20, 0, 0, 0));

        // Afegir tots els components al contenidor
        this.getChildren().addAll(titleLabel, subtitleLabel, descriptionLabel, enterButton);
    }

    /**
     * @brief Gestiona l'event del botó Enter
     */
    private void handleEnterButton() {
        System.out.println("Botó Enter premut!");
        System.out.println("Navegant a la vista de login...");

        // Navegar a LoginView
        navigateToLogin();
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
