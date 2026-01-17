package interficie;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Optional;

import controladors.ControladorPresentacio;

/**
 * @class GestioRespostesView
 * @brief Vista de la gestió de respostes.
 * 
 *        Permet a l'usuari gestionar les enquestes que pot respondre. L'usuari
 *        pot respondre les enquestes que ha importat / exportat a la secció
 *        d'enquestes. També pot eliminar la seva resposta.
 * 
 *        També pot importar respostes d'altres usuaris per fer l'anàlisi
 *        d'aquestes o afegir la seva resposta.
 * 
 * @author Adrián Rodríguez
 */
public class GestioRespostesView extends BorderPane {

    /** Instància del gestor de sessió. */
    private SessionManager sessionManager;

    /** Instància del controlador de Presentació. */
    private ControladorPresentacio controladorPresentacio;

    /** Llistat d'enquestes que pot respondre l'usuari actual. */
    VBox llistat_enquestes;

    /**
     * @brief Constructor principal de la vista GestioRespostesView
     *        Inicialitza tota la vista, inicialitzant els paràmetres i cridant a
     *        totes les funcions per generar la UI.
     * 
     * @post Interfície construida.
     */
    public GestioRespostesView() {
        sessionManager = SessionManager.getInstance();
        controladorPresentacio = ControladorPresentacio.getInstance();
        llistat_enquestes = new VBox();
        initializeUI();
        System.out.println("Menú Gestió Respostes inicialitzat correctament.");
    }

    /**
     * @brief Genera les diferents seccions de la interfície.
     */
    private void initializeUI() {
        this.getStyleClass().add("main-page-container");

        // ===== TOP BAR: Usuari amb logout =====
        HBox topBar = createTopBar();
        this.setTop(topBar);

        // ===== CENTER: Contingut princcipal amb ScrollPane =====
        VBox centerContent = createCenterContent();
        this.setCenter(centerContent);

        // ===== BOTTOM: Barra de navegació =====
        HBox navBar = createNavigationBar();
        this.setBottom(navBar);
    }

    /**
     * @brief Genera la part superior de la interfície.
     *        Només afegeix l'usuari que ha fet login i la lògica necessària per fer
     *        logout.
     * @return Objecte per posar a la part superior.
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
     * @brief Genera el contingut del centre de la pantalla.
     *        Conté el títol de la secció, els botons per respondre enquestes o
     *        eliminar les respostes ja existents d'aquest usuari.
     * @return Objecte que conté el descrit anteriorment.
     */
    private VBox createCenterContent() {
        VBox center_content = new VBox(25);
        center_content.setAlignment(Pos.TOP_CENTER);
        center_content.setPadding(new Insets(20));

        Label title = new Label("Gestionar Respostes d'Enquestes");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.getStyleClass().add("main-title");
        center_content.getChildren().add(title);

        HBox top_bottons = new HBox(30);
        top_bottons.setAlignment(Pos.CENTER);
        top_bottons.setPadding(new Insets(10));

        Button importar = new Button("Importar Resposta");
        importar.getStyleClass().add("exportar-button");
        importar.setOnAction(e -> importarResposta());

        top_bottons.getChildren().addAll(importar);
        center_content.getChildren().add(top_bottons);

        Label disponibles = new Label("Enquestes disponibles per respondre:");
        disponibles.setFont(Font.font("System", FontWeight.NORMAL, 16));
        disponibles.getStyleClass().add("login-subtitle");
        center_content.getChildren().add(disponibles);

        crear_llistat();

        ScrollPane scroll = new ScrollPane(llistat_enquestes);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("config-section");
        center_content.getChildren().add(scroll);

        return center_content;
    }

    /**
     * @brief Lògica per seleccionar quin conjunt de respostes es vol importar.
     *        Es mostra un pop-up amb el llistat de les possibles respostes que es
     *        poden importar.
     *        Hi han botons per importar les respostes i un per cancel·lar la
     *        operació.
     */
    private void importarResposta() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Importar Resposta");
        dialog.setHeaderText("Respostes disponibles per importar:");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        ButtonType cancelar = new ButtonType("Cancel·lar", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(cancelar);

        dialog.setOnShown(e -> {
            Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelar);
            cancelButton.getStyleClass().add("eliminar-button");
        });

        ArrayList<String> resp = controladorPresentacio.consultarRespostesImportables();

        VBox llista = new VBox(10);
        llista.setPadding(new Insets(20));

        if (resp.isEmpty()) {
            Label no_enq = new Label("No hi ha respostes per importar.");
            no_enq.getStyleClass().add("login-subtitle");
            llista.getChildren().add(no_enq);
        } else {
            for (int i = 0; i < resp.size(); ++i) {
                HBox respBox = new HBox(15);
                respBox.setAlignment(Pos.CENTER_LEFT);

                String nom_resp = resp.get(i);

                Label nom = new Label(nom_resp);
                nom.setFont(Font.font("System", FontWeight.BLACK, 16));
                nom.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(nom, Priority.ALWAYS);

                Button imp = new Button("Importar");
                imp.getStyleClass().add("crear-button");
                imp.setOnAction(e -> {
                    String error = "";
                    if (!(error = controladorPresentacio.importarRespostes(nom_resp)).equals("true")) {
                        mostraAlertaError("Error Importar",
                                "Error. No és possible importar les respostes. " + error);
                    }
                    dialog.setResult(null);
                    dialog.close();
                    crear_llistat();
                });

                respBox.getChildren().addAll(nom, imp);
                llista.getChildren().add(respBox);
            }
        }

        ScrollPane scroll = new ScrollPane(llista);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(400);
        scroll.setPrefWidth(500);

        dialog.getDialogPane().setContent(scroll);

        dialog.showAndWait();
    }

    /**
     * @brief Genera el llistat d'enquestes que l'usuari pot respondre.
     *        S'afegeixen botons a cada enquesta per respondre i eliminar.
     */
    private void crear_llistat() {
        llistat_enquestes.getChildren().clear();
        llistat_enquestes.setAlignment(Pos.CENTER);
        llistat_enquestes.setPadding(new Insets(20));
        llistat_enquestes.setStyle("-fx-background-color: white; ");

        ArrayList<String> enquestes = controladorPresentacio.consultarEnquestesPerRespondre();

        for (int i = 0; i < enquestes.size(); ++i) {
            HBox fila = new HBox(10);
            fila.setAlignment(Pos.CENTER);
            fila.setPadding(new Insets(10));
            fila.setStyle("-fx-background-color: white; ");

            String[] parts = enquestes.get(i).split(";");

            String nom_enquesta = parts[0];
            String resposta = parts[1];

            Label enq = new Label(nom_enquesta);
            enq.setFont(Font.font("System", FontWeight.BLACK, 16));
            fila.getChildren().add(enq);

            CheckBox resp = new CheckBox("Resposta");
            resp.getStyleClass().add("status-checkbox");
            resp.setMouseTransparent(true);
            resp.setFocusTraversable(true);
            if (resposta.equals("s")) {
                resp.setSelected(true);
            } else {
                resp.setSelected(false);
            }

            Button respondre = new Button("Respondre");
            respondre.getStyleClass().add("crear-button");
            respondre.setOnAction(e -> respondreEnquesta(nom_enquesta));
            if (resposta.equals("s")) {
                respondre.setDisable(true);
            } else {
                respondre.setDisable(false);
            }

            Button eliminar = new Button("Eliminar");
            eliminar.getStyleClass().add("eliminar-button");
            eliminar.setOnAction(e -> eliminarResposta(nom_enquesta));

            if (resposta.equals("n")) {
                eliminar.setDisable(true);
            } else {
                eliminar.setDisable(false);
            }

            fila.getChildren().addAll(resp, respondre, eliminar);

            llistat_enquestes.getChildren().add(fila);
        }
    }

    /**
     * @brief Canvia a la vista RespondreView.
     *        Es crida quan l'usuari prem el botó Respondre Enquesta.
     * @param eq Nom de l'enquesta que es vol respondre
     * @pre `eq` ha de ser una enquesta vàlida, que l'usuari tingui disponible per
     *      respondre.
     * @post La vista actual és CreacioView.
     */
    private void respondreEnquesta(String eq) {
        RespondreView respondreView = new RespondreView(eq);
        Scene scene = new Scene(respondreView, 1000, 700);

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
     * @brief Elimina la resposta d'un usuari.
     *        Al prèmer el botó es mostra un pop-up on l'usuari confirma que vol
     *        eliminar la seva resposta a aquella enquesta. L'usuari pot seguir
     *        contestant-la.
     * @param nom_e Nom de l'enquesta a eliminar la resposta.
     * @pre L'enquesta `nom-e` ha d'existir a la base de dades i estar disponible
     *      per a l'usuari.
     * @post S'ha eliminat la resposta de l'usuari actual de l'enquesta `nom_e`.
     */
    private void eliminarResposta(String nom_e) {
        Alert confirmacio = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacio.setTitle("Borrar Resposta");
        confirmacio.setHeaderText(null);
        confirmacio.setContentText("Estas segur que vols borrar la resposta de l'enquesta: " + nom_e + "?");
        confirmacio.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        ButtonType botoSi = new ButtonType("Sí", ButtonData.OK_DONE);
        ButtonType botoNo = new ButtonType("No", ButtonData.CANCEL_CLOSE);
        confirmacio.getButtonTypes().setAll(botoNo, botoSi);

        confirmacio.setOnShown(e -> {
            Button siButton = (Button) confirmacio.getDialogPane().lookupButton(botoSi);
            siButton.getStyleClass().add("eliminar-button");

            Button noButton = (Button) confirmacio.getDialogPane().lookupButton(botoNo);
            noButton.getStyleClass().add("exportar-button");
        });

        Optional<ButtonType> result = confirmacio.showAndWait();

        if (result.isPresent() && result.get() == botoSi) {
            if (!controladorPresentacio.borrarResposta(nom_e).equals("true")) {
                mostraAlertaError("Eliminar",
                        "Error intern de l'aplicació. No Existeix la resposta. Torna a carregar-la.");
            } else
                crear_llistat();
        }
    }

    /**
     * @brief Crea la barra de navegació inferior.
     *        S'utilitza per navegar entre aquesta vista i la de gestió de respostes
     *        i anàlisi.
     * @return L'objecte que conté els elements necessaris.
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

        // Marcar "Respostes" com actiu
        btnRespostes.getStyleClass().add("nav-button-active");

        // Navegació
        btnEnquestes.setOnAction(e -> navigateToMainPage());
        btnAnalisi.setOnAction(e -> navigateToAnalisiView());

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
     * @brief Canvia a la vista MainPage.
     *        Es crida quan l'usuari prem el botó inferior Enquestes.
     * @post La vista actual és MainPage.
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
     * @brief Canvia a la vista AnalisiView.
     *        Es crida quan l'usuari prem el botó inferior Anàlisi.
     * @post La vista actual és AnalisiView.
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
     * @brief Navega a la vista de gestió d'usuaris (només Admin)
     * @post La vista actual és GestionarUsuarisView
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

    /**
     * @brief Gestiona el log out de l'usuari actual.
     * @post L'usuari actual ha deixat de ser l'usuari actual.
     */
    private void handleLogout() {
        sessionManager.logout();
        navigateToLogin();
    }

    /**
     * @brief Canvia a la vista LoginView
     *        Es crida quan l'usuari actual fa logout.
     * @post La vista actual és LoginView.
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
     * @brief Mostra un pop-up d'error.
     *        L'usuari no pot fer res més que acceptar l'error.
     * @param titol    Títol de l'error.
     * @param missatge Missatge informatiu de l'error.
     * @post L'usuari queda informat de l'estat actual de l'aplicació.
     */
    private void mostraAlertaError(String titol, String missatge) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle((titol));
        alert.setHeaderText(null);
        alert.setContentText(missatge);
        alert.showAndWait();
    }
}
