package classes.guardar;

import classes.enquesta.Enquesta;
import classes.persona.Persona;
import classes.pregunta.Pregunta;
import classes.pregunta.PreguntaMultipleChoice;
import classes.pregunta.PreguntaQualitativaNoOrdenada;
import classes.pregunta.PreguntaQualitativaOrdenada;
import classes.resposta.*;
import classes.respostaUsuari.RespostaUsuari;
import controladors.ControladorPersistencia;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @class Guardar
 * @brief Transformador a Strings guardables en el format .csv (Singleton)
 *
 *        Transforma enquestes, respostes i el HashMap d'usuaris a un String que el
 *        Controlador de Persistencia pot guardar.
 *
 * @author Pol Parera
 */
public class Guardar {

    // --- ATRIBUTS ---

    /** Instància única per al singleton */
    private static Guardar self = null;

    /** Instància de la classe del controlador de persistència */
    private ControladorPersistencia controladorPersistencia;


    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private Guardar() {
        controladorPersistencia = ControladorPersistencia.getInstance();
    }


    // --- FUNCIONS PÚBLIQUES ---

    /**
     * @brief Obté l'única instància de la classe.
     * @return La instància de Guardar.
     */
    public static Guardar getInstance() {
        if (self == null)
            self = new Guardar();
        return self;
    }

    /**
     * @brief Guarda l'enquesta a les exportades.
     *
     * Un cop fet tothom podrà respondre i importar l'enquesta.
     *
     * @param enquesta Enquesta a guardar.
     *
     * @post S'ha guardat l'enquesta a la carpeta 'exportades'.
     */
    public void exportarEnquesta(Enquesta enquesta) {
        controladorPersistencia.exportarEnquesta(enquesta.getId(),
                enquestaToString(enquesta));
    }

    /**
     * @brief Guarda l'enquesta a la carpeta de l'usuari.
     *
     * @param enquesta Enquesta a guardar.
     *
     * @post S'ha guardat l'enquesta a la carpeta personal de l'usuari.
     */
    public void guardarEnquesta(Enquesta enquesta, Persona usuari) {
        controladorPersistencia.guardarComoEnquesta(usuari.getNom(),
                enquesta.getId(), enquestaToString(enquesta));
    }

    /**
     * @brief Transforma les respostes de l'enquesta a un format llegible per la clase Importar i les guarda.
     *
     * @param enquesta Enquesta a guardar.
     *
     * @post S'han guardat les respostes de l'enquesta a disc.
     */
    public void guardarRespostes(Enquesta enquesta) {
        StringBuilder sb = new StringBuilder();
        ArrayList<Pregunta> v_preg = enquesta.obtenirPreguntes();
        HashMap<Persona, RespostaUsuari> m_resp = enquesta.getMapaRespostes();

        int counter = 0;
        for (Persona persona : m_resp.keySet()) {
            ++counter;
            sb.append(persona.getNom());
            RespostaUsuari respostaUsuari = m_resp.get(persona);
            for (int i = 0; i < respostaUsuari.size(); ++i) {
                Resposta resposta = respostaUsuari.get(i);
                // Si la resposta és null (pregunta opcional no contestada), afegir camp buit
                if (resposta == null) {
                    sb.append(";");
                    continue;
                }
                Pregunta pregunta = v_preg.get(i);
                switch (v_preg.get(i).getTipus()) {
                    case "QualitativaOrdenada": {
                        sb.append(";");
                        int index = ((RespostaQualitativaOrdenada) resposta).getResposta();
                        sb.append(((PreguntaQualitativaOrdenada) pregunta).getPossibilitats().get(index));
                        break;
                    }
                    case "QualitativaNoOrdenada": {
                        sb.append(";");
                        int index = ((RespostaQualitativaNoOrdenada) resposta).getResposta();
                        sb.append(((PreguntaQualitativaNoOrdenada) pregunta).getPossibilitats().get(index));
                        break;
                    }
                    case "Numerica": {
                        sb.append(";");
                        sb.append(((RespostaNumerica) resposta).getResposta());
                        break;
                    }
                    case "Lliure": {
                        sb.append(";");
                        sb.append(((RespostaLliure) resposta).getResposta());
                        break;
                    }
                    case "MultipleChoice": {
                        sb.append(";");
                        ArrayList<Integer> escollits = ((RespostaMultipleChoice) resposta).getResposta();
                        ArrayList<String> possibilitats = ((PreguntaMultipleChoice) pregunta).getPossibilitats();
                        if (!escollits.isEmpty())
                            sb.append(possibilitats.get(escollits.get(0)));
                        for (int j = 1; j < escollits.size(); ++j) {
                            sb.append(",");
                            sb.append(possibilitats.get(escollits.get(j)));
                        }
                        break;
                    }
                }
            }
            if (counter != m_resp.size())
                sb.append("\n");
        }

        controladorPersistencia.exportarRespostes(enquesta.getId(), sb.toString());
    }

    /**
     * @brief Transforma el HashMap d'usuaris registrats a un format llegible per la clase Importar i els guarda.
     *
     * @param usuaris Usuaris a guardar.
     *
     * @post S'han guardat els usuaris registrats a disc.
     */
    public String guardarUsuaris(HashMap<String, Persona> usuaris) {
        StringBuilder sb = new StringBuilder();

        int counter = 0;
        for (Persona usuari : usuaris.values()) {
            ++counter;
            sb.append(usuari.getNom());
            sb.append(";");
            sb.append(usuari.getHash());
            sb.append(";");
            sb.append(usuari.getSalt());

            if (counter != usuaris.size())
                sb.append("\n");
        }
        controladorPersistencia.guardarUsuaris(sb.toString());
        return "true";
    }


    // --- FUNCIONS PRIVADES ---

    /**
     * @brief Transforma una enquesta a un String legíble per la classe Importar.
     *
     * @param enquesta Enquesta a transformar.
     *
     * @return Un String amb l'enquesta en el nostre format .csv.
     */
    private String enquestaToString(Enquesta enquesta) {
        StringBuilder sb = new StringBuilder();
        ArrayList<Pregunta> v_preg = enquesta.obtenirPreguntes();

        for (Pregunta pregunta : v_preg) {
            String tipus = pregunta.getTipus();
            sb.append(tipus);
            sb.append(";");
            sb.append(pregunta.getEnunciat());
            sb.append(";");
            if (pregunta.esOpcional())
                sb.append("opcional");
            else
                sb.append("obligatoria");
            switch (tipus) {
                case "QualitativaOrdenada": {
                    ArrayList<String> possibilitats = ((PreguntaQualitativaOrdenada) pregunta).getPossibilitats();
                    for (String pos : possibilitats) {
                        sb.append(";");
                        sb.append(pos);
                    }
                    break;
                }
                case "QualitativaNoOrdenada": {
                    ArrayList<String> possibilitats = ((PreguntaQualitativaNoOrdenada) pregunta).getPossibilitats();
                    for (String pos : possibilitats) {
                        sb.append(";");
                        sb.append(pos);
                    }
                    break;
                }
                case "MultipleChoice": {
                    ArrayList<String> possibilitats = ((PreguntaMultipleChoice) pregunta).getPossibilitats();
                    for (String pos : possibilitats) {
                        sb.append(";");
                        sb.append(pos);
                    }
                    break;
                }
            }
            if (pregunta != v_preg.get(v_preg.size() - 1))
                sb.append("\n");
        }
        return sb.toString();
    }
}
