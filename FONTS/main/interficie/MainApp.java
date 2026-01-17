package interficie;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @class MainApp
 * @brief Classe principal de l'aplicació JavaFX
 *
 *        Punt d'entrada de l'aplicació amb interfície gràfica.
 *        Carrega la vista de benvinguda i configura la finestra principal.
 *
 * @author prop33.2
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Crear la vista de benvinguda (sense FXML)
            WelcomeView welcomeView = new WelcomeView();

            // Crear l'escena
            Scene scene = new Scene(welcomeView, 1000, 700);

            // Afegir l'estil CSS (si existeix)
            try {
                String cssPath = getClass().getResource("styles.css").toExternalForm();
                scene.getStylesheets().add(cssPath);
            } catch (Exception e) {
                System.out.println("Advertència: No s'ha pogut carregar styles.css");
            }

            // Configurar l'stage
            primaryStage.setTitle("Clustering de Enquestes - prop33.2");

            // Afegir icona a la finestra
            primaryStage.getIcons().add(new javafx.scene.image.Image(
                    getClass().getResourceAsStream("app-icon.png")));
            // Assignar l'escena al stage
            primaryStage.setScene(scene);

            // Configurar la finestra
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(600);
            primaryStage.setMinHeight(400);

            // Mostrar la finestra
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error carregant la vista de benvinguda: " + e.getMessage());
        }
    }

    /**
     * @brief Punt d'entrada de l'aplicació
     * @param args Arguments de la línia de comandes
     */
    public static void main(String[] args) {
        launch(args);
    }
}
