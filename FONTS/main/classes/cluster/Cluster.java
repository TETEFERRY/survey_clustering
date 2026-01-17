package classes.cluster;

import java.util.ArrayList;

import classes.pregunta.Pregunta;
import classes.respostaUsuari.RespostaUsuari;

/**
 * @class Cluster
 * @brief Representació d'un cluster.
 *
 * @author Pol Parera
 */
public class Cluster {
    /** Identificador d'un cluster */
    private int id;

    /** Centre del cluster */
    private RespostaUsuari centroide;

    /** Conjunt de punts dins del cluster */
    private ArrayList<RespostaUsuari> punts;

    /** Llista de les preguntes */
    private ArrayList<Pregunta> preguntes;


    // --- CONSTRUCTORA ---

    /**
     * @brief Constructor principal del cluster.
     *
     * Inicialitza el cluster amb un identificador i un centre.
     *
     * @param ID Identificador del cluster.
     * @param centre Punt central del cluster.
     *
     * @pre centre != null i preguntes != null.
     * @post Cluster inicialitzat amb identificador i centre.
     */
    public Cluster(int ID, RespostaUsuari centre, ArrayList<Pregunta> preguntes) {
        if (centre == null) throw new IllegalArgumentException("El centre no pot ser null");
        if (preguntes == null) throw new IllegalArgumentException("L'array de preguntes no pot ser null");
        this.id = ID;
        this.centroide = centre;
        this.preguntes = preguntes;
        this.punts = new ArrayList<>();
    }


    // --- FUNCIONS PÚBLIQUES ---

    /**
     * @brief Buida els punts del cluster
     *
     * @post La llista de respostes d'usuari del cluster és buida.
     */
    public void netejarRespostes() { punts.clear(); }

    /**
     * @brief Afegeix la resposta r a la llista de respostes d.
     *
     * @param r Resposta d'un usuari a l'enquesta.
     *
     * @pre r != null
     * @post S'ha afegit la resposta de l'usuari al cluster.
     */
    public void afegirRespostaUsuari(RespostaUsuari r) {
        if (r == null) throw new IllegalArgumentException("La resposta de l'usuari no pot ser null");
        punts.add(r);
    }

    /**
     * @brief Estableix un nou centroide.
     *
     * @param centre Nou centre del cluster.
     *
     * @pre centre != null
     * @post centre és el centroide del cluster.
     */
    public void establirCentroide(RespostaUsuari centre) {
        if (centre == null) throw new IllegalArgumentException("El nou centre no pot ser null");
        centroide = centre;
    }

    /**
     * @brief Calcula el nou centroide d'un cluster segons els seus punts.
     *
     * @return El nou centroide del cluster.
     */
    public RespostaUsuari calcularCentroideRespostes() {
        RespostaUsuari nouCentre = new RespostaUsuari(null);
        for (int i = 0; i < preguntes.size(); ++i) {
            Pregunta pregunta = preguntes.get(i);
            nouCentre.afegirRespostaUsuari(pregunta.mitjana(punts,i));
        }
        return nouCentre;
    }


    // --- GETTERS ---

    /**
     * @brief Obté l'identificador del cluster.
     * @return L'identificador del cluster.
     */
    public int getId() { return id; }

    /**
     * @brief Obté el centroide del cluster.
     * @return El centroide del cluster.
     */
    public RespostaUsuari getCentroide() { return centroide; }

    /**
     * @brief Obté els punts del cluster.
     * @return Els punts del cluster.
     */
    public ArrayList<RespostaUsuari> obtenirRespostes() { return punts; }
}
