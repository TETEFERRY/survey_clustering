package classes.pregunta;

import classes.persona.Persona;
import classes.resposta.RespostaQualitativaOrdenada;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @class PreguntaQualitativaOrdenada
 * @brief Representació d'una pregunta qualitativa ordenada
 *
 * Una pregunta qualitativa ordenada és aquella que només pot tenir una elecció d'entre varies possibilitats i aquestes tenen una relació mesurable entre si.
 */
public class PreguntaQualitativaOrdenada extends Pregunta {

    // --- ATRIBUTS ---

    /** Llista amb les possibilitats a escollir */
    ArrayList<String> possibilitats;


    // --- CONSTRUCTORES ---

    /**
     * @brief Constructora de la pregunta qualitativa ordenada.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta qualitativa ordenada amb enunciat i opcionalitat corresponents.
     */
    public PreguntaQualitativaOrdenada(String enunciat, boolean opcional) {
        if (enunciat == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        this.enunciat = enunciat;
        this.opcional = opcional;
        possibilitats = new ArrayList<>();
    }

    /**
     * @brief Constructora de la pregunta qualitativa ordenada.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     * @param possibilitats Llista amb les possibilitats a escollir.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta qualitativa ordenada amb enunciat, opcionalitat i possibilitats corresponents.
     */
    public PreguntaQualitativaOrdenada(String enunciat, boolean opcional, ArrayList<String> possibilitats) {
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
     * @brief Calcula la mitjana d'una columna (equivalent a una resposta qualitativa ordenada)
     *
     * @param punts Els punts d'un cluster.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @return Una resposta amb la mitjana de les respostes a l'índex donat
     */
    @Override
    public RespostaQualitativaOrdenada mitjana(ArrayList<RespostaUsuari> punts, final int index) {
        if (punts.isEmpty()) {
            RespostaQualitativaOrdenada novaResposta = new RespostaQualitativaOrdenada(possibilitats.size());
            novaResposta.setResposta(0);
            return novaResposta;
        }

        int[] totals = new int[possibilitats.size()];

        for (RespostaUsuari respostes : punts) {
            RespostaQualitativaOrdenada resposta = (RespostaQualitativaOrdenada) respostes.get(index);
            ++totals[resposta.getResposta()];
        }

        int nouTotal = 0;
        int max = Integer.MIN_VALUE;
        for (int i = 0; i < totals.length; ++i) {
            if (totals[i] > max) {
                nouTotal = i;
                max = totals[i];
            }
        }

        RespostaQualitativaOrdenada novaResposta = new RespostaQualitativaOrdenada(possibilitats.size());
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

        int[] totals = new int[possibilitats.size()];

        for (RespostaUsuari respostes : enquesta.values()) {
            RespostaQualitativaOrdenada resposta = (RespostaQualitativaOrdenada) respostes.get(index);
            if (resposta == null) continue;
            ++totals[resposta.getResposta()];
        }

        int nouTotal = 0;
        int max = Integer.MIN_VALUE;
        for (int i = 0; i < totals.length; ++i) {
            if (totals[i] > max) {
                nouTotal = i;
                max = totals[i];
            }
        }

        RespostaQualitativaOrdenada novaResposta = new RespostaQualitativaOrdenada(possibilitats.size());
        novaResposta.setResposta(nouTotal);

        for (RespostaUsuari respostaUser : enquesta.values()) {
            if (respostaUser.get(index) == null) respostaUser.modificarResposta(index,novaResposta);
        }
    }

    /**
     * @brief Genera una resposta qualitativa ordenada nova.
     * @return Una resposta qualitativa ordenada nova.
     */
    @Override
    public RespostaQualitativaOrdenada generarResposta() { return new RespostaQualitativaOrdenada(possibilitats.size()); }

    /**
     * @brief Obté de quin tipus és la pregunta.
     * @return Un String amb el tipus de la pregunta en minúscula.
     */
    @Override
    public String getTipus() { return "QualitativaOrdenada"; }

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
