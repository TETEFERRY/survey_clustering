package interficie;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Dialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Optional;

import controladors.ControladorPresentacio;

/**
 * @class MainPage
 * @brief Vista de la pàgina principal.
 * 
 *        Permet a l'usuari gestionar les seves enquestes.
 *        L'usuari pot crear una enquesta nova, importar una ja feta i
 *        modificar, eliminar o exportar les seves.
 * 
 * @author Adrián Rodríguez
 */
public class MainPage extends BorderPane {

    /** Instància del gestor de sessió. */
    private SessionManager sessionManager;

    /** Instància del controlador de Presentació. */
    private ControladorPresentacio controladorPresentacio;

    /** Llistat d'enquestes que pot gestionar l'usuari actual. */
    VBox llistat_enquestes;

    /**
     * @brief Constructor principal de la vista MainPage.
     *        Inicialitza tota la vista, inicialitzant els paràmetres i cridant a
     *        totes les funcions per generar la UI.
     * 
     * @post Interfície construida.
     */
    public MainPage() {
        sessionManager = SessionManager.getInstance();
        controladorPresentacio = ControladorPresentacio.getInstance();
        llistat_enquestes = new VBox();
        initializeUI();
        System.out.println("Vista principal inicialitzada correctament.");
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
     *        Conté el títol de la secció, els botons per crear enquestes o
     *        importar-les i el llistat d'enquestes per gestionar.
     * @return Objecte que conté el descrit anteriorment.
     */
    private VBox createCenterContent() {
        VBox center_content = new VBox(25);
        center_content.setAlignment(Pos.TOP_CENTER);
        center_content.setPadding(new Insets(20));

        Label title = new Label("Gestor d'Enquestes");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.getStyleClass().add("main-title");
        center_content.getChildren().add(title);

        HBox top_bottons = new HBox(30);
        top_bottons.setAlignment(Pos.CENTER);
        top_bottons.setPadding(new Insets(10));

        Button crear = new Button("Crear Nova Enquesta");
        crear.getStyleClass().add("crear-button");
        crear.setOnAction(e -> navigateMenuCreacio(null));

        Button importar = new Button("Importar Enquesta");
        importar.getStyleClass().add("exportar-button");
        importar.setOnAction(e -> importarEnquesta());

        top_bottons.getChildren().addAll(crear, importar);
        center_content.getChildren().add(top_bottons);

        Label disponibles = new Label("Enquestes disponibles:");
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
     * @brief Canvia a la vista CreacioView.
     *        Es crida quan l'usuari prem el botó Crear Nova Enquesta.
     * @param eq Nom de l'enquesta en el cas en que es vulgui modificar en comptes
     *           de crear una nova.
     * @pre `eq` ha de ser una enquesta vàlida.
     * @post La vista actual és CreacioView.
     */
    private void navigateMenuCreacio(String eq) {
        CreacioView creacioView = new CreacioView(eq);
        Scene scene = new Scene(creacioView, 1000, 700);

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
     * @brief Lògica per seleccionar quina enquesta es vol importar.
     *        Es mostra un pop-up amb el llistat de les possibles enquestes que es
     *        poden importar.
     *        Hi han botons per importar les enquestes i un per cancel·lar la
     *        operació.
     */
    private void importarEnquesta() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Importar Enquesta");
        dialog.setHeaderText("Enquestes disponibles per importar:");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        ButtonType cancelar = new ButtonType("Cancel·lar", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(cancelar);

        dialog.setOnShown(e -> {
            Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelar);
            cancelButton.getStyleClass().add("eliminar-button");
        });

        ArrayList<String> enqs = controladorPresentacio.consultarEnquestesImportables();

        VBox llista = new VBox(10);
        llista.setPadding(new Insets(20));

        if (enqs.isEmpty()) {
            Label no_enq = new Label("No hi ha enquestes per importar.");
            no_enq.getStyleClass().add("login-subtitle");
            llista.getChildren().add(no_enq);
        } else {
            for (int i = 0; i < enqs.size(); ++i) {
                HBox enqBox = new HBox(15);
                enqBox.setAlignment(Pos.CENTER_LEFT);

                String nom_enq = enqs.get(i);

                Label nom = new Label(nom_enq);
                nom.setFont(Font.font("System", FontWeight.BLACK, 16));
                nom.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(nom, Priority.ALWAYS);

                Button imp = new Button("Importar");
                imp.getStyleClass().add("crear-button");
                imp.setOnAction(e -> {
                    if (!controladorPresentacio.importarEnquesta(nom_enq).equals("true")) {
                        mostraAlertaError("Error Importar",
                                "Error intern de l'aplicació. No s'ha pogut importar l'enquesta.");
                    }
                    dialog.setResult(null);
                    dialog.close();
                    crear_llistat();
                });

                enqBox.getChildren().addAll(nom, imp);
                llista.getChildren().add(enqBox);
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
     * @brief Genera el llistat d'enquestes que l'usuari pot gestionar.
     *        S'afegeixen botons a cada enquesta per modificar, eliminar i exportar.
     */
    private void crear_llistat() {
        llistat_enquestes.getChildren().clear();
        llistat_enquestes.setAlignment(Pos.CENTER);
        llistat_enquestes.setPadding(new Insets(20));
        llistat_enquestes.setStyle("-fx-background-color: white; ");

        ArrayList<String> enquestes = controladorPresentacio.consultarEnquestesPerModificar();
        for (int i = 0; i < enquestes.size(); ++i) {
            HBox fila = new HBox(10);
            fila.setAlignment(Pos.CENTER);
            fila.setPadding(new Insets(10));
            fila.setStyle("-fx-background-color: white; ");

            String nom_enquesta = enquestes.get(i);

            Label enq = new Label(nom_enquesta);
            enq.setFont(Font.font("System", FontWeight.BLACK, 16));
            fila.getChildren().add(enq);

            Button modificar = new Button("Modificar");
            modificar.getStyleClass().add("modificar-button");
            modificar.setOnAction(e -> navigateMenuCreacio(nom_enquesta));

            Button eliminar = new Button("Eliminar");
            eliminar.getStyleClass().add("eliminar-button");
            eliminar.setOnAction(e -> eliminarEnquesta(nom_enquesta));

            Button exportar = new Button("Exportar");
            exportar.getStyleClass().add("exportar-button");
            exportar.setOnAction(e -> exportarEnquesta(nom_enquesta));

            fila.getChildren().addAll(modificar, eliminar, exportar);

            llistat_enquestes.getChildren().add(fila);
        }
    }

    /**
     * @brief Elimina una enquesta d'un usuari.
     *        Al prèmer el botó eliminar d'una enquesta es mostra un pop-up on es
     *        pregunta a l'usuari si està segur que vol eliminar aquella enquesta.
     * @param nom_e Nom de l'enquesta a eliminar.
     * @pre L'enquesta `nom_e` ha d'existir a la base de dades i ha de pertànyer a
     *      l'usuari actual.
     * @post S'ha eliminat l'enquesta `nom_e`.
     */
    private void eliminarEnquesta(String nom_e) {
        Alert confirmacio = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacio.setTitle("Borrar Enquesta");
        confirmacio.setHeaderText(null);
        confirmacio.setContentText("Estas segur que vols borrar l'enquesta: " + nom_e + "?");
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
            if (!controladorPresentacio.borrarEnquesta(nom_e).equals("true")) {
                mostraAlertaError("Eliminar",
                        "Error intern de l'aplicació. No Existeix l'enquesta. Torna a carregar-la.");
            } else
                crear_llistat();
        }
    }

    /**
     * @brief Exporta una enquesta d'un usuari.
     *        Al prèmer el botó exportar es mostra un pop-up informatiu si s'ha
     *        realitzat l'acció correctament.
     *        En cas contrari es mostra un pop-up d'error.
     * @param nom_e Nom de l'enquesta a exportar.
     * @pre L'enquesta `nom_e` ha d'existir a la base de dades i ha de pertànyer a
     *      l'usuari actual.
     * @post S'ha exportat l'enquesta `nom_e`.
     */
    private void exportarEnquesta(String nom_e) {
        String error = "";
        if (!(error = controladorPresentacio.exportarEnquesta(nom_e)).equals("true")) {
            if (error.equals("L'enquesta no existeix")) {
                mostraAlertaError("Exportar", "No Existeix l'enquesta. Assegura't d'haver-la guardat prèviament.");
            } else if (error.equals("L'enquesta ja ha sigut exportada")) {
                mostraAlertaError("Exportar",
                        "Aquesta enquesta ja ha sigut exportada. Les enquestes només es poden exportar una vegada.");
            } else {
                mostraAlertaError("Exportar", error);
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Exportació");
            alert.setHeaderText(null);
            alert.setContentText("L'enquesta s'ha exportat correctament.");
            alert.showAndWait();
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

        // Marcar "Enquestes" com actiu
        btnEnquestes.getStyleClass().add("nav-button-active");

        // Navegació
        btnAnalisi.setOnAction(e -> navigateToAnalisiView());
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
     * @brief Canvia a la vista GestioRespostesView
     *        Es crida quan l'usuari prem el botó inferior Respostes
     * @post La vista actual és GestioRespostesView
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
     * @brief Mostra un pop-up d'error.
     *        L'usuari no pot fer res més que acceptar l'error.
     * @param titol    Títol de l'error.
     * @param missatge Missatge informatiu de l'error.
     * @post L'usuari queda informat de l'estat actual de l'aplicació.
     */
    private void mostraAlertaError(String titol, String missatge) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titol);
        alert.setHeaderText(null);
        alert.setContentText(missatge);
        alert.showAndWait();
    }
}