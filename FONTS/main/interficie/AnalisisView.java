package interficie;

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
import java.util.List;
import classes.cluster.Cluster;
import classes.respostaUsuari.RespostaUsuari;
import controladors.ControladorPresentacio;

/**
 * @class AnalisisView
 * @brief Vista per a la gestió i execució d'anàlisis de clustering
 *
 *        Permet seleccionar l'algoritme (K-means o K-means++),
 *        configurar el nombre de clusters (K) manualment o amb el mètode del
 *        colze,
 *        i seleccionar enquestes per analitzar.
 *
 * @author FerranC
 */
public class AnalisisView extends BorderPane {

    private SessionManager sessionManager;

    // Components de selecció d'algoritme
    private ToggleGroup algoritmeGroup;
    private RadioButton rbKMeans;
    private RadioButton rbKMeansPlusPlus;

    // Components de configuració de K
    private ToggleGroup kConfigGroup;
    private RadioButton rbManual;
    private RadioButton rbElbowMethod;
    private TextField tfKValue;

    // Components de llista d'enquestes
    private VBox enquestesContainer;
    private ToggleGroup enquestesGroup;
    private String selectedSurveyTitle;

    // Components de resultats
    private VBox resultsContainer;

    // Indicador de càrrega
    private VBox loadingBox;
    private ProgressIndicator loadingIndicator;
    private Label loadingLabel;
    private VBox centerContent; // Referència al contingut central per afegir/eliminar loadingBox

    // Botó d'execució
    private Button btnExecutar;

    /**
     * @brief Constructora de la vista d'anàlisi
     */
    public AnalisisView() {
        sessionManager = SessionManager.getInstance();
        initializeUI();
        System.out.println("Vista d'anàlisi inicialitzada correctament.");
    }

    /**
     * @brief Inicialitza tots els components de la interfície
     */
    private void initializeUI() {
        this.getStyleClass().add("main-page-container");

        // ===== TOP BAR: Usuari amb logout =====
        HBox topBar = createTopBar();
        this.setTop(topBar);

        // ===== CENTER: Contingut principal amb ScrollPane =====
        VBox centerContent = createCenterContent();
        ScrollPane scrollPane = new ScrollPane(centerContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        this.setCenter(scrollPane);

        // ===== BOTTOM: Barra de navegació =====
        HBox navBar = createNavigationBar();
        this.setBottom(navBar);
    }

    /**
     * @brief Crea la barra superior amb el nom d'usuari i menú desplegable
     */
    private HBox createTopBar() {
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(10));

        // Icona d'usuari
        ImageView userIcon = new ImageView();
        try {
            Image userImage = new Image(getClass().getResourceAsStream("usuario1.png"));
            userIcon.setImage(userImage);
            userIcon.setFitWidth(28);
            userIcon.setFitHeight(28);
            userIcon.setPreserveRatio(true);

            // Clip circular (sense fons, ja que la imatge té el seu propi fons)
            javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(14, 14, 14);
            userIcon.setClip(clip);

            System.out.println("Imatge carregada: " + userImage.getWidth() + "x" + userImage.getHeight());
        } catch (Exception e) {
            System.out.println("No s'ha pogut carregar usuario3.png");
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

        // Afegir badge "ADMIN" si és administrador
        if (ControladorPresentacio.getInstance().esAdmin().equals("true")) {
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
            // Color clar (blau) per la top bar d'Usuari normal
            topBar.setStyle("-fx-background-color: #3498db;");
        }

        return topBar;
    }

    /**
     * @brief Crea el contingut central amb tots els controls
     */
    private VBox createCenterContent() {
        VBox content = new VBox(25);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(30, 50, 30, 50));

        // Títol principal
        Label titleLabel = new Label("Anàlisi de Clustering");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        titleLabel.getStyleClass().add("main-title");

        // Secció de selecció d'algoritme
        VBox algoritmeSection = createAlgoritmeSection();

        // Secció de configuració de K
        VBox kConfigSection = createKConfigSection();

        // Secció de llista d'enquestes
        VBox enquestesSection = createEnquestesSection();

        // Botó d'execució
        btnExecutar = new Button("EXECUTAR ANÀLISI");
        btnExecutar.setFont(Font.font("System", FontWeight.BOLD, 16));
        btnExecutar.getStyleClass().add("execute-button");
        btnExecutar.setOnAction(e -> handleExecutar());

        // Indicador de càrrega (NO s'afegeix al layout inicialment)
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(60, 60);

        loadingLabel = new Label("Executant anàlisi, si us plau espera...");
        loadingLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        loadingLabel.setStyle("-fx-text-fill: #3498db;");

        loadingBox = new VBox(15);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.getChildren().addAll(loadingIndicator, loadingLabel);

        // Resultats
        resultsContainer = new VBox(20);
        resultsContainer.setAlignment(Pos.TOP_CENTER);
        resultsContainer.setPadding(new Insets(20, 0, 20, 0));

        content.getChildren().addAll(
                titleLabel,
                algoritmeSection,
                kConfigSection,
                enquestesSection,
                btnExecutar,
                resultsContainer);

        // Guardar referència al content per poder afegir/eliminar loadingBox
        centerContent = content;
        return content;
    }

    /**
     * @brief Crea la secció de selecció d'algoritme
     */
    private VBox createAlgoritmeSection() {
        VBox section = new VBox(10);
        section.getStyleClass().add("config-section");

        Label sectionTitle = new Label("Algoritme de Clustering");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 18));

        algoritmeGroup = new ToggleGroup();

        rbKMeans = new RadioButton("K-means");
        rbKMeans.setToggleGroup(algoritmeGroup);
        rbKMeans.setSelected(true);
        rbKMeans.getStyleClass().add("radio-option");

        rbKMeansPlusPlus = new RadioButton("K-means++");
        rbKMeansPlusPlus.setToggleGroup(algoritmeGroup);
        rbKMeansPlusPlus.getStyleClass().add("radio-option");

        section.getChildren().addAll(sectionTitle, rbKMeans, rbKMeansPlusPlus);
        return section;
    }

    /**
     * @brief Crea la secció de configuració del nombre de clusters (K)
     */
    private VBox createKConfigSection() {
        VBox section = new VBox(10);
        section.getStyleClass().add("config-section");

        Label sectionTitle = new Label("Configuració del nombre de clústers (K)");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 18));

        kConfigGroup = new ToggleGroup();

        // Opció manual
        rbManual = new RadioButton("Manual");
        rbManual.setToggleGroup(kConfigGroup);
        rbManual.setSelected(true);
        rbManual.getStyleClass().add("radio-option");

        // Camp per introduir K manualment
        HBox manualInputBox = new HBox(10);
        manualInputBox.setAlignment(Pos.CENTER_LEFT);
        Label kLabel = new Label("Nombre de clústers (K):");
        tfKValue = new TextField();
        tfKValue.setPromptText("Ex: 3");
        tfKValue.setPrefWidth(100);
        tfKValue.getStyleClass().add("login-field");
        manualInputBox.getChildren().addAll(kLabel, tfKValue);

        // Opció mètode del colze (automàtic)
        rbElbowMethod = new RadioButton("Mètode del colze (automàtic)");
        rbElbowMethod.setToggleGroup(kConfigGroup);
        rbElbowMethod.getStyleClass().add("radio-option");

        // Listener per habilitar/deshabilitar el camp de K manual
        kConfigGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            tfKValue.setDisable(newVal != rbManual);
        });

        section.getChildren().addAll(sectionTitle, rbManual, manualInputBox, rbElbowMethod);
        return section;
    }

    /**
     * @brief Crea la secció de llista d'enquestes (placeholder)
     */
    private VBox createEnquestesSection() {
        VBox section = new VBox(15);
        section.getStyleClass().add("config-section");

        Label sectionTitle = new Label("Enquestes disponibles per analitzar");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 18));

        enquestesContainer = new VBox(10);
        enquestesGroup = new ToggleGroup();

        ArrayList<String> titolsEnquestes = ControladorPresentacio.getInstance().consultarEnquestesPerAnalisi();

        if (titolsEnquestes.isEmpty()) {
            Label noEnquestes = new Label("No hi ha enquestes disponibles per analitzar.");
            noEnquestes.getStyleClass().add("placeholder-label");
            enquestesContainer.getChildren().add(noEnquestes);
        } else {
            for (String titol : titolsEnquestes) {
                RadioButton rb = new RadioButton(titol);
                rb.setToggleGroup(enquestesGroup);
                rb.getStyleClass().add("radio-option");
                rb.setUserData(titol);
                rb.setOnAction(e -> selectedSurveyTitle = (String) rb.getUserData());
                enquestesContainer.getChildren().add(rb);
            }
        }

        section.getChildren().addAll(sectionTitle, enquestesContainer);
        return section;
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

        // Fer que els botons ocupin el mateix ample
        btnEnquestes.setMaxWidth(Double.MAX_VALUE);
        btnRespostes.setMaxWidth(Double.MAX_VALUE);
        btnAnalisi.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnEnquestes, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(btnRespostes, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(btnAnalisi, javafx.scene.layout.Priority.ALWAYS);

        // Marcar "Anàlisi" com actiu
        btnAnalisi.getStyleClass().add("nav-button-active");

        // Navegació
        btnEnquestes.setOnAction(e -> navigateToEnquestaView());
        btnRespostes.setOnAction(e -> navigateToGestioRespostesView());

        // Afegir botó "Gestionar Usuaris" només si és Admin
        if (ControladorPresentacio.getInstance().esAdmin().equals("true")) {
            Button btnGestionarUsuaris = new Button("Gestionar Usuaris");
            btnGestionarUsuaris.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnGestionarUsuaris, javafx.scene.layout.Priority.ALWAYS);
            btnGestionarUsuaris.setOnAction(e -> navigateToGestionarUsuaris());
            navBar.getChildren().addAll(btnEnquestes, btnRespostes, btnAnalisi, btnGestionarUsuaris);
        } else {
            navBar.getChildren().addAll(btnEnquestes, btnRespostes, btnAnalisi);
        }

        return navBar;
    }

    /**
     * @brief Gestiona l'event del botó Executar
     */
    private void handleExecutar() {
        if (selectedSurveyTitle == null || selectedSurveyTitle.isEmpty()) {
            showAlert("Error", "Si us plau, selecciona una enquesta per analitzar.");
            return;
        }

        // Mostrar indicador de càrrega (afegir-lo al layout)
        if (!centerContent.getChildren().contains(loadingBox)) {
            // Afegir loadingBox abans de resultsContainer
            int resultsIndex = centerContent.getChildren().indexOf(resultsContainer);
            centerContent.getChildren().add(resultsIndex, loadingBox);
        }
        resultsContainer.getChildren().clear();
        btnExecutar.setDisable(true);

        // Executar l'anàlisi en un thread separat per no bloquejar la UI
        javafx.concurrent.Task<Void> task = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                // Obtenir algoritme seleccionat com a String ("1" = K-means, "2" = K-means++)
                String algoritmeEscollit = rbKMeans.isSelected() ? "1" : "2";

                // Obtenir configuració de K
                boolean usarMetodoColze = rbElbowMethod.isSelected();
                String kManual;

                if (!usarMetodoColze) {
                    // Mode manual: validar i obtenir K
                    String kValue = tfKValue.getText().trim();
                    if (kValue.isEmpty()) {
                        javafx.application.Platform.runLater(() -> {
                            showAlert("Error", "Si us plau, introdueix un valor per K.");
                            resetLoadingState();
                        });
                        return null;
                    }
                    try {
                        int k = Integer.parseInt(kValue);
                        if (k <= 0) {
                            javafx.application.Platform.runLater(() -> {
                                showAlert("Error", "El valor de K ha de ser un nombre positiu.");
                                resetLoadingState();
                            });
                            return null;
                        }
                        kManual = kValue;
                    } catch (NumberFormatException e) {
                        javafx.application.Platform.runLater(() -> {
                            showAlert("Error", "El valor de K ha de ser un nombre enter.");
                            resetLoadingState();
                        });
                        return null;
                    }
                } else {
                    // Mètode del colze: K = -1
                    kManual = "-1";
                }

                // Cridar al controlador de presentació amb els paràmetres com a strings
                try {
                    String resultatText = ControladorPresentacio.getInstance()
                            .executaAnalisiEnquesta(selectedSurveyTitle, algoritmeEscollit, kManual);

                    if (resultatText.startsWith("El titol no correspon") ||
                            resultatText.startsWith("L'algorisme escollit") ||
                            resultatText.startsWith("La k ha de ser") ||
                            resultatText.startsWith("L'algorisme introduït")) {
                        javafx.application.Platform.runLater(() -> {
                            showAlert("Error a l'anàlisi", resultatText);
                            resetLoadingState();
                        });
                        return null;
                    }

                    // Obtenir els objectes Cluster reals per a la visualització gràfica
                    List<Cluster> clusters = ControladorPresentacio.getInstance().obtenirResultatClustering();

                    // Actualitzar la UI en el thread de JavaFX
                    javafx.application.Platform.runLater(() -> {
                        resetLoadingState();
                        showClusteringResults(clusters);
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        showAlert("Error", "Error executant l'anàlisi:\n" + e.getMessage());
                        resetLoadingState();
                    });
                    e.printStackTrace();
                }
                return null;
            }
        };

        // Executar el task en un thread separat
        new Thread(task).start();
    }

    /**
     * @brief Reseteja l'estat de càrrega
     */
    private void resetLoadingState() {
        // Eliminar loadingBox del layout
        centerContent.getChildren().remove(loadingBox);
        btnExecutar.setDisable(false);
    }

    /**
     * @brief Mostra un diàleg d'alerta
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * @brief Gestiona el logout de l'usuari
     */
    private void handleLogout() {
        sessionManager.logout();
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
     * @brief Navega a la vista d'enquestes (MainPage)
     */
    private void navigateToEnquestaView() {
        MainPage enquestaView = new MainPage();
        Scene scene = new Scene(enquestaView, 1000, 700);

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

    /**
     * @brief Mostra els resultats del clustering a la interfície
     * @param clusters Llista de clusters a mostrar
     */
    private void showClusteringResults(List<Cluster> clusters) {
        resultsContainer.getChildren().clear();

        if (clusters == null || clusters.isEmpty()) {
            return;
        }

        // ===== ESTADÍSTIQUES GENERALS =====
        VBox statsCard = new VBox(12);
        statsCard.getStyleClass().add("cluster-stats-card");
        statsCard.setMaxWidth(700);
        // grafica
        Label resultsTitle = new Label("Resultats de l'Anàlisi");
        resultsTitle.getStyleClass().add("cluster-stats-title");

        // Obtenir Silhouette Index
        double silhouetteIndex = ControladorPresentacio.getInstance().obtenirSilhouetteIndex();
        String silhouetteInterpretation = ControladorPresentacio.getInstance()
                .interpretarSilhouette(silhouetteIndex);

        // Determinar classe CSS segons la qualitat
        String silhouetteClass;
        if (silhouetteIndex > 0.7)
            silhouetteClass = "silhouette-excellent";
        else if (silhouetteIndex > 0.5)
            silhouetteClass = "silhouette-good";
        else if (silhouetteIndex > 0.25)
            silhouetteClass = "silhouette-acceptable";
        else if (silhouetteIndex > 0)
            silhouetteClass = "silhouette-poor";
        else
            silhouetteClass = "silhouette-bad";

        Label clustersCount = new Label("• Nombre de clústers: " + clusters.size());
        clustersCount.getStyleClass().add("cluster-stats-item");

        Label silhouetteLabel = new Label(
                String.format("• Silhouette Index: %.4f (%s)", silhouetteIndex, silhouetteInterpretation));
        silhouetteLabel.getStyleClass().addAll("cluster-stats-item", silhouetteClass);

        statsCard.getChildren().addAll(resultsTitle, clustersCount, silhouetteLabel);
        resultsContainer.getChildren().add(statsCard);

        // ===== TARJETES DE CLUSTERS =====
        String[] clusterColors = { "#3498db", "#e74c3c", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c", "#e67e22" };

        for (int i = 0; i < clusters.size(); i++) {
            Cluster cluster = clusters.get(i);
            String color = clusterColors[i % clusterColors.length];

            // Contenidor principal del cluster
            VBox clusterCard = new VBox(0);
            clusterCard.getStyleClass().add("cluster-card");
            clusterCard.setMaxWidth(700);

            // Header amb color
            HBox header = new HBox();
            header.getStyleClass().add("cluster-header");
            header.setStyle("-fx-background-color: " + color + ";");

            String headerText = String.format("Clúster %d (%d individus)", cluster.getId(),
                    cluster.obtenirRespostes().size());
            Label headerLabel = new Label(headerText);
            headerLabel.getStyleClass().add("cluster-header-label");

            header.getChildren().add(headerLabel);

            // Body del cluster
            VBox body = new VBox();
            body.getStyleClass().add("cluster-body");

            // Centroide
            Label centroidTitle = new Label(" Centroide:");
            centroidTitle.getStyleClass().add("cluster-section-title");

            StringBuilder centroideStr = new StringBuilder();
            RespostaUsuari centroide = cluster.getCentroide();
            if (centroide != null && centroide.size() > 0) {
                centroideStr.append("[");
                for (int j = 0; j < centroide.size(); j++) {
                    Object valor = centroide.get(j).getResposta();
                    centroideStr.append(valor != null ? valor.toString() : "null");
                    if (j < centroide.size() - 1)
                        centroideStr.append(", ");
                }
                centroideStr.append("]");
            } else {
                centroideStr.append("[sense centroide]");
            }

            Label centroidLabel = new Label(centroideStr.toString());
            centroidLabel.getStyleClass().add("cluster-centroid-text");
            centroidLabel.setWrapText(true);

            // Desplegable per als membres
            ArrayList<RespostaUsuari> membres = cluster.obtenirRespostes();
            TitledPane membersPane = new TitledPane();
            membersPane.setText(String.format(" Veure membres (%d)", membres.size()));
            membersPane.setExpanded(false);
            membersPane.getStyleClass().add("members-pane-title");

            // Contingut del desplegable: FlowPane amb badges
            javafx.scene.layout.FlowPane membersFlow = new javafx.scene.layout.FlowPane();
            membersFlow.getStyleClass().add("members-flow-pane");
            membersFlow.setHgap(8);
            membersFlow.setVgap(8);

            for (RespostaUsuari membre : membres) {
                Label memberBadge = new Label(membre.getUsuari().getNom());
                memberBadge.getStyleClass().add("member-badge");
                membersFlow.getChildren().add(memberBadge);
            }

            membersPane.setContent(membersFlow);

            body.getChildren().addAll(centroidTitle, centroidLabel, membersPane);

            clusterCard.getChildren().addAll(header, body);
            resultsContainer.getChildren().add(clusterCard);
        }
    }

    /**
     * @brief Navega a la vista de gestió d'usuaris (només Admin)
     */
    private void navigateToGestionarUsuaris() {
        GestionarUsuarisView gestionarView = new GestionarUsuarisView();
        Scene scene = new Scene(gestionarView, 1000, 700);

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
