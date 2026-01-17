package classes.respostaUsuari;

import java.util.ArrayList;

import classes.persona.Persona;
import classes.resposta.Resposta;

/**
 * @class RespostaUsuari
 * @brief Representació d'un conjunt de respostes d'una Persona d'una enquesta.
 * @author Adrián Rodríguez Muñoz
 */
public class RespostaUsuari {
    /** Persona que ha respost l'enquesta. */
    private Persona usuari;

    /** Vector de Resposta a cada pregunta de l'enquesta. */
    private ArrayList<Resposta> respostes;

    // --- CONSTRUCTORA ---

    /**
     * @brief Constructor de RespostaUsuari
     * @param usuari Persona que ha respost l'enquesta.
     * @post RespostaUsuari inicialitzada amb Persona usuari, qui l'ha respost.
     */
    public RespostaUsuari(Persona usuari) {
        this.usuari = usuari;
        respostes = new ArrayList<Resposta>();
    }

    /**
     * @brief Constructor de RespostaUsuari
     * @param usuari Persona que ha respost l'enquesta.
     * @param respostes Vector ja inicialitzat de Resposta a cada pregunta de l'enquesta.
     * @post RespostaUsuari inicialitzada amb Persona usuari, qui l'ha respost i amb el seu conjunt de Respostes.
     */
    public RespostaUsuari(Persona usuari, ArrayList<Resposta> respostes) {
        this.usuari = usuari;
        this.respostes = respostes;
    }

    // --- FUNCIONS PÚBLIQUES ---

    /**
     * @brief Obté la Persona que ha respost l'enquesta.
     * @return Persona propietària del conjunt de Respostes a una enquesta.
     */
    public Persona getUsuari() {
        return usuari;
    }

    /**
     * @brief Obté la Resposta a una pregunta.
     * @param id Número de la Pregunta de la qual es vol obtenir la Resposta.
     * @return Resposta a la pregunta id.
     * @pre id ha d'estar entre 1 i el número total de preguntes que té l'enquesta a la que pertany RespostaUsuari. En cas contrari es retorna null.
     */
    public Resposta get(int id) {
        if (0 <= id && id < respostes.size()) return respostes.get(id);
        else return null;
    }

    /**
     * @brief Obté el tamany del conjunt de Respostes.
     * @return Número de número de respostes a preguntes de l'enquesta a la que pertany RespostaUsuari.
     */
    public int size() {
        return respostes.size();
    }

    /**
     * @brief Obté el número de preguntes de l'enquesta a la que pertany RespostaUsuari.
     * @return Número de preguntes de l'enquesta a la que pertany RespostaUsuari.
     */
    public int getNumeroPreguntes() {
        return respostes.size();
    }

    /**
     * @brief Afegir la resposta d'un usuari.
     * @param resp Instància de Resposta ja inicialitzada.
     * @post S'ha afegit la Resposta al conjunt de respostes de RespostaUsuari.
     */
    public void afegirRespostaUsuari(Resposta resp) {
        respostes.add(resp);
    }

    /**
     * @brief Modificar / substituir una Resposta d'una Pregunta.
     * @param id Número de la Pregunta que es vol canviar la seva Resposta.
     * @param resp Instància de la nova Resposta.
     * @pre id ha d'estar entre 1 i el número total de preguntes que té l'enquesta a la que pertany RespostaUsuari. En cas contrari retorna null.
     * @post S'ha modificat / substituit la Resposta d'una Pregunta.
     */
    public void modificarResposta(int id, Resposta resp) {
        if (0 <= id && id < respostes.size()) respostes.set(id, resp);
    }

    /**
     * @brief Calcular distància de dos instàncies de RespostaUsuari.
     * @param resp L'altra instància de RespostaUsuari amb la qual es vol calcular la distància.
     * @return La distància mitja entre totes les preguntes dels dos conjunts de respostes.
     * @pre Les instàncies de RespostaUsuari han de tindre el mateix número de Respostes.
     */
    public double calcularDistancia(RespostaUsuari resp) {
        double sum_dist = 0.0;
        if (this.respostes.size() != resp.size()) {
            throw new IllegalArgumentException("Els tamanys de les RespostesUsuari no coincideixen.");
        }
        for (int i = 0; i < this.respostes.size(); ++i) {
            sum_dist += Math.pow(this.respostes.get(i).distancia(resp.get(i)), 2.0);
        }
        return Math.sqrt(sum_dist);
    }

    /**
     * @brief Deep copy de la instància RespostaUsuari.
     * @return Nova instància de Respostausuari idèntica a la actual.
     */
    public RespostaUsuari copiaProfunda() {
        ArrayList<Resposta> new_resp = new ArrayList<Resposta>();
        for (int i = 0; i < this.respostes.size(); ++i) {
            if (respostes.get(i) != null) new_resp.add(respostes.get(i).copia());
            else new_resp.add(null);
        }
        return new RespostaUsuari(this.usuari, new_resp);
    }

    /**
     * @brief Compara dues instàncies de RespostaUsuari.
     * @param resp L'altra instància de RespostaUsuari amb la qual es vol comparar.
     * @return True si les dues instàncies de RespostaUsuari són iguals.
     */
    public boolean equal(RespostaUsuari resp) {
        if (this.respostes.size() != resp.size()) {
            return false;
        }
        for (int i = 0; i < this.respostes.size(); ++i) {
            if (!this.respostes.get(i).equals(resp.get(i))) {
                return false;
            }
        }
        return true;
    }
}
