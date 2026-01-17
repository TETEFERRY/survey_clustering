package classes.pregunta;

import classes.persona.Persona;
import classes.resposta.RespostaMultipleChoice;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @class PreguntaMultipleChoice
 * @brief Representació d'una pregunta de resposta múltiple
 *
 * Una pregunta de reposta múltiple o multiple choice és aquella que pot tenir més d'una elecció d'entre varies possibilitats.
 */
public class PreguntaMultipleChoice extends Pregunta {

    // --- ATRIBUTS ---

    /** Llista amb les possibilitats a escollir */
    ArrayList<String> possibilitats;


    // --- CONSTRUCTORES ---

    /**
     * @brief Constructora de la pregunta multiple choice.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta multiple choice amb enunciat i opcionalitat corresponents.
     */
    public PreguntaMultipleChoice(String enunciat, boolean opcional) {
        if (enunciat == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        this.enunciat = enunciat;
        this.opcional = opcional;
        possibilitats = new ArrayList<>();
    }

    /**
     * @brief Constructora de la pregunta multiple choice.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     * @param possibilitats Llista amb les possibilitats a escollir.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta multiple choice amb enunciat, opcionalitat i possibilitats corresponents.
     */
    public PreguntaMultipleChoice(String enunciat, boolean opcional, ArrayList<String> possibilitats) {
        if (enunciat == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        this.enunciat = enunciat;
        this.opcional = opcional;
        this.possibilitats = possibilitats;
    }


    // --- FUNCIONS ---

    /**
     * @brief Afegeix una possibilitat més
     * @param possibilitat Nova possibilitat a respondre
     * @post S'ha afegit una nova possibilitat
     */
    public void afegirPossibilitat(String possibilitat) {
        if (enunciat == null) throw new IllegalArgumentException("Les respostes a escollir no poden ser null");
        possibilitats.add(possibilitat);
    }

    /**
     * @brief Calcula la mitjana d'una columna (equivalent a una resposta multiple choice)
     *
     * @param punts Els punts d'un cluster.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @return Una resposta amb la mitjana de les respostes a l'índex donat
     */
    @Override
    public RespostaMultipleChoice mitjana(ArrayList<RespostaUsuari> punts, final int index) {
        if (punts.isEmpty()) {
            RespostaMultipleChoice novaResposta = new RespostaMultipleChoice(possibilitats.size());
            ArrayList<Integer> nouArray = new ArrayList<>();
            nouArray.add(0);
            novaResposta.setResposta(nouArray);
            return novaResposta;
        }

        double[] totals = new double[possibilitats.size()];

        for (RespostaUsuari respostaUsuari : punts) {
            RespostaMultipleChoice respostes = (RespostaMultipleChoice) respostaUsuari.get(index);
            ArrayList<Integer> resposta = respostes.getResposta();
            for (int e : resposta) ++totals[e];
        }

        ArrayList<Integer> nouTotal = new ArrayList<>();
        for (int i = 0; i < totals.length; ++i) {
            if (totals[i] > (double)punts.size()/2) nouTotal.add(i);
        }

        RespostaMultipleChoice novaResposta = new RespostaMultipleChoice(possibilitats.size());
        novaResposta.setResposta(nouTotal);
        return novaResposta;
    }

    /**
     * @brief Calcula la mitjana d'una columna sense tenir en compte els nulls, als que dóna aquest valor mitjà
     *
     * @param enquesta Enquesta a arreglar.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @post L'enquesta no té respostes nules a l'índex. Aqueslles que eren nules ara tenen el valor mitjà de les que no ho eren des d'un principi.
     */
    @Override
    public void arreglarOpcionalsNuls(HashMap<Persona,RespostaUsuari> enquesta, final int index) {
        if (enquesta.isEmpty()) {
            throw new IllegalArgumentException("No hi ha respostes a analitzar");
        }

        double[] totals = new double[possibilitats.size()];
        double counterNotNulls = 0;

        for (RespostaUsuari respostaUser : enquesta.values()) {
            RespostaMultipleChoice r = (RespostaMultipleChoice) respostaUser.get(index);
            if (r == null) continue;
            ArrayList<Integer> resposta = r.getResposta();
            for (int e : resposta) ++totals[e];
            ++counterNotNulls;
        }

        ArrayList<Integer> nouTotal = new ArrayList<>();
        for (int i = 0; i < totals.length; ++i) {
            if (totals[i] > counterNotNulls/2) nouTotal.add(i);
        }

        RespostaMultipleChoice novaResposta = new RespostaMultipleChoice(possibilitats.size());
        novaResposta.setResposta(nouTotal);

        for (RespostaUsuari respostaUser : enquesta.values()) {
            if (respostaUser.get(index) == null) respostaUser.modificarResposta(index,novaResposta);
        }
    }

    /**
     * @brief Genera una resposta multiple choice nova.
     * @return Una resposta multiple choice nova.
     */
    @Override
    public RespostaMultipleChoice generarResposta() { return new RespostaMultipleChoice(possibilitats.size()); }

    /**
     * @brief Obté de quin tipus és la pregunta.
     * @return Un String amb el tipus de la pregunta en minúscula.
     */
    @Override
    public String getTipus() { return "MultipleChoice"; }

    /**
     * @brief Treu per pantalla la pregunta i les seves possibilitats.
     */
    @Override
    public void imprimir() {
        System.out.println(enunciat);
        for (String p : possibilitats) {
            System.out.println("    - " + p);
        }
        System.out.println();
    }

    /**
     * @brief Obté les possibilitats de la pregunta.
     * @return Una llista amb les possiblitats a respondre a la pregunta.
     */
    public ArrayList<String> getPossibilitats() { return possibilitats; }
}
