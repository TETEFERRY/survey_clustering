package interficie;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import controladors.ControladorPresentacio;

import java.util.ArrayList;

/**
 * @class RespondreView
 * @brief Vista per respondre enquestes.
 *        Permet a l'usuari respondre una enquesta. Es mostren totes les
 *        preguntes que té l'enquesta i segons el tipus d'aquesta l'usuari pot
 *        respondre d'una manera o una altra.
 * 
 *        Es mostre amb un * les preguntes que són obligatòries respondre. Si
 *        l'usuari no respon alguna pregunta que és obligatòria, no es pot
 *        guardar la resposta i es demana a l'usuari que la respongui.
 * 
 * @author Adrián Rodríguez
 */
public class RespondreView extends BorderPane {

    /** Instància del gestor de sessió. */
    SessionManager sessionManager;

    /** Instància del controlador de Presentació. */
    ControladorPresentacio controladorPresentacio;

    /** Nom de l'enquesta que es vol respondre. */
    String nom_enquesta;

    /** Vector que guarda els diferents tipus de cada pregunta. */
    ArrayList<String> tipus_preg;

    /** Vector que guarda quines preguntes són opcionals i quines no. */
    ArrayList<Boolean> opcional_preg;

    /**
     * Vector que guarda els camps on l'usuari respon les preguntes de tipus lliure
     * o numèrica.
     */
    ArrayList<TextField> lliures_numeriques;

    /**
     * Vector que guarda quina opció selecciona l'usuari de les preguntes de tipus
     * ordenada i no ordenada.
     */
    ArrayList<ToggleGroup> opcio_unica;

    /**
     * Vector que guarda les opcions que selecciona l'usuari a les preguntes de
     * tipus múltiple.
     */
    ArrayList<ArrayList<CheckBox>> multiple;

    /**
     * @brief Constructor principal de la vista RespondreView.
     *        Inicialitza tota la vista, els seus paràmetres i crida a totes les
     *        funcions per generar la UI.
     * 
     *        Inicialitza la vista amb les preguntes ja llestes perquè l'usuari les
     *        pugui respondre.
     * 
     * @param enq Nom de l'enquesta que es vol respondre.
     * @pre `enq` ha de ser un nom d'enquesta vàlid, és a dir, ha d'existir a la
     *      base de dades i ha d'estar disponible perquè l'usuari la pugui
     *      respondre.
     * @post Interfície construida.
     */
    public RespondreView(String enq) {
        sessionManager = SessionManager.getInstance();
        controladorPresentacio = ControladorPresentacio.getInstance();
        nom_enquesta = enq;
        tipus_preg = new ArrayList<String>();
        opcional_preg = new ArrayList<Boolean>();
        lliures_numeriques = new ArrayList<TextField>();
        opcio_unica = new ArrayList<ToggleGroup>();
        multiple = new ArrayList<ArrayList<CheckBox>>();
        initializeUI();
        System.out.println("Menú Respondre inicialitzat correctament.");
    }

    /**
     * @brief Genera les diferents seccions de la interfície.
     *        Afegeix una petita instrucció per anunciar a l'usuari que ja pot
     *        respondre.
     */
    private void initializeUI() {
        this.getStyleClass().add("main-page-container");

        // ===== TOP BAR: Usuari amb logout =====
        StackPane topBar = createTopBar();
        this.setTop(topBar);

        // ===== CENTER: Contingut princcipal amb ScrollPane =====
        VBox preguntes = createCenterContent();
        VBox container = new VBox(20);
        container.setPadding(new Insets(40));

        Label instruccions = new Label(
                "Respon a les següents preguntes de l'enquesta. Les preguntes marcades amb * són obligatòries.");
        instruccions.setFont(Font.font("System", FontWeight.NORMAL, 16));
        instruccions.getStyleClass().add("login-subtitle");

        ScrollPane scroll = new ScrollPane(preguntes);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; " + "-fx-border-color: transparent;");
        container.getChildren().addAll(instruccions, scroll);
        this.setCenter(container);

        // ===== BOTTOM: Barra de navegació =====
        HBox navBar = lowerButtons();
        this.setBottom(navBar);
    }

    /**
     * @brief Genera la part superior de la interfície.
     *        Afegeix l'usuari que ha fet login i la lògica necessària per fer
     *        logout.
     * @return Objecte per posar a la part superior.
     */
    private StackPane createTopBar() {
        StackPane topBar = new StackPane();
        topBar.setPadding(new Insets(20));

        Label title = new Label(nom_enquesta);
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.getStyleClass().add("main-title");
        StackPane.setAlignment(title, Pos.CENTER);

        HBox userBox = new HBox(10);
        userBox.setAlignment(Pos.CENTER_RIGHT);
        userBox.setPadding(new Insets(10));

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
            title.setStyle("-fx-text-fill: white;");

            Label adminBadge = new Label("ADMIN");
            adminBadge.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; " +
                    "-fx-padding: 2 8 2 8; -fx-background-radius: 10; " +
                    "-fx-font-size: 10; -fx-font-weight: bold;");
            userBox.getChildren().addAll(userIcon, userName, adminBadge);
            // Color fosc per la top bar d'Admin
            topBar.setStyle("-fx-background-color: #2c3e50;");
        } else {
            userBox.getChildren().addAll(userIcon, userName);
            // Color clar (blau) per la top bar d'Usuari normal
            topBar.setStyle("-fx-background-color: #3498db;");
            title.setStyle("-fx-text-fill: white;");
        }

        StackPane.setAlignment(userBox, Pos.CENTER_LEFT);

        topBar.getChildren().addAll(title, userBox);

        return topBar;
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
     * @brief Genera el contingut del centre de la pantalla.
     *        Conté la lògica necessària perquè l'usuari pugui respondre còmodament
     *        l'enquesta.
     * @return Retorna el contenidor que conté tota la implementació.
     */
    private VBox createCenterContent() {
        VBox enquestaBox = new VBox(40);
        enquestaBox.getStyleClass().add("config-section");
        enquestaBox.setPadding(new Insets(20));

        controladorPresentacio.inicialitzarNovaResposta(nom_enquesta);

        int num_preguntes = Integer.parseInt(controladorPresentacio.obtenirNumPreguntesEnquestaResp(nom_enquesta));
        for (int i = 0; i < num_preguntes; ++i) {
            String index = String.valueOf(i);
            String preg = controladorPresentacio.obtenirPreguntaEnquestaResp(nom_enquesta, index);
            String tipus = controladorPresentacio.obtenirTipusPreguntaEnquestaResp(nom_enquesta, index);
            Boolean opcional = controladorPresentacio.esOpcional(index).equals("true");

            tipus_preg.add(tipus);
            opcional_preg.add(opcional);

            VBox container = new VBox(15);

            Label pregLabel = new Label((i + 1) + ")" + ((opcional) ? " " : "* ") + preg);
            pregLabel.setFont(Font.font("System", FontWeight.BLACK, 16));
            container.getChildren().add(pregLabel);

            ArrayList<String> op;

            switch (tipus) {
                case "Lliure":
                    afegir_pregunta_lliure(container);
                    break;
                case "Numerica":
                    afegir_pregunta_numerica(container);
                    break;
                case "QualitativaOrdenada":
                    op = controladorPresentacio.consultarPossibilitatsPreguntaQualitativaOrdenada(index);
                    afegir_pregunta_una_opcio(container, op, opcional);
                    break;
                case "QualitativaNoOrdenada":
                    op = controladorPresentacio.consultarPossibilitatsPreguntaQualitativaNoOrdenada(index);
                    afegir_pregunta_una_opcio(container, op, opcional);
                    break;
                case "MultipleChoice":
                    op = controladorPresentacio.consultarPossibilitatsPreguntaMultipleChoice(index);
                    afegir_pregunta_multiple(container, op);
                    break;
            }

            enquestaBox.getChildren().add(container);
        }

        return enquestaBox;
    }

    /**
     * @brief Funció que s'utuilitza per afegir una pregunta amb resposta lliure.
     *        Per cada pregunta lliure que conté l'enquesta es crida a aquesta
     *        funció, que l'afegeix al contingut central i prepara els camps perquè
     *        l'usuari la pugui respondre, afegint-los als atributs per més tard
     *        guardar la resposta.
     * @param container Contenidor que conté el títol de la pregunta i on s'han
     *                  d'afegir els camps per respondre-la.
     * @pre `container` ha de respondre al contenidor que conté la pregunta on es
     *      vol afegir la lògica per respondre-la.
     * @post S'han afegit els camps necessàris per respondre la pregunta.
     */
    private void afegir_pregunta_lliure(VBox container) {
        TextField resp = new TextField();
        resp.setPromptText("Introdueix la teva resposta");
        resp.getStyleClass().add("login-field");
        resp.setMaxWidth(Double.MAX_VALUE);

        container.getChildren().add(resp);

        lliures_numeriques.add(resp);
        opcio_unica.add(null);
        multiple.add(null);
    }

    /**
     * @brief Funció que s'utuilitza per afegir una pregunta amb resposta numèrica.
     *        Per cada pregunta numèrica que conté l'enquesta es crida a aquesta
     *        funció, que l'afegeix al contingut central i prepara els camps perquè
     *        l'usuari la pugui respondre, afegint-los als atributs per més tard
     *        guardar la resposta.
     * @param container Contenidor que conté el títol de la pregunta i on s'han
     *                  d'afegir els camps per respondre-la.
     * @pre `container` ha de respondre al contenidor que conté la pregunta on es
     *      vol afegir la lògica per respondre-la.
     * @post S'han afegit els camps necessàris per respondre la pregunta.
     */
    private void afegir_pregunta_numerica(VBox container) {
        TextField resp = new TextField();
        resp.setPromptText("Num");
        resp.getStyleClass().add("login-field");
        resp.setMaxWidth(100);

        container.getChildren().add(resp);

        lliures_numeriques.add(resp);
        opcio_unica.add(null);
        multiple.add(null);
    }

    /**
     * @brief Funció que s'utuilitza per afegir una pregunta amb resposta on només
     *        es pot seleccionar una opció.
     *        Per cada pregunta ordenada o no ordenada que conté l'enquesta es crida
     *        a aquesta funció, que l'afegeix al contingut central i prepara un
     *        toggle group perquè l'usuari pugui seleccionar l'opció que vulgui
     *        respondre, afegint-lo als atributs per més tard guardar la resposta.
     * @param container Contenidor que conté el títol de la pregunta i on s'han
     *                  d'afegir els camps per respondre-la.
     * @pre `container` ha de respondre al contenidor que conté la pregunta on es
     *      vol afegir la lògica per respondre-la.
     * @post S'han afegit els camps necessàris per respondre la pregunta.
     */
    private void afegir_pregunta_una_opcio(VBox container, ArrayList<String> opcions, Boolean opcional) {
        ToggleGroup opcionsGroup = new ToggleGroup();
        for (int i = 0; i < opcions.size(); ++i) {
            RadioButton but = new RadioButton(opcions.get(i));
            but.getStyleClass().add("radio-option");
            but.setToggleGroup(opcionsGroup);
            container.getChildren().add(but);
        }
        if (opcional) {
            RadioButton but = new RadioButton("No vull respondre");
            but.getStyleClass().add("radio-option");
            but.setToggleGroup(opcionsGroup);
            container.getChildren().add(but);
        }
        lliures_numeriques.add(null);
        opcio_unica.add(opcionsGroup);
        multiple.add(null);
    }

    /**
     * @brief Funció que s'utuilitza per afegir una pregunta amb resposta múltiple.
     *        Per cada pregunta múltiple que conté l'enquesta es crida a aquesta
     *        funció, que l'afegeix les diferents opcions al contingut central i
     *        prepara els camps perquè l'usuari pugui seleccionar les que vulgui,
     *        afegint-los als atributs per més tard guardar la resposta.
     * @param container Contenidor que conté el títol de la pregunta i on s'han
     *                  d'afegir els camps per respondre-la.
     * @pre `container` ha de respondre al contenidor que conté la pregunta on es
     *      vol afegir la lògica per respondre-la.
     * @post S'han afegit els camps necessàris per respondre la pregunta.
     */
    private void afegir_pregunta_multiple(VBox container, ArrayList<String> opcions) {
        ArrayList<CheckBox> opt = new ArrayList<CheckBox>();
        for (int i = 0; i < opcions.size(); ++i) {
            CheckBox ch = new CheckBox(opcions.get(i));
            ch.getStyleClass().add("custom-checkbox");
            container.getChildren().add(ch);
            opt.add(ch);
        }
        lliures_numeriques.add(null);
        opcio_unica.add(null);
        multiple.add(opt);
    }

    /**
     * @brief Genera els botons inferiors per guardar la resposta o cancel·lar el
     *        procés.
     *        Genera un botó que crida a la funció guardar enquesta i un altre que
     *        cancel·la el procés i torna al menú principal.
     * @return Retorna el contenidor amb les funcionalitats.
     * @post S'han creat els botons i s'han afegit a la interfície.
     */
    private HBox lowerButtons() {
        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(20));

        Button guardar = new Button("Guardar Resposta");
        guardar.getStyleClass().add("crear-button");
        guardar.setOnAction(e -> guardarEnquesta());

        Button cancelar = new Button("Cancel·lar");
        cancelar.getStyleClass().add("eliminar-button");
        cancelar.setOnAction(e -> tornarMenuGestioRespostes());

        buttons.getChildren().addAll(guardar, cancelar);

        return buttons;
    }

    /**
     * @brief Funció que guarda la resposta de l'usuari.
     *        Aquesta funció recorre tots els camps dels diferents tipus de resposta
     *        on l'usuari ha respost l'enquesta.
     *        Si l'usuari no ha respost una pregunta obligatòria, no ha respost
     *        alguna pregunta on es selecciona només una opció o ha respost una
     *        pregunta numèrica amb un text que no sigui un número, s'avisa a
     *        l'usuari que revisi les seves respostes, indicant què és el que ha fet
     *        malament.
     * @pre L'usuari ha d'haver respost bé les preguntes, com explicat.
     * @post Si l'usuari ha respost bé l'enquesta, aquesta s'ha enviat per guardar.
     */
    private void guardarEnquesta() {
        controladorPresentacio.inicialitzarNovaResposta(nom_enquesta);
        int num_preguntes = Integer.parseInt(controladorPresentacio.obtenirNumPreguntesEnquestaResp(nom_enquesta));
        for (int i = 0; i < num_preguntes; ++i) {
            String index = String.valueOf(i);
            switch (tipus_preg.get(i)) {
                case "Lliure":
                    String resp = lliures_numeriques.get(i).getText();
                    if (resp.equals("")) {
                        if (!opcional_preg.get(i)) {
                            mostraAlertaError("Preguntes obligatòries",
                                    "La pregunta " + (i + 1) + " és obligatòria. No la pots deixar en blanc.");
                            return;
                        } else {
                            controladorPresentacio.respondrePreguntaNormal(index, null);
                        }
                    } else {
                        controladorPresentacio.respondrePreguntaNormal(index, resp);
                    }
                    break;
                case "Numerica":
                    String respp = lliures_numeriques.get(i).getText();
                    if (respp.equals("")) {
                        if (!opcional_preg.get(i)) {
                            mostraAlertaError("Preguntes obligatòries",
                                    "La pregunta " + (i + 1) + " és obligatòria. No la pots deixar en blanc.");
                            return;
                        } else {
                            controladorPresentacio.respondrePreguntaNormal(index, null);
                        }
                    } else if (!isDouble(respp)) {
                        mostraAlertaError("Resposta incorrecta", "La resposta " + (i + 1)
                                + " és de tipus numèrica, si us plau, introdueix un número. Pots introduir decimals amb un punt.");
                        return;
                    } else {
                        controladorPresentacio.respondrePreguntaNormal(index, respp);
                    }
                    break;
                case "QualitativaOrdenada":
                case "QualitativaNoOrdenada":
                    Toggle selected = opcio_unica.get(i).getSelectedToggle();
                    if (selected == null) {
                        mostraAlertaError("Selecció pregunta " + (i + 1),
                                "Les preguntes d'opcions necessiten seleccionar alguna resposta. Si la pregunta és opcional i no la vols respondre selecciona la opció No Vull Respondre.");
                        return;
                    }
                    int id_op = opcio_unica.get(i).getToggles().indexOf(selected);
                    if (id_op != opcio_unica.get(i).getToggles().size() - 1) {
                        controladorPresentacio.respondrePreguntaNormal(index, String.valueOf(id_op));
                    } else {
                        controladorPresentacio.respondrePreguntaNormal(index, null);
                    }
                    break;
                case "MultipleChoice":
                    ArrayList<String> op_se = new ArrayList<String>();
                    for (int j = 0; j < multiple.get(i).size(); ++j) {
                        CheckBox b = (CheckBox) multiple.get(i).get(j);
                        if (b.isSelected())
                            op_se.add(String.valueOf(j));
                    }
                    if (op_se.size() == 0) {
                        if (!opcional_preg.get(i)) {
                            mostraAlertaError("Preguntes obligatòries", "La pregunta " + (i + 1)
                                    + " és obligatòria. has de seleccionar almenys una opció.");
                            return;
                        } else {
                            controladorPresentacio.respondrePreguntaArray(index, null);
                        }
                    } else {
                        controladorPresentacio.respondrePreguntaArray(index, op_se);
                    }
                    break;
            }
        }
        controladorPresentacio.finalitzarResposta();
        tornarMenuGestioRespostes();
    }

    /**
     * @brief Canvia a la vista MenuGestioRespostes
     *        Es crida quan l'usuari prem el botó inferior Cancel·lar o quan es
     *        guarda una resposta a una enquesta.
     * @post La vista actual és MenuGestioRespostes.
     */
    private void tornarMenuGestioRespostes() {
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

    /**
     * @brief Comprova si un String és un número.
     * @param num String que es vol comprovar.
     * @return Booleà que indica si `num` és un número o no.
     */
    private static boolean isDouble(String num) {
        try {
            Double.parseDouble(num);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
