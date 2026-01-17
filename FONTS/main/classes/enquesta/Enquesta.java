package classes.enquesta;

import java.util.ArrayList;
import java.util.HashMap;

import classes.pregunta.Pregunta;
import classes.persona.Persona;
import classes.respostaUsuari.RespostaUsuari;

/**
 * @class Enquesta
 * @brief Representació d'una enquesta. Guarda preguntes i respostes.
 * @author Adrián Rodríguez Muñoz
 */
public class Enquesta {
    /** Nom de l'enquesta */
    private String id;

    /** Persona propietària / creadora de l'enquesta */
    private Persona creador;

    /** Vector que emmagatzema totes les preguntes que conformen l'enquesta */
    private ArrayList<Pregunta> v_preg;

    /** Map que relaciona les persones que han respost amb el seu conjunt de respostes */
    private HashMap<Persona, RespostaUsuari> m_resp;

    // --- CONSTRUCTORA ---

    /**
     * @brief Constructor principal d'Enquesta.
     * Inicialitza Enquesta amb el seu propietari i el seu nom.
     * @param creador propietari / creador de l'enquesta.
     * @param id Nom de l'enquesta.
     * 
     * @post Enquesta inicialitzada amb propietari i nom.
     */
    public Enquesta(Persona creador, String id) {
        this.id = id;
        this.creador = creador;
        this.v_preg = new ArrayList<Pregunta>();
        this.m_resp = new HashMap<Persona, RespostaUsuari>();
    }

    // --- FUNCIONS PÚBLIQUES ---

    /**
     * @brief Obté el propietari / creador de l'enquesta.
     * @return La instància de Persona propietaria / creadora.
     */
    public Persona getCreador() {
        return creador;
    }

    /**
     * @brief Obté el nom de l'enquesta.
     * @return Nom de l'enquesta.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Obté la pregunta que s'especifica.
     * @param id_p Número de la pregunta que es vol obtenir.
     * @return Instància de Pregunta.
     * @pre id_p ha d'estar entre 1 i el número total de preguntes que té l'enquesta. En cas contrari es retorna null.
     */
    public Pregunta getPregunta(int id_p) {
        if (0 <= id_p && id_p < v_preg.size()) return v_preg.get(id_p);
        else return null;
    }

    /**
     * @brief Obté el número de preguntes que té l'enquesta.
     * @return Número de preguntes.
     */
    public int getNumeroPreguntes() {
        return v_preg.size();
    }

    /**
     * @brief Afegir una pregunta a la enquesta.
     * @param preg Instància de Pregunta ja inicialitzada.
     * @post S'ha afegit una pregunta al final de l'enquesta.
     */
    public void afegir_pregunta(Pregunta preg) {
        v_preg.add(preg);
    }

    /**
     * @brief Modificar / substituir una pregunta de l'enquesta.
     * @param id_p Número de la pregunta que es vol modificar / substituir.
     * @param preg Instància de la nova Pregunta.
     * @pre id_p ha d'estar entre 1 i el número total de preguntes que té l'enquesta. En cas contrari no es modifica res, l'estat de l'enquesta no es veu modificat.
     * @post La pregunta número id_p s'ha substituit per preg a l'enquesta.
     */
    public void modificar_pregunta(int id_p, Pregunta preg) {
        if (0 <= id_p && id_p < v_preg.size()) v_preg.set(id_p, preg);
    }

    /**
     * @brief Eliminar una pregunta de l'enquesta.
     * @param id_p Número de la pregunta que es vol eliminar.
     * @pre id_p ha d'estar entre 1 i el número total de preguntes que té l'enquesta. En cas contrari no s'elimina cap pregunta, l'estat de l'enquesta no es veu modificat.
     * @post S'elimina la pregunta número id_p de l'enquesta.
     */
    public void eliminar_pregunta(int id_p) {
        if (0 <= id_p && id_p < v_preg.size()) v_preg.remove(id_p);
    }

    /**
     * @brief Obté les respostes de la instància Persona de totes les preguntes de l'enquesta.
     * @param usuari Instància de persona que ha respost l'enquesta.
     * @return Respostes d'una Persona a totes les preguntes de l'enquesta.
     * @pre usuari ha d'haver respost prèviament l'enquesta (és a dir, la seva resposta ha d'haver sigut afegida prèviament). En cas contrari es retorna null.
     */
    public RespostaUsuari getRespostaUsuari(Persona usuari) {
        if (m_resp.containsKey(usuari)) return m_resp.get(usuari);
        else return null;
    }

    /**
     * @brief Obté totes les respostes de totes les persones que han respost l'enquesta.
     * @return Hash Map del conjunt de respostes de cada persona.
     */
    public HashMap<Persona, RespostaUsuari> getMapaRespostes() {
        return m_resp;
    }

    /**
     * @brief Obté el tipus d'una pregunta de l'enquesta.
     * @param i Número de la pregunta de la que es vol obtenir el tipus.
     * @return Tipus de la pregunta i.
     * @pre i ha d'estar entre el 1 i el número total de preguntes que té l'enquesta. En cas contrari es retorna null.
     */
    public String getTipusPregunta(int i) {
        if (0 <= i && i < v_preg.size()) return v_preg.get(i).getTipus();
        else return null;
    }

    /**
     * @brief Obté el número de respostes que té l'enquesta.
     * @return Número de respostes de l'enquesta.
     */
    public int getNumeroRespostes() {
        return m_resp.size();
    }

    /**
     * @brief Afegir una resposta a l'enquesta.
     * @param resp Instància de RespostaUsuari ja inicialitzada.
     * @pre Una Persona només pot respondre una vegada a l'enquesta. En cas contrari es sobreescriurà la resposta anterior.
     * @post S'han afegit les respostes d'una Persona a totes les preguntes de l'enquesta.
     */
    public void afegir_resposta(RespostaUsuari resp) {
        Persona usuari;
        if (resp != null) usuari = resp.getUsuari();
        else usuari = null;
        m_resp.put(usuari, resp);
    }

    /**
     * @brief Modificar / sustituir una resposta a l'enquesta.
     * @param resp Instància de RespostaUsuari ja inicialitzada.
     * @pre La persona que figura en el conjunt de respostes de la instància RespostaUsuari ha d'haver respost prèviament l'enquesta (és a dir, la seva resposta ha d'haver sigut afegida prèviament). En cas contrari l'estat de l'enquesta no es veu modificat.
     * @post S'han substituit totes les respostes d'una Persona a totes les preguntes de l'enquesta.
     */
    public void modificar_resposta(RespostaUsuari resp) {
        Persona usuari;
        if (resp != null) usuari = resp.getUsuari();
        else usuari = null;
        if (m_resp.containsKey(usuari)) m_resp.put(usuari, resp);
    }

    /**
     * @brief Eliminar una resposta de l'enquesta.
     * @param usuari Persona que ha respost el conjunt de respostes que es vol eliminar.ç
     * @pre usuari ha d'haver respost prèviament l'enquesta (és a dir, la seva resposta ha d'haver sigut afegida prèviament). en cas contrari l'estat de l'enquesta no es veu modificat.
     * @post S'elimina el conjunt de respostes d'un usuari de totes les preguntes de l'enquesta.
     */
    public void eliminar_resposta(Persona usuari) {
        if (m_resp.containsKey(usuari)) m_resp.remove(usuari);
    }

    /**
     * @brief Obté totes les preguntes de l'enquesta.
     * @return Torna un vector de instàncies Pregunta que formen part de l'enquesta.
     */
    public ArrayList<Pregunta> obtenirPreguntes() {
        return v_preg;
    }

    /**
     * @brief Deep copy de l'enquesta sencera.
     * @return Nova instància d'Enquesta idèntica a la actual.
     */
    public Enquesta copiaProfunda() {
        Enquesta copia = new Enquesta(creador, id);
        for (int i = 0; i < v_preg.size(); ++i) {
            copia.afegir_pregunta(v_preg.get(i));
        }
        for (RespostaUsuari respostaUsuari : m_resp.values()) {
            copia.afegir_resposta(respostaUsuari.copiaProfunda());
        }
        return copia;
    }

    /**
     * @brief Canvia les respostes null per els valors mitjans per fer l'anàlisi.
     * Per a més informació, veure la funció arreglarOpcionalsNuls() a la classe Pregunta.
     * @post Es canvien les respostes null per el valor mitjà de les respostes no null d'una mateixa pregunta. Es fa per totes les preguntes.
     */
    public void arreglarNulls() {
        for (int i = 0; i < v_preg.size(); ++i) {
            v_preg.get(i).arreglarOpcionalsNuls(m_resp, i);
        }
    }
}
