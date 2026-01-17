package controladors;

import algoritme.Algoritmo;
import algoritme.KMeans;
import algoritme.KMeansPlusPlus;
import classes.enquesta.Enquesta;
import classes.guardar.Guardar;
import classes.importar.Importar;
import classes.contrassenya.Contrasenya;
import classes.persona.Admin;
import classes.persona.Persona;
import classes.pregunta.*;
import classes.resposta.Resposta;
import classes.respostaUsuari.RespostaUsuari;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * @class ControladorDomini
 * @brief Controlador del domini (Singleton)
 *
 *        Fa les crides per a obtenir els resultats que es demanen amb l'interfície.
 *
 * @author Pol Parera
 */
public class ControladorDomini {

    // --- ATRIBUTS ---

    /** Instància única per al singleton */
    private static ControladorDomini controlador = null;

    /** Instància de la classe d'importació */
    private Importar importar;

    /** Instància de la classe guardar */
    private Guardar guardar;

    /** Instància de la classe del controlador de l'algorisme de clustering */
    private ClusterAnalyzerCtrl clusterController;

    /** Instància de la classe del controlador de persistència */
    private ControladorPersistencia controladorPersistencia;

    /** Mapa de les enquestes carregades */
    private HashMap<String, Enquesta> enquestes;

    /** Mapa de les enquestes responibles */
    private HashMap<String, Enquesta> enquestesResponibles;

    /** Enquesta modificant actualment */
    private Enquesta enquestaActual;

    /** Mapa de les enquestes carregades que són candidates a analitzar */
    private HashMap<String, Enquesta> enquestesAnalitzables;

    /** Resposta que està responent l'usuari en aquest moment */
    private RespostaUsuari respostaUsuari;

    /** Mapa dels usuaris registrats */
    private HashMap<String, Persona> usuarisRegistrats;

    /** Usuari que ha fet login */
    private Persona usuariActual;


    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private ControladorDomini() {
        enquestes = new HashMap<>();
        importar = Importar.getInstance();
        guardar = Guardar.getInstance();
        clusterController = ClusterAnalyzerCtrl.getInstancia();
        controladorPersistencia = ControladorPersistencia.getInstance();
        enquestesResponibles = new HashMap<>();
        enquestesAnalitzables = new HashMap<>();
        try {
            usuarisRegistrats = importar.importUsers();
        } catch (Exception e) {
            usuarisRegistrats = new HashMap<>();
            throw new RuntimeException("Error al leer los usuarios.");
        }
    }


    // --- FUNCIONS PÚBLIQUES ---

    /**
     * @brief Obté l'única instància del controlador de domini
     * @return La instància del controlador de domini
     */
    public static ControladorDomini getInstance() {
        if (controlador == null) {
            controlador = new ControladorDomini();
        }
        return controlador;
    }

    /**
     * @brief Crea una nova enquesta sense preguntes ni respostes.
     *
     * @param titol Títol de la nova enquesta.
     * @return true si s'ha creat la nova enquesta.
     */
    public String novaEnquesta(String titol) {
        enquestaActual = new Enquesta(usuariActual, titol);
        return "true";
    }

    /**
     * @brief Afegeix una pregunta de tipus lliure.
     *
     * @param enunciat Enunciat de la pregunta.
     * @param opcional Booleà per saber si és opcional.
     *
     * @post S'ha afegit una pregunta de tipus lliure.
     */
    public void afegirPreguntaLliure(String enunciat, String opcional) {
        boolean opc;
        if (opcional.equals("true"))
            opc = true;
        else if (opcional.equals("false"))
            opc = false;
        else
            throw new IllegalArgumentException("Opcional ha de ser true o false");

        enquestaActual.afegir_pregunta(new PreguntaLliure(enunciat, opc));
    }

    /**
     * @brief Afegeix una pregunta de tipus numèrica.
     *
     * @param enunciat Enunciat de la pregunta.
     * @param opcional Booleà per saber si és opcional
     *
     * @post S'ha afegit una pregunta de tipus numèrica.
     */
    public void afegirPreguntaNumerica(String enunciat, String opcional) {
        boolean opc;
        if (opcional.equals("true"))
            opc = true;
        else if (opcional.equals("false"))
            opc = false;
        else
            throw new IllegalArgumentException("Opcional ha de ser true o false");

        enquestaActual.afegir_pregunta(new PreguntaNumerica(enunciat, opc));
    }

    /**
     * @brief Afegeix una pregunta de tipus qualitativa ordenada.
     *
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional
     * @param possibilitats Llista amb les possibilitats a escollir.
     *
     * @post S'ha afegit una pregunta de tipus qualitativa ordenada.
     */
    public void afegirPreguntaOrdenada(String enunciat, String opcional, ArrayList<String> possibilitats) {
        boolean opc;
        if (opcional.equals("true"))
            opc = true;
        else if (opcional.equals("false"))
            opc = false;
        else
            throw new IllegalArgumentException("Opcional ha de ser true o false");

        enquestaActual.afegir_pregunta(new PreguntaQualitativaOrdenada(enunciat, opc, possibilitats));
    }

    /**
     * @brief Afegeix una pregunta de tipus qualitativa NO ordenada.
     *
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional
     * @param possibilitats Llista amb les possibilitats a escollir.
     *
     * @post S'ha afegit una pregunta de tipus qualitativa NO ordenada.
     */
    public void afegirPreguntaNoOrdenada(String enunciat, String opcional, ArrayList<String> possibilitats) {
        boolean opc;
        if (opcional.equals("true"))
            opc = true;
        else if (opcional.equals("false"))
            opc = false;
        else
            throw new IllegalArgumentException("Opcional ha de ser true o false");

        enquestaActual.afegir_pregunta(new PreguntaQualitativaNoOrdenada(enunciat, opc, possibilitats));
    }

    /**
     * @brief Afegeix una pregunta de tipus resposta multiple (multiple choice).
     *
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional
     * @param possibilitats Llista amb les possibilitats a escollir.
     *
     * @post S'ha afegit una pregunta de tipus resposta multiple.
     */
    public void afegirPreguntaMultiple(String enunciat, String opcional, ArrayList<String> possibilitats) {
        boolean opc;
        if (opcional.equals("true"))
            opc = true;
        else if (opcional.equals("false"))
            opc = false;
        else
            throw new IllegalArgumentException("Opcional ha de ser true o false");

        enquestaActual.afegir_pregunta(new PreguntaMultipleChoice(enunciat, opc, possibilitats));
    }

    /**
     * @brief Guarda els canvis a l'enquesta que un usuari està creant.
     *
     * @return true si s'ha guardat l'enquesta o un missatge d'error si ja existia.
     */
    public String guardarEnquesta() {
        if (enquestes.containsKey(enquestaActual.getId()))
            return "L'enquesta ja existeix";
        guardar.guardarEnquesta(enquestaActual, usuariActual);
        enquestes.put(enquestaActual.getId(), enquestaActual);
        return "true";
    }

    /**
     * @brief Exporta l'enquesta d'un usuari per fer-la accessible a tothom.
     *
     * @param titol Títol de l'enquesta a exportar.
     * @return true si s'ha exportat l'enquesta, o un missatge d'error si no
     *         existia.
     */
    public String exportarEnquesta(String titol) {
        if (!enquestes.containsKey(titol))
            return "L'enquesta no existeix";
        String[] enquestesExportades = controladorPersistencia.enquestesPossiblesImportables();
        for (String s : enquestesExportades) {
            if (s.equals(titol))
                return "L'enquesta ja ha sigut exportada";
        }
        guardar.exportarEnquesta(enquestes.get(titol));
        enquestesResponibles.put(titol, enquestes.get(titol));
        return "true";
    }

    /**
     * @brief Esborra una enquesta d'un usuari (també de la seva carpeta personal).
     *        Tots els canvis es perdran i no es podran recuperar.
     *
     *        No afecta a la versió exportada.
     *
     * @param titol Títol de l'enquesta a borrar.
     * @return true si s'ha afegit l'enquesta o un missatge d'error si no existia.
     */
    public String borrarEnquesta(String titol) {
        if (!enquestes.containsKey(titol))
            return "L'enquesta no existeix";
        controladorPersistencia.borrarEnquesta(enquestes.get(titol).getId(), usuariActual.getNom());
        enquestes.remove(titol);
        return "true";
    }

    /**
     * @brief Importa les preguntes d'una enquesta externa.
     *
     * @param titol Títol de l'enquesta a importar.
     * @return true si s'ha afegit l'enquesta, false si ja existia.
     */
    public String importarEnquesta(String titol) {
        try {
            if (enquestes.containsKey(titol))
                return "Ja hi ha una enquesta amb aquest nom";
            enquestes.put(titol, importar.importarEnquesta(titol, usuariActual));
            return "true";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    /**
     * @brief Carrega les enquestes que un usuari hagi anat guardant.
     *
     * @return true si s'ha afegit la nova enquesta sense errors.
     */
    public String carregarEnquesta() {
        try {
            String[] enquestesGuardades = controladorPersistencia.enquestesUsuari(usuariActual.getNom());
            for (String enquesta : enquestesGuardades) {
                enquestes.put(enquesta, importar.loadEnquesta(enquesta, usuariActual));
            }
            return "true";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    /**
     * @brief Importa les respotes externes d'una enquesta ja existent.
     *
     * @param titol Títol de l'enquesta.
     * @post Si l'enquesta existia s'ha importat les seves respostes. Si hi havia
     *       una resposta o més, és analitzable.
     *
     * @return true si s'han afegit les respostes, false si no existia l'enquesta.
     */
    public String importarRespostes(String titol) {
        try {
            Enquesta aux = importar.importarEnquesta(titol, usuariActual);
            enquestesResponibles.put(titol, aux);
            importar.importRespostes(aux, usuarisRegistrats);
            if (aux.getNumeroRespostes() > 0)
                enquestesAnalitzables.put(titol, aux);
            return "true";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    /**
     * @brief Executa l'analisi de clustering d'una enquesta
     *
     *        Obté l'enquesta pertinent, en fa una copia, transforma els valors nuls
     *        en la mitjana de les respotes i fa l'analisi.
     *
     * @param titol             Títol de l'enquesta.
     * @param algorismeEscollit Enter per escollir l'enquesta.
     * @param kManual           Enter per escollir la quantitat de clusters.
     *
     * @return El resultat de l'analisi en format String ja preparat per treure per
     *         pantalla.
     */
    public String executaAnalisiEnquesta(String titol, String algorismeEscollit, String kManual) {
        if (!enquestesAnalitzables.containsKey(titol))
            return "El titol no correspon a cap enquesta";

        int i;
        if (isInt(algorismeEscollit))
            i = Integer.parseInt(algorismeEscollit);
        else
            return "L'algorisme escollit no es vàlid";

        int k;
        if (isInt(kManual))
            k = Integer.parseInt(kManual);
        else
            return "La k ha de ser un enter";

        Enquesta copiaEnquesta = enquestesResponibles.get(titol).copiaProfunda();
        copiaEnquesta.arreglarNulls();

        Algoritmo algorisme;
        if (i == 1)
            algorisme = new KMeans();
        else if (i == 2)
            algorisme = new KMeansPlusPlus();
        else
            return "L'algorisme introduit no existeix";

        clusterController.setEnquesta(copiaEnquesta);
        clusterController.ejecutarClustering(algorisme, k);

        return clusterController.consultarPerfilsAgrupats();
    }

    /**
     * @brief Obté el número de preguntes d'una enquesta modificable.
     * @param titol Títol d'una enquesta
     * @return El número de preguntes de l'enquesta demanada si aquesta és vàlida,
     *         sinó -1.
     */
    public String obtenirNumPreguntesEnquesta(String titol) {
        if (!enquestes.containsKey(titol))
            return "El titol no correspon a cap enquesta";
        return String.valueOf(enquestes.get(titol).getNumeroPreguntes());
    }

    /**
     * @brief Obté el número de preguntes d'una enquesta responible.
     * @param titol Títol d'una enquesta
     * @return El número de preguntes de l'enquesta demanada si aquesta és vàlida,
     *         sinó -1.
     */
    public String obtenirNumPreguntesEnquestaResp(String titol) {
        if (!enquestesResponibles.containsKey(titol))
            return "El titol no correspon a cap enquesta";
        return String.valueOf(enquestesResponibles.get(titol).getNumeroPreguntes());
    }

    /**
     * @brief Obté l'énunciat d'una pregunta d'una enquesta modificable.
     *
     * @param titol Títol d'una enquesta
     * @param index Índex de la pregunta a la llista de preguntes.
     *
     * @return L'enunciat de la pregunta demanada.
     */
    public String obtenirPreguntaEnquesta(String titol, String index) {
        if (!enquestes.containsKey(titol))
            return "El titol no correspon a cap enquesta";

        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            return "L'index ha de ser un enter";

        return enquestes.get(titol).getPregunta(i).getEnunciat();
    }

    /**
     * @brief Obté l'énunciat d'una pregunta d'una enquesta responible.
     *
     * @param titol Títol d'una enquesta
     * @param index Índex de la pregunta a la llista de preguntes.
     *
     * @return L'enunciat de la pregunta demanada.
     */
    public String obtenirPreguntaEnquestaResp(String titol, String index) {
        if (!enquestesResponibles.containsKey(titol))
            return "El titol no correspon a cap enquesta";

        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            return "L'index ha de ser un enter";

        return enquestesResponibles.get(titol).getPregunta(i).getEnunciat();
    }

    /**
     * @brief Obté un String amb el tipus de pregunta que s'està responent.
     *
     * @param titol Títol d'una enquesta
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return Un String amb el tipus de pregunta que s'està responent.
     */
    public String obtenirTipusPreguntaEnquesta(String titol, String index) {
        if (!enquestes.containsKey(titol))
            return "El titol no correspon a cap enquesta";

        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            return "L'index ha de ser un enter";

        return enquestes.get(titol).getTipusPregunta(i);
    }

    /**
     * @brief Obté un String amb el tipus de pregunta que s'està responent.
     *
     * @param titol Títol d'una enquesta
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return Un String amb el tipus de pregunta que s'està responent.
     */
    public String obtenirTipusPreguntaEnquestaResp(String titol, String index) {
        if (!enquestesResponibles.containsKey(titol))
            return "El titol no correspon a cap enquesta";

        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            return "L'index ha de ser un enter";

        return enquestesResponibles.get(titol).getTipusPregunta(i);
    }

    /**
     * @brief Inicialitza una nova resposta d'usuari a l'enquesta demanda.
     *
     * @param titol Títol d'una enquesta
     *
     * @post Si l'enquesta existeix, s'ha inicialitzat una nova resposta d'usuari
     *       que passa a ser la que s'està responent
     */
    public void inicialitzarNovaResposta(String titol) {
        if (!enquestesResponibles.containsKey(titol))
            throw new IllegalArgumentException("El titol no correspon a cap enquesta");
        enquestaActual = enquestesResponibles.get(titol);
        respostaUsuari = new RespostaUsuari(usuariActual);
    }

    /**
     * @brief Respon una pregunta de l'enquesta actual (excepte Multiple Choice).
     *
     * @param index Índex de la pregunta que s'està responent.
     * @param resp  Resposta a afegir.
     *
     * @post S'ha generat una nova resposta per a la pregunta de l'índex i s'ha
     *       afegit a les respostes de l'usuari
     */
    public void respondrePreguntaNormal(String index, String resp) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        Pregunta pregunta = enquestaActual.getPregunta(i);
        Resposta novaResposta = pregunta.generarResposta();
        if (resp == null)
            novaResposta = null;
        else {
            if (pregunta.getTipus().equals("Lliure"))
                novaResposta.setResposta(resp);
            else if (pregunta.getTipus().equals("Numerica"))
                novaResposta.setResposta(Double.parseDouble(resp));
            else {
                int x;
                if (isInt(resp))
                    x = Integer.parseInt(resp);
                else
                    throw new IllegalArgumentException("Tipus d'input incorrecte");

                novaResposta.setResposta(x);
            }
        }
        respostaUsuari.afegirRespostaUsuari(novaResposta);
    }

    /**
     *
     * @brief Respon una pregunta de l'enquesta actual de tipus Multiple Choice.*
     * @param index Índex de la pregunta que s'està responent.
     * @param resp  Resposta a afegir.*,
     * @post S'ha generat una nova resposta per a la pregunta de l'índex i s'ha
     *       afegit a les respostes de l'usuari
     */

    public void respondrePreguntaArray(String index, ArrayList<String> resp) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        Pregunta pregunta = enquestaActual.getPregunta(i);
        Resposta novaResposta = pregunta.generarResposta();
        if (resp == null)
            novaResposta = null;
        else {
            ArrayList<Integer> nouArray = new ArrayList<>();
            for (String resposta : resp) {
                if (isInt(resposta))
                    nouArray.add(Integer.parseInt(resposta));
                else
                    throw new IllegalArgumentException("Tipus d'input incorrecte");
            }
            novaResposta.setResposta(nouArray);
        }
        respostaUsuari.afegirRespostaUsuari(novaResposta);
    }

    /**
     * @brief Finalitza una resposta d'usuari
     * @post S'ha finalitzat una resposta d'usuari. Si és una resposta vàlida, s'ha
     *       afegit l'enquesta a les analitzables
     */
    public void finalitzarResposta() {
        enquestaActual.afegir_resposta(respostaUsuari);
        guardar.guardarRespostes(enquestaActual);
        if (enquestaActual.getNumeroRespostes() > 0)
            enquestesAnalitzables.put(enquestaActual.getId(), enquestaActual);
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta multiple choice.
     *
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     *
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaMultipleChoice(String index) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        return ((PreguntaMultipleChoice) enquestaActual.getPregunta(i)).getPossibilitats();
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta qualitativa ordenada.
     *
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     *
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaQualitativaOrdenada(String index) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        return ((PreguntaQualitativaOrdenada) enquestaActual.getPregunta(i)).getPossibilitats();
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta qualitativa NO ordenada.
     *
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     *
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaQualitativaNoOrdenada(String index) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        return ((PreguntaQualitativaNoOrdenada) enquestaActual.getPregunta(i)).getPossibilitats();
    }

    /**
     * @brief Retorna si la pregunta de l'índex és opcional.
     * @param index Índex de la pregunta.
     * @return True si la pregunta és opcional o fals si no ho és.
     */
    public String esOpcional(String index) {
        int i;
        if (isInt(index))
            i = Integer.parseInt(index);
        else
            throw new IllegalArgumentException("index ha de ser un enter");

        if (enquestaActual.getPregunta(i).esOpcional())
            return "true";
        return "false";
    }

    /**
     * @brief Retorna si l'usuari és admin.
     * @return True si l'usuari és admin o false si no ho és.
     */
    public String esAdmin() {
        if (usuariActual.esAdmin())
            return "true";
        return "false";
    }

    /**
     * @brief Registra usuaris a la app.
     *
     * @param nom         Nom de l'usuari nou.
     * @param contrasenya Contrasenya de l'usuari.
     *
     * @return "Tot correcte" si la persona es registra sense problemes o un missatje
     *         d'error en cas contrari.
     */
    public String registrarUsuari(String nom, String contrasenya) {
        if (usuarisRegistrats.containsKey(nom))
            return "Aquest usuari ja existeix";

        byte[] salt = Contrasenya.salt();
        Persona nouUsuari = new Persona(nom, Contrasenya.hash(contrasenya, salt), salt);
        usuarisRegistrats.put(nom, nouUsuari);
        usuariActual = nouUsuari;
        controladorPersistencia.creaCarpetaUsuari(nom);
        guardar.guardarUsuaris(usuarisRegistrats);
        return "Tot correcte";
    }

    /**
     * @brief Inicia la sessió d'un usuari de l'app.
     *
     * @param nom         Nom de l'usuari nou.
     * @param contrasenya Contrasenya de l'usuari.
     *
     * @return "true" si la persona inicia sessió sense problemes o un missatje
     *         d'error en cas contrari.
     */
    public String logInUsuari(String nom, String contrasenya) {
        if (!usuarisRegistrats.containsKey(nom))
            return "Aquest usuari no existeix.";
        else if (!usuarisRegistrats.get(nom).compararContrasenya(contrasenya))
            return "Contrasenya incorrecta";

        usuariActual = usuarisRegistrats.get(nom);
        carregarEnquesta();
        return "Tot correcte";
    }

    /**
     * @brief Tanca la sessió de l'usuari.
     * @post S'ha tancat la sessió i reiniciat les estructures de dades.
     */
    public void logOutUsuari() {
        usuariActual = null;
        enquestaActual = null;
        respostaUsuari = null;
        enquestes.clear();
        enquestesResponibles.clear();
        enquestesAnalitzables.clear();
    }

    /**
     * @brief Elimina un usuari
     *
     * @param nom Nom de l'usuari a borrar.
     *
     * @return "true" si la persona s'ha borrat o un missatje d'error en cas
     *         contrari.
     */
    public String eliminarUsuari(String nom) {
        if (!usuarisRegistrats.containsKey(nom))
            return "L'usuari no existeix";
        usuarisRegistrats.remove(nom);
        controladorPersistencia.borrarUsuari(nom);
        guardar.guardarUsuaris(usuarisRegistrats);
        return "Tot correcte";
    }

    /**
     * @brief Selecciona l'enquesta a modificar.
     *
     * @param titol Títol de l'enquesta a modificar.
     *
     * @return "true" si l'enquesta és ara la modificable o un missatje d'error en
     *         cas contrari.
     */
    public String modificarEnquesta(String titol) {
        if (!enquestes.containsKey(titol))
            return "L'enquesta no existeix";
        enquestaActual = enquestes.get(titol);
        return "true";
    }

    /**
     * @brief Borra la resposta d'un usuari a una enquesta.
     *
     * @param titol Títol de l'enquesta d'on borrar la resposta.
     *
     * @return "true" si la resposta s'ha esborrat de l'enquesta o un missatje
     *         d'error en cas contrari.
     */
    public String borrarResposta(String titol) {
        if (!enquestesResponibles.containsKey(titol))
            return "L'enquesta no existeix o no està importada";
        enquestesResponibles.get(titol).eliminar_resposta(usuariActual);
        guardar.guardarRespostes(enquestesResponibles.get(titol));
        return "true";
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes que es poden
     *        modificar/esborrar/exportar.
     * @return Una llista amb els títols de les enquestes que es poden
     *         modificar/esborrar/exportar.
     */
    public ArrayList<String> consultarEnquestesPerModificar() {
        return new ArrayList<>(enquestes.keySet());
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes que es poden
     *        respondre i si s'han respost ja o no.
     * @return Una llista amb els títols de les enquestes que es poden respondre i si s'han respost o no.
     */
    public ArrayList<String> consultarEnquestesPerRespondre() {
        ArrayList<String> responibles = new ArrayList<>();
        for (String titol : enquestesResponibles.keySet()) {
            RespostaUsuari resposta = enquestesResponibles.get(titol).getRespostaUsuari(usuariActual);
            if (resposta == null) responibles.add(titol + ";n");
            else responibles.add(titol + ";s");
        }
        return responibles;
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes analitzables.
     * @return Una llista amb els títols de les enquestes analitzables.
     */
    public ArrayList<String> consultarEnquestesPerAnalisi() {
        return new ArrayList<>(enquestesAnalitzables.keySet());
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes que es poden importar.
     * @return Una llista amb els títols de les enquestes importables.
     */
    public ArrayList<String> consultarEnquestesImportables() {
        return new ArrayList<>(Arrays.asList(controladorPersistencia.enquestesPossiblesImportables()));
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes amb respostes que es
     *        poden importar.
     * @return Una llista amb els títols de les enquestes amb respostes importables.
     */
    public ArrayList<String> consultarRespostesImportables() {
        return new ArrayList<>(Arrays.asList(controladorPersistencia.respostesPossiblesImportables()));
    }

    /**
     * @brief Obté una llista amb els noms dels usuaris.
     * @return Una llista amb els noms dels usuaris.
     */
    public ArrayList<String> carregarBDUsuaris() {
        return new ArrayList<>(usuarisRegistrats.keySet());
    }


    // --- FUNCIONS PRIVADES ---

    private boolean isInt(String num) {
        try {
            Integer.parseInt(num);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}