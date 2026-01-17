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
 * @class CreacioView
 * @brief Vista de la creació d'enquestes.
 * 
 *        Guia a l'usuari en la creació d'una nova enquesta.
 *        L'usuari pot posar un títol a la nova enquesta, afegir
 *        preguntes de diferents tipus i finalment guardar-la o
 *        cancel·lar el procés.
 * 
 *        També s'utilitza per a la modificació d'enquestes.
 *        En aquest cas s'inicialitza la vista amb preguntes ja
 *        creades.
 * 
 * @author Adrián Rodríguez
 */
public class CreacioView extends BorderPane {

    /** Instància del gestor de sessió. */
    private SessionManager sessionManager;

    /** Instància del controlador de Presentació. */
    private ControladorPresentacio controladorPresentacio;

    /** Camp que conté el títol de l'enquesta introduit per l'usuari. */
    private TextField titol_enquesta;

    /** Vector dels camps on l'usuari introdueix les preguntes que ha afegit. */
    private ArrayList<TextField> preguntes;

    /**
     * Vector on es guarden els check-box on l'usuari selecciona si aquella pregunta
     * és opcional.
     */
    private ArrayList<CheckBox> preg_opcionals;

    /**
     * Vector que guarda els camps on l'usuari introdueix les opcions de les
     * preguntes (si en té).
     */
    private ArrayList<ArrayList<TextField>> opcions_preguntes;

    /** Vector que guarda els tipus de preguntes que afegeix l'usuari. */
    private ArrayList<String> tipus_preguntes;

    /** Contenidor principal que conté totes les preguntes de l'enquesta. */
    private VBox llista_preguntes;

    /**
     * @brief Constructor principal de la vista CreacioView.
     *        Inicialitza tota la vista, els seus paràmetres i crida a totes
     *        les funcions per generar la UI.
     * 
     *        Inicialitza la vista amb preguntes ja creades en el cas de que
     *        s'estigui modificant una enquesta.
     * 
     * @param modificar_enquesta Nom de l'enquesta a modificar (si no es vol crear
     *                           de zero).
     * @pre Si s'utilitza la view per modificar una enquesta, el títol de l'enquesta
     *      de l'atribut `modificar_enquesta` ha de correspondre a una enquesta que
     *      ja està carregada a memòria.
     * @post Interfície construida.
     */
    public CreacioView(String modificar_enquesta) {
        sessionManager = SessionManager.getInstance();
        controladorPresentacio = ControladorPresentacio.getInstance();
        preguntes = new ArrayList<TextField>();
        preg_opcionals = new ArrayList<CheckBox>();
        opcions_preguntes = new ArrayList<ArrayList<TextField>>();
        tipus_preguntes = new ArrayList<String>();
        initializeUI();
        titol_enquesta.setUserData("");
        if (modificar_enquesta != null) {
            titol_enquesta.setUserData(modificar_enquesta);
            afegir_preguntes_existents(modificar_enquesta);
        }
        System.out.println("Menú Creació inicialitzat correctament.");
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
        ScrollPane scroll = new ScrollPane(centerContent);
        scroll.setFitToWidth(true);
        this.setCenter(scroll);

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
     *        Conté la lògica necessària per posar títol a l'enquesta i les
     *        preguntes que es creïn.
     * @return Retorna el contenidor que conté tota la implementació.
     */
    private VBox createCenterContent() {
        VBox content = new VBox(25);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(30, 50, 30, 50));

        // Títol principal
        Label titleLabel = new Label("Crear Nova Enquesta");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        titleLabel.getStyleClass().add("main-title");

        HBox nomBox = crearTitol();
        llista_preguntes = new VBox(20);
        llista_preguntes.getStyleClass().add("config-section");
        HBox botons = crearBotons();

        content.getChildren().addAll(titleLabel, nomBox, llista_preguntes, botons);

        return content;
    }

    /**
     * @brief Crea el títol de la secció crear / modificar enquesta.
     * @return Contenidor que conté el títol.
     */
    private HBox crearTitol() {
        HBox nomBox = new HBox(10);
        nomBox.setAlignment(Pos.CENTER_LEFT);
        nomBox.getStyleClass().add("config-section");

        Label label = new Label("Nom de l'enquesta:");
        label.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
        titol_enquesta = new TextField();
        titol_enquesta.setPromptText("Enquesta de Servei al Client");
        titol_enquesta.getStyleClass().add("login-field");
        titol_enquesta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titol_enquesta, Priority.ALWAYS);

        nomBox.getChildren().addAll(label, titol_enquesta);
        return nomBox;
    }

    /**
     * @brief Crea els botons necessaris per afegir preguntes de diferents tipus.
     *        Crea una secció abaix amb diferents botons per anar creant les
     *        preguntes una a una.
     * @return Contenidor amb tota la lògica necessària per afegir preguntes.
     */
    private HBox crearBotons() {
        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);
        buttons.getStyleClass().add("config-section");

        Label label = new Label("Afegir pregunta:");
        label.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
        buttons.getChildren().add(label);

        Button lliure = new Button("Lliure");
        lliure.setPrefWidth(125);
        lliure.getStyleClass().add("modificar-button");
        lliure.setOnAction(e -> addPregunta("Lliure"));

        Button numerica = new Button("Numèrica");
        numerica.setPrefWidth(125);
        numerica.getStyleClass().add("modificar-button");
        numerica.setOnAction(e -> addPregunta("Numerica"));

        Button ordenada = new Button("Ordenada");
        ordenada.setPrefWidth(125);
        ordenada.getStyleClass().add("modificar-button");
        ordenada.setOnAction(e -> addPreguntaOpcions("QualitativaOrdenada"));

        Button no_ordenada = new Button("No Ordenada");
        no_ordenada.setPrefWidth(125);
        no_ordenada.getStyleClass().add("modificar-button");
        no_ordenada.setOnAction(e -> addPreguntaOpcions("QualitativaNoOrdenada"));

        Button multiple = new Button("Múltiple");
        multiple.setPrefWidth(125);
        multiple.getStyleClass().add("modificar-button");
        multiple.setOnAction(e -> addPreguntaOpcions("MultipleChoice"));

        buttons.getChildren().addAll(lliure, numerica, ordenada, no_ordenada, multiple);

        return buttons;
    }

    /**
     * @brief Botó d'afegir pregunta.
     *        Afegeix una pregunta de tipus lliure o numèrica, amb el seu camp per
     *        escriure la pregunta.
     * @param tipus Tipus de la pregunta, que pot ser lliure o numèrica.
     * @pre `tipus` ha de ser "Lliure" o "Numerica".
     * @post S'ha creat la pregunta, amb el seu camp per que l'usuari la escrigui.
     *       S'ha afegit als atributs corresponents per guardar-la.
     */
    private void addPregunta(String tipus) {
        VBox container = new VBox();
        HBox preg = new HBox(15);
        preg.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(
                "Pregunta " + ((tipus == "Numerica") ? ("numèrica") : tipus) + " " + (preguntes.size() + 1) + ")");
        label.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        CheckBox opcional = new CheckBox("Opcional");

        TextField pregunta = new TextField();
        pregunta.setPromptText("Pregunta");
        pregunta.getStyleClass().add("login-field");
        pregunta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(pregunta, Priority.ALWAYS);

        preguntes.add(pregunta);
        preg_opcionals.add(opcional);
        opcions_preguntes.add(null);
        tipus_preguntes.add(tipus);

        Button eliminar = new Button("Eliminar");
        eliminar.getStyleClass().add("eliminar-button");
        eliminar.setOnAction(e -> eliminarPregunta(container));

        preg.getChildren().addAll(label, opcional, pregunta, eliminar);
        container.getChildren().add(preg);
        llista_preguntes.getChildren().add(container);
    }

    /**
     * @brief Botó d'afegir pregunta amb opcions.
     *        Afegeix una pregunta de tipus ordenada, no ordenada o múltiple.
     *        Afegeix el camp perquè l'usuari pugui escriure el text.
     *        Afegeix botons perquè l'usuari pugui afegir opcions a la pregunta.
     *        Haurà d'afegir almenys dues opcions perquè la pugui guardar.
     * @param tipus Tipus de la pregunta, que pot ser QualitativaOrdenada,
     *              QualitativaNoOrdenada o MultipleChoice.
     * @pre `tipus` ha de ser "QualitativaOrdenada", "QualitativaNoOrdenada" o
     *      "MultipleChoice".
     * @post S'ha creat la pregunta, amb el seu camp perquè l'usuari la escrigui.
     *       S'han afegit als atributs corresponents per guardar-la.
     */
    private void addPreguntaOpcions(String tipus) {
        VBox container = new VBox();
        container.setStyle("-fx-background-color: white; ");
        HBox preg = new HBox(15);
        preg.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label("Pregunta " + ((tipus == "MultipleChoice") ? ("múltiple") : tipus) + " "
                + (preguntes.size() + 1) + ")");
        label.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        CheckBox opcional = new CheckBox("Opcional");

        TextField pregunta = new TextField();
        pregunta.setPromptText("Pregunta");
        pregunta.getStyleClass().add("login-field");
        pregunta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(pregunta, Priority.ALWAYS);

        preguntes.add(pregunta);
        preg_opcionals.add(opcional);
        opcions_preguntes.add(new ArrayList<TextField>());
        tipus_preguntes.add(tipus);

        Button eliminar = new Button("Eliminar");
        eliminar.getStyleClass().add("eliminar-button");
        eliminar.setOnAction(e -> eliminarPregunta(container));

        preg.getChildren().addAll(label, opcional, pregunta, eliminar);
        container.getChildren().add(preg);

        HBox opcions = new HBox(15);
        opcions.setPadding(new Insets(20));
        opcions.setAlignment(Pos.CENTER_LEFT);
        opcions.setStyle("-fx-background-color: white; ");

        VBox botonets = new VBox(10);
        botonets.setAlignment(Pos.CENTER);

        Button afegir = new Button("Afegir Opció");
        afegir.getStyleClass().add("crear-button");
        afegir.setOnAction(e -> afgOpcio(opcions, container));

        Button eliminar_op = new Button("Eliminar Opció");
        eliminar_op.getStyleClass().add("eliminar-button");
        eliminar_op.setOnAction(e -> elimOpcio(opcions, container));

        botonets.getChildren().addAll(afegir, eliminar_op);
        opcions.getChildren().add(botonets);

        ScrollPane scroll = new ScrollPane(opcions);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; ");
        container.getChildren().add(scroll);

        llista_preguntes.getChildren().add(container);
    }

    /**
     * @brief Afegeix una opció a una pregunta.
     *        Mecànica principal per afegir opcions a preguntes. Cada vegada que es
     *        crida s'afegeix una
     *        amb el seu respectiu camp perquè l'usuari la pugui escriure.
     *        S'afegeix també als atributs corresponents per més tard guardar
     *        l'enequesta.
     * @param opcions   Contenidor que conté les opcions ja afegides de la pregunta.
     * @param container Contenidor que conté tota la pregunta, per saber quin número
     *                  de pregunta és.
     * @pre `opcions` i `container` han de ser contenidors vàlids.
     * @post S'ha afegit una opció a la pregunta que correspon al botó.
     */
    private void afgOpcio(HBox opcions, VBox container) {
        TextField op = new TextField();
        op.setPromptText("Opció " + opcions.getChildren().size());
        op.getStyleClass().add("login-field");
        op.setPrefWidth(150);

        opcions.getChildren().add(op);

        opcions_preguntes.get(llista_preguntes.getChildren().indexOf(container)).add(op);
    }

    /**
     * @brief Elimina la última opció que ha afegit l'usuari a una pregunta.
     *        Permet eliminar les opcions si l'usuari s'equivoca o vol canviar-la.
     * @param opcions   Contenidor que conté les opcions ja afegides de la pregunta.
     * @param container Contenidor que conté tota la pregunta, per saber quin número
     *                  de pregunta és.
     * @pre `opcions` i `container` han de ser contenidors vàlids.
     * @post S'ha eliminat la última opció de la pregunta que correspon el botó.
     *       S'elimina també dels atributs.
     */
    private void elimOpcio(HBox opcions, VBox container) {
        if (opcions.getChildren().size() > 1) {
            opcions.getChildren().removeLast();
            opcions_preguntes.get(llista_preguntes.getChildren().indexOf(container)).removeLast();
        }
    }

    /**
     * @brief Elimina una pregunta sencera de la llista de preguntes que conformen
     *        l'enquesta.
     *        Elimina la pregunta amb les seves opcions.
     * @param container Contenidor que conté tota la pregunta i les seves opcions
     *                  que es vol eliminar.
     * @pre `container` ha de ser un contenidor vàlid, i ha de correspondre a la
     *      pregunta que es vol eliminar.
     * @post S'ha eliminat la pregunta de la llista de preguntes. S'ha eliminat
     *       també dels atributs, juntament amb les seves opcions.
     */
    private void eliminarPregunta(VBox container) {
        int pos = llista_preguntes.getChildren().indexOf(container);
        llista_preguntes.getChildren().remove(container);

        preguntes.remove(pos);
        preg_opcionals.remove(pos);
        opcions_preguntes.remove(pos);
        tipus_preguntes.remove(pos);

        for (int i = 0; i < llista_preguntes.getChildren().size(); ++i) {
            VBox cont = (VBox) llista_preguntes.getChildren().get(i);
            HBox pregunta = (HBox) cont.getChildren().get(0);
            Label l = (Label) pregunta.getChildren().get(0);

            String text = l.getText();
            String tipus = text.substring(text.indexOf(' ') + 1, text.indexOf(' ', text.indexOf(' ') + 1)); // "numèrica",
                                                                                                            // "lliure",
                                                                                                            // etc

            if (tipus.equals("no"))
                l.setText("Pregunta " + tipus + " ordenada " + (i + 1) + ")");
            else
                l.setText("Pregunta " + tipus + " " + (i + 1) + ")");
        }
    }

    /**
     * @brief Genera els botons inferiors per guardar l'enquesta o cancel·lar el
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

        Button guardar = new Button("Guardar Enquesta");
        guardar.getStyleClass().add("crear-button");
        guardar.setOnAction(e -> guardarEnquesta());

        Button cancelar = new Button("Cancel·lar");
        cancelar.getStyleClass().add("eliminar-button");
        cancelar.setOnAction(e -> tornarMenuPrincipal());

        buttons.getChildren().addAll(guardar, cancelar);

        return buttons;
    }

    /**
     * @brief Guarda l'enquesta que ha creat l'usuari.
     *        Recorre tots els paràmetres on l'usuari ha anat afegint les preguntes
     *        i les opcions per pasar-les al controlador de presentació i que es
     *        guardin.
     *        Es mostren pop-ups de confirmació en tot moment. Excepte quan s'està
     *        creant una enquesta de zero, que es dona per suposat que l'usuari no
     *        borrarà ninguna enquesta ja creada.
     * @post Si l'usuari ha introduit correctament les dades s'ha guardat
     *       l'enquesta.
     */
    private void guardarEnquesta() {
        String titl_nova_enq = titol_enquesta.getText();
        if (titl_nova_enq.equals("")) {
            mostraAlertaError("Error creació d'enquesta", "Has d'introduir un nom a la nova enquesta.");
            return;
        }
        controladorPresentacio.novaEnquesta(titl_nova_enq);
        if (preguntes.size() == 0) {
            mostraAlertaError("Enquesta sense preguntes", "Afegeix almenys una pregunta per guardar l'enquesta.");
            return;
        }
        for (int i = 0; i < preguntes.size(); ++i) {
            String preg = preguntes.get(i).getText();
            String opcional = (preg_opcionals.get(i).isSelected()) ? "true" : "false";
            String tipus = tipus_preguntes.get(i);

            if (preg.equals("")) {
                mostraAlertaError("Pregunta sense omplir",
                        "Has d'escriure la pregunta que has afegit. En cas contrari, borra-la.");
                return;
            }

            ArrayList<String> opcions = new ArrayList<String>();
            if (opcions_preguntes.get(i) != null) {
                for (int j = 0; j < opcions_preguntes.get(i).size(); ++j) {
                    String op = opcions_preguntes.get(i).get(j).getText();
                    if (op.equals("")) {
                        mostraAlertaError("Opció sense omplir", "Hi ha una opció sense text, omple-la o elimina-la.");
                        return;
                    }
                    opcions.add(op);
                }
                if (opcions.size() == 0) {
                    mostraAlertaError("Pregunta sense opcions",
                            "Hi ha una pregunta sense opcions. Afegeix-ne almenys 2 opcions o elimina la pregunta.");
                    return;
                }
                if (opcions.size() == 1) {
                    mostraAlertaError("Pregunta amb una opció",
                            "Hi ha una pregunta amb només una opció. Afegeix-ne una més o elimina la pregunta.");
                    return;
                }
            }

            switch (tipus) {
                case "Lliure":
                    controladorPresentacio.afegirPreguntaLliure(preg, opcional);
                    break;
                case "Numerica":
                    controladorPresentacio.afegirPreguntaNumerica(preg, opcional);
                    break;
                case "QualitativaOrdenada":
                    controladorPresentacio.afegirPreguntaOrdenada(preg, opcional, opcions);
                    break;
                case "QualitativaNoOrdenada":
                    controladorPresentacio.afegirPreguntaNoOrdenada(preg, opcional, opcions);
                    break;
                case "MultipleChoice":
                    controladorPresentacio.afegirPreguntaMultiple(preg, opcional, opcions);
                    break;
            }
        }
        if (titol_enquesta.getUserData().equals(titl_nova_enq)) {
            Alert confirmacio = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacio.setTitle("Modificar Enquesta");
            confirmacio.setHeaderText(null);
            confirmacio.setContentText("Estas segur que vols modificar l'enquesta: " + titl_nova_enq
                    + "? No es podrà recuperar l'estat anterior.");
            confirmacio.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            ButtonType botoSi = new ButtonType("Sí", ButtonData.OK_DONE);
            ButtonType botoNo = new ButtonType("No", ButtonData.CANCEL_CLOSE);
            confirmacio.getButtonTypes().setAll(botoNo, botoSi);

            confirmacio.setOnShown(e -> {
                Button siButton = (Button) confirmacio.getDialogPane().lookupButton(botoSi);
                siButton.getStyleClass().add("modificar-button");

                Button noButton = (Button) confirmacio.getDialogPane().lookupButton(botoNo);
                noButton.getStyleClass().add("eliminar-button");
            });

            Optional<ButtonType> result = confirmacio.showAndWait();

            if (result.isPresent() && result.get() == botoSi) {
                if (!controladorPresentacio.borrarEnquesta(titl_nova_enq).equals("true")) {
                    mostraAlertaError("Eliminar",
                            "Error intern de l'aplicació. No Existeix l'enquesta. Torna a carregar-la.");
                } else {
                    if (!controladorPresentacio.guardarEnquesta().equals("true")) {
                        mostraAlertaError("Error creació d'enquesta",
                                "Aquesta enquesta ja existeix en la base de dades. Modifica el nom de la nova enquesta.");
                        return;
                    }
                }
            } else {
                return;
            }
        } else if (!titol_enquesta.getUserData().equals("")) {
            Alert confirmacio = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacio.setTitle("Modificar Enquesta");
            confirmacio.setHeaderText(null);
            confirmacio.setContentText(
                    "Has canviat el nom de l'enquesta que estaves modificant. Vols crear una nova enquesta amb aquest nom nou, mantenint la enquesta anterior, o vols modificar el nom de l'enquesta anterior?");
            confirmacio.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            ButtonType botoSi = new ButtonType("Crear Nova", ButtonData.YES);
            ButtonType botoNo = new ButtonType("Modificar", ButtonData.NO);
            ButtonType cancelar = new ButtonType("Cancel·lar", ButtonData.CANCEL_CLOSE);
            confirmacio.getButtonTypes().setAll(botoNo, botoSi, cancelar);

            confirmacio.setOnShown(e -> {
                Button siButton = (Button) confirmacio.getDialogPane().lookupButton(botoSi);
                siButton.getStyleClass().add("crear-button");

                Button noButton = (Button) confirmacio.getDialogPane().lookupButton(botoNo);
                noButton.getStyleClass().add("modificar-button");

                Button cancelarButton = (Button) confirmacio.getDialogPane().lookupButton(cancelar);
                cancelarButton.getStyleClass().add("exportar-button");
            });

            Optional<ButtonType> result = confirmacio.showAndWait();

            if (result.isPresent() && result.get() == botoSi) {
                if (!controladorPresentacio.guardarEnquesta().equals("true")) {
                    mostraAlertaError("Error creació d'enquesta",
                            "Aquesta enquesta ja existeix en la base de dades. Modifica el nom de la nova enquesta.");
                    return;
                }
            } else if (result.isPresent() && result.get() == botoNo) {
                if (!controladorPresentacio.borrarEnquesta((String) titol_enquesta.getUserData()).equals("true")) {
                    mostraAlertaError("Eliminar",
                            "Error intern de l'aplicació. No Existeix l'enquesta. Torna a carregar-la.");
                } else {
                    if (!controladorPresentacio.guardarEnquesta().equals("true")) {
                        mostraAlertaError("Error creació d'enquesta",
                                "Aquesta enquesta ja existeix en la base de dades. Modifica el nom de la nova enquesta.");
                        return;
                    }
                }
            } else {
                return;
            }
        } else {
            if (!controladorPresentacio.guardarEnquesta().equals("true")) {
                mostraAlertaError("Error creació d'enquesta",
                        "Aquesta enquesta ja existeix en la base de dades. Modifica el nom de la nova enquesta.");
                return;
            }
        }

        tornarMenuPrincipal();
    }

    /**
     * @brief Canvia a la vista MainPage
     *        Es crida quan l'usuari prem el botó inferior Cancel·lar o quan es
     *        guarda una enquesta.
     * @post La vista actual és MainPage
     */
    private void tornarMenuPrincipal() {
        MainPage mainPageView = new MainPage();
        Scene scene = new Scene(mainPageView, 1000, 700);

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
     * @brief Afegeix les preguntes i opcions que ja contenia l'enquesta si es vol
     *        modificar.
     *        En el cas que es vulgui utilitzar la view per modificar una enquesta,
     *        aquesta funció
     *        afegeix les preguntes que ja existien en l'enquesta amb les seves
     *        respectives opcions,
     *        per a que l'usuari les pugui modificar.
     * @param nom_enquesta Nom de l'enquesta que es vol modificar.
     * @pre `nom_enquesta` ha de ser una enquesta vàlida, que contingui preguntes, o
     *      sigui, que no estigui buida.
     * @post S'han afegit les preguntes i les opcions d'aquestes que contingui
     *       l'enquesta `nom_enquesta`.
     */
    private void afegir_preguntes_existents(String nom_enquesta) {
        if (!controladorPresentacio.modificarEnquesta(nom_enquesta).equals("true")) {
            mostraAlertaError("Modificar", "Error. Aquesta enquesta no existeix. Torna a carregar-la.");
            tornarMenuPrincipal();
        }
        titol_enquesta.setText(nom_enquesta);
        System.out.println("Nom de l'enquesta --> " + nom_enquesta);
        int num_preguntes = Integer.parseInt(controladorPresentacio.obtenirNumPreguntesEnquesta(nom_enquesta));
        for (int i = 0; i < num_preguntes; ++i) {
            String index = String.valueOf(i);
            String preg = controladorPresentacio.obtenirPreguntaEnquesta(nom_enquesta, index);
            String tipus = controladorPresentacio.obtenirTipusPreguntaEnquesta(nom_enquesta, index);
            Boolean opcional = controladorPresentacio.esOpcional(index).equals("true");

            if (tipus.equals("Lliure") || tipus.equals("Numerica"))
                addPregunta(tipus);
            else
                addPreguntaOpcions(tipus);
            preguntes.get(i).setText(preg);
            preg_opcionals.get(i).setSelected(opcional);
            if (tipus.equals("QualitativaOrdenada") || tipus.equals("QualitativaNoOrdenada")
                    || tipus.equals("MultipleChoice")) {
                ArrayList<String> opcions = new ArrayList<String>();
                if (tipus.equals("QualitativaOrdenada"))
                    opcions = controladorPresentacio.consultarPossibilitatsPreguntaQualitativaOrdenada(index);
                else if (tipus.equals("QualitativaNoOrdenada"))
                    opcions = controladorPresentacio.consultarPossibilitatsPreguntaQualitativaNoOrdenada(index);
                else if (tipus.equals("MultipleChoice"))
                    opcions = controladorPresentacio.consultarPossibilitatsPreguntaMultipleChoice(index);

                for (int j = 0; j < opcions.size(); ++j) {
                    VBox container = (VBox) llista_preguntes.getChildren().get(i);
                    ScrollPane scroll = (ScrollPane) container.getChildren().get(1);
                    HBox op = (HBox) scroll.getContent();
                    afgOpcio(op, container);
                    opcions_preguntes.get(i).get(j).setText(opcions.get(j));
                }
            }
        }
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
