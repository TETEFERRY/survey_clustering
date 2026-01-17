
package controladors;

import java.util.ArrayList;
import java.util.List;
import classes.cluster.Cluster;

/**
 * @class ControladorPresentacio
 * @brief Controlador de la capa de presentació (Singleton)
 *
 *        Actua com a intermediari entre la capa de presentació (interfície
 *        JavaFX) i la capa de domini. Respecta l'arquitectura de 3 capes.
 *
 * @author FerranC
 */
public class ControladorPresentacio {

    // --- ATRIBUTS ---
    /** Instància única per al singleton */
    private static ControladorPresentacio instancia = null;

    /** Controlador de domini */
    private ControladorDomini controladorDomini;

    // AFEGIT: Per accedir als resultats del clustering
    private ClusterAnalyzerCtrl clusterAnalyzerCtrl;

    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private ControladorPresentacio() {
        controladorDomini = ControladorDomini.getInstance();
        clusterAnalyzerCtrl = ClusterAnalyzerCtrl.getInstancia();
    }

    /**
     * @brief Obté l'única instància del controlador de presentació
     * @return La instància del controlador de presentació
     */
    public static ControladorPresentacio getInstance() {
        if (instancia == null) {
            instancia = new ControladorPresentacio();
        }
        return instancia;
    }

    // --- MÈTODES DELEGATS AL CONTROLADOR DE DOMINI ---

    /**
     * @brief Crea una nova enquesta sense preguntes ni respostes.
     * @param titol Títol de la nova enquesta.
     * @return true si s'ha afegit la nova enquesta, false si ja existia.
     */
    public String novaEnquesta(String titol) {
        return controladorDomini.novaEnquesta(titol);
    }

    /**
     * @brief Afegeix una pregunta de tipus lliure.
     * @param enunciat Enunciat de la pregunta.
     * @param opcional Booleà per saber si és opcional.
     */
    public void afegirPreguntaLliure(String enunciat, String opcional) {
        controladorDomini.afegirPreguntaLliure(enunciat, opcional);
    }

    /**
     * @brief Afegeix una pregunta de tipus numèrica.
     * @param enunciat Enunciat de la pregunta.
     * @param opcional Booleà per saber si és opcional.
     */
    public void afegirPreguntaNumerica(String enunciat, String opcional) {
        controladorDomini.afegirPreguntaNumerica(enunciat, opcional);
    }

    /**
     * @brief Afegeix una pregunta de tipus qualitativa ordenada.
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional.
     * @param possibilitats Llista amb les possibilitats a escollir.
     */
    public void afegirPreguntaOrdenada(String enunciat, String opcional, ArrayList<String> possibilitats) {
        controladorDomini.afegirPreguntaOrdenada(enunciat, opcional, possibilitats);
    }

    /**
     * @brief Afegeix una pregunta de tipus qualitativa NO ordenada.
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional.
     * @param possibilitats Llista amb les possibilitats a escollir.
     */
    public void afegirPreguntaNoOrdenada(String enunciat, String opcional, ArrayList<String> possibilitats) {
        controladorDomini.afegirPreguntaNoOrdenada(enunciat, opcional, possibilitats);
    }

    /**
     * @brief Afegeix una pregunta de tipus resposta multiple (multiple choice).
     * @param enunciat      Enunciat de la pregunta.
     * @param opcional      Booleà per saber si és opcional.
     * @param possibilitats Llista amb les possibilitats a escollir.
     */
    public void afegirPreguntaMultiple(String enunciat, String opcional, ArrayList<String> possibilitats) {
        controladorDomini.afegirPreguntaMultiple(enunciat, opcional, possibilitats);
    }

    /**
     * @brief Importa les preguntes d'una enquesta externa.
     * @param titol Títol de l'enquesta a importar.
     * @return true si s'ha afegit la nova enquesta, false si ja existia.
     */
    public String importarEnquesta(String titol) {
        return controladorDomini.importarEnquesta(titol);
    }

    /**
     * @brief Importa les respostes externes d'una enquesta ja existent.
     * @param titol Títol de l'enquesta.
     * @return true si s'han afegit les respostes, false si no existia l'enquesta.
     */
    public String importarRespostes(String titol) {
        return controladorDomini.importarRespostes(titol);
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes analitzables.
     * @return Una llista amb els títols de les enquestes analitzables.
     */
    public ArrayList<String> consultarEnquestesPerAnalisi() {
        return controladorDomini.consultarEnquestesPerAnalisi();
    }

    /**
     * @brief Executa l'anàlisi de clustering d'una enquesta.
     * @param titol             Títol de l'enquesta.
     * @param algoritmeEscollit String per escollir l'algorisme ("1": KMeans, "2":
     *                          KMeans++).
     * @param kManual           String amb el valor de K ("-1" per mètode del colze,
     *                          o un valor positiu).
     * @return El resultat de l'anàlisi en format String.
     */
    public String executaAnalisiEnquesta(String titol, String algoritmeEscollit, String kManual) {
        return controladorDomini.executaAnalisiEnquesta(titol, algoritmeEscollit, kManual);
    }

    /**
     * @brief Obté el resultat del clustering directament del controlador
     *        d'algorisme.
     * @return Llista de clusters generats.
     */
    public List<Cluster> obtenirResultatClustering() {
        return clusterAnalyzerCtrl.getResultatClustering();
    }

    /**
     * @brief Obté el Silhouette Index del clustering actual.
     * @return Valor del Silhouette Index (entre -1 i 1).
     */
    public double obtenirSilhouetteIndex() {
        return clusterAnalyzerCtrl.obtenirSilhouetteIndex();
    }

    /**
     * @brief Obté la interpretació textual del Silhouette Index.
     * @param silhouette Valor del Silhouette Index.
     * @return Text descriptiu de la qualitat del clustering.
     */
    public String interpretarSilhouette(double silhouette) {
        return clusterAnalyzerCtrl.interpretarSilhouette(silhouette);
    }

    /**
     * @brief Obté una llista amb els títols de les enquestes que es poden
     *        respondre.
     * @return Una llista amb els títols de les enquestes que es poden respondre.
     */
    public ArrayList<String> consultarEnquestesPerRespondre() {
        return controladorDomini.consultarEnquestesPerRespondre();
    }

    /**
     * @brief Obté el número de preguntes d'una enquesta.
     * @param titol Títol d'una enquesta.
     * @return El número de preguntes de l'enquesta demanada si aquesta és vàlida,
     *         sinó -1.
     */
    public String obtenirNumPreguntesEnquesta(String titol) {
        return controladorDomini.obtenirNumPreguntesEnquesta(titol);
    }

    /**
     * @brief Obté el número de preguntes d'una enquesta.
     * Aquesta s'utilitza per la secció respondre enquestes.
     * @param titol Títol d'una enquesta.
     * @return El número de preguntes de l'enquesta demanada si aquesta és vàlida,
     *         sinó -1.
     */
    public String obtenirNumPreguntesEnquestaResp(String titol) {
        return controladorDomini.obtenirNumPreguntesEnquestaResp(titol);
    }

    /**
     * @brief Obté l'enunciat d'una pregunta d'una enquesta.
     * @param titol Títol d'una enquesta.
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return L'enunciat de la pregunta demanada.
     */
    public String obtenirPreguntaEnquesta(String titol, String index) {
        return controladorDomini.obtenirPreguntaEnquesta(titol, index);
    }

    /**
     * @brief Obté l'enunciat d'una pregunta d'una enquesta.
     * Aquesta s'utilitza per la secció respondre enquestes.
     * @param titol Títol d'una enquesta.
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return L'enunciat de la pregunta demanada.
     */
    public String obtenirPreguntaEnquestaResp(String titol, String index) {
        return controladorDomini.obtenirPreguntaEnquestaResp(titol, index);
    }

    /**
     * @brief Obté un String amb el tipus de pregunta que s'està responent.
     * @param titol Títol d'una enquesta.
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return Un String amb el tipus de pregunta que s'està responent.
     */
    public String obtenirTipusPreguntaEnquesta(String titol, String index) {
        return controladorDomini.obtenirTipusPreguntaEnquesta(titol, index);
    }

    /**
     * @brief Obté un String amb el tipus de pregunta que s'està responent.
     * Aquesta s'utilitza per la secció respondre enquestes.
     * @param titol Títol d'una enquesta.
     * @param index Índex de la pregunta a la llista de preguntes.
     * @return Un String amb el tipus de pregunta que s'està responent.
     */
    public String obtenirTipusPreguntaEnquestaResp(String titol, String index) {
        return controladorDomini.obtenirTipusPreguntaEnquestaResp(titol, index);
    }

    /**
     * @brief Inicialitza una nova resposta d'usuari a l'enquesta demanada.
     * @param titol Títol d'una enquesta.
     */
    public void inicialitzarNovaResposta(String titol) {
        controladorDomini.inicialitzarNovaResposta(titol);
    }

    /**
     * @brief Respon una pregunta de l'enquesta actual.
     * @param index Índex de la pregunta que s'està responent.
     * @param resp  Resposta a afegir.
     */
    public void respondrePreguntaNormal(String index, String resp) {
        controladorDomini.respondrePreguntaNormal(index, resp);
    }

    public void respondrePreguntaArray(String index, ArrayList<String> resp) {
        controladorDomini.respondrePreguntaArray(index, resp);
    }

    /**
     * @brief Finalitza una resposta d'usuari.
     */
    public void finalitzarResposta() {
        controladorDomini.finalitzarResposta();
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta multiple choice.
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaMultipleChoice(String index) {
        return controladorDomini.consultarPossibilitatsPreguntaMultipleChoice(index);
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta qualitativa ordenada.
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaQualitativaOrdenada(String index) {
        return controladorDomini.consultarPossibilitatsPreguntaQualitativaOrdenada(index);
    }

    /**
     * @brief Consulta les possibilitats d'una pregunta qualitativa NO ordenada.
     * @param index Índex de la llista de preguntes on es troba la pregunta.
     * @return Les possibilitats a respondre.
     */
    public ArrayList<String> consultarPossibilitatsPreguntaQualitativaNoOrdenada(String index) {
        return controladorDomini.consultarPossibilitatsPreguntaQualitativaNoOrdenada(index);
    }

    /**
     * @brief Retorna si la pregunta de l'índex és opcional.
     * @param index Índex de la pregunta.
     * @return True si la pregunta és opcional o fals si no ho és.
     */
    public String esOpcional(String index) {
        return controladorDomini.esOpcional(index);
    }

    /**
     * @brief Fa login d'un usuari
     * @param username Nom d'usuari
     * @param password Contrasenya en text pla
     * @return Missatge de resultat ("Tot correcte", "Aquest usuari no existeix.",
     *         etc.)
     */
    public String loginUsuari(String username, String password) {
        return controladorDomini.logInUsuari(username, password);
    }

    /**
     * @brief Registra un nou usuari al sistema.
     * @param username Nom d'usuari de la nova persona.
     * @param password Contrasenya de la nova persona (en text pla).
     * @return Missatge de resultat ("Tot correcte", "Aquest usuari ja existeix")
     */
    public String registrarUsuari(String username, String password) {
        return controladorDomini.registrarUsuari(username, password);
    }

    /**
     * @brief Carrega la base de dades d'usuaris
     * @return String amb els usernames separats per ";"
     */
    public ArrayList<String> carregarBDUsuaris() {
        return controladorDomini.carregarBDUsuaris();
    }

    /**
     * @brief Elimina un usuari de la base de dades
     * @param username Nom de l'usuari a eliminar
     * @return "Tot correcte" si s'elimina correctament, o missatge d'error
     */
    public String eliminarUsuari(String username) {
        return controladorDomini.eliminarUsuari(username);
    }

    /**
     * @brief Verifica si l'usuari actual és administrador
     * @return "true" si és admin, "false" altrament
     */
    public String esAdmin() {
        return controladorDomini.esAdmin();
    }

    /**
     * @brief Guarda l'enquesta que se està creant.
     * @return Missatge de confirmació que s'ha realitzat correctament l'operació.
     * @post S'ha guardat l'enquesta actual.
     */
    public String guardarEnquesta() {
        return controladorDomini.guardarEnquesta();
    }

    /**
     * @brief Consulta les enquestes que pot gestionar l'usuari.
     * @return Torna un vector amb el títol de les enquestes que pot gestionar
     *         l'usuari actual.
     */
    public ArrayList<String> consultarEnquestesPerModificar() {
        return controladorDomini.consultarEnquestesPerModificar();
    }

    /**
     * @brief Consulta les enquestes que pot importar l'usuari.
     * @return Torna un vector amb el títol de les enquestes que pot importar
     *         l'usuari.
     */
    public ArrayList<String> consultarEnquestesImportables() {
        return controladorDomini.consultarEnquestesImportables();
    }

    /**
     * @brief Consulta les respostes que pot importar l'usuari.
     * @return Torna un vector amb el títol de les respostes que pot importar
     *         l'usuari.
     */
    public ArrayList<String> consultarRespostesImportables() {
        return controladorDomini.consultarRespostesImportables();
    }

    /**
     * @brief Borra una enquesta de la memòria temporal del programa.
     * @param enquesta Nom de l'enquesta que es vol eliminar.
     * @return Missatge de confirmació que s'ha realitzat correctament l'operació.
     * @post S'ha eliminat la enquesta `enquesta`.
     */
    public String borrarEnquesta(String enquesta) {
        return controladorDomini.borrarEnquesta(enquesta);
    }

    /**
     * @brief Exporta una enquesta de l'usuari actual.
     * @param enquesta Nom de l'enquesta que es vol exportar.
     * @return Missatge de confirmació que s'ha realitzat correctament l'operació.
     * @post S'ha exportat l'enquesta `enquesta`.
     */
    public String exportarEnquesta(String enquesta) {
        return controladorDomini.exportarEnquesta(enquesta);
    }

    /**
     * @brief Comença la modificació d'una enquesta que ja existeix.
     * @param enquesta Nom de l'enquesta que es vol modificar.
     * @post L'enquesta actual és `enquesta`.
     */
    public String modificarEnquesta(String enquesta) {
        return controladorDomini.modificarEnquesta(enquesta);
    }

    /**
     * @brief Borra la resposta d'un usuari a una enquesta.
     * @param enquesta Nom de l'enquesta de la qual es vol borrar la resposta.
     * @return Missatge de confirmació que s'ha realitzat correctament l'operació.
     * @post S'ha borrat la resposta a l'enquesta `enquesta` de l'usuari actual.
     */
    public String borrarResposta(String enquesta) {
        return controladorDomini.borrarResposta(enquesta);
    }

    public void logOutUsuari() {
        controladorDomini.logOutUsuari();
    }
}
