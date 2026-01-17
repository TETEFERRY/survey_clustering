package classes.pregunta;

import classes.persona.Persona;
import classes.resposta.RespostaNumerica;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @class PreguntaNumerica
 * @brief Representació d'una pregunta numèrica
 *
 * Una pregunta numèrica és aquella que pot ser resposta amb números reals.
 */
public class PreguntaNumerica extends Pregunta {

    // --- ATRIBUTS ---

    /** Valor màxim de totes les respostes a la pregunta */
    double max;

    /** Valor mínim de totes les respostes a la pregunta */
    double min;


    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora de la pregunta numèrica.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta numèrica amb enunciat i opcionalitat corresponents.
     */
    public PreguntaNumerica(String enunciat, boolean opcional) {
        if (enunciat == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        this.enunciat = enunciat;
        this.opcional = opcional;
        max = Double.MIN_VALUE;
        min = Double.MAX_VALUE;
    }


    // --- FUNCIONS ---

    /**
     * @brief Calcula la mitjana d'una columna (equivalent a una resposta numèrica)
     *
     * @param punts Els punts d'un cluster.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @return Una resposta amb la mitjana de les respostes a l'índex donat
     */
    @Override
    public RespostaNumerica mitjana(ArrayList<RespostaUsuari> punts, final int index) {
        if (punts.isEmpty()) {
            RespostaNumerica novaResposta = new RespostaNumerica(this);
            novaResposta.setResposta(0.0d);
            return novaResposta;
        }

        double total = 0.0d;

        for (RespostaUsuari respostes : punts) total += (double) respostes.get(index).getResposta();
        total /= punts.size();
        RespostaNumerica novaResposta = new RespostaNumerica(this);
        novaResposta.setResposta(total);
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

        double total = 0.0d;
        int notNullCounter = 0;

        for (RespostaUsuari respostaUser : enquesta.values()) {
            RespostaNumerica r = (RespostaNumerica) respostaUser.get(index);
            if (r == null) continue;
            total += r.getResposta();
            ++notNullCounter;
        }

        RespostaNumerica novaResposta = new RespostaNumerica(this);
        if (notNullCounter == 0) novaResposta.setResposta(0.0);
        else {
            total /= notNullCounter;
            novaResposta.setResposta(total);
        }

        for (RespostaUsuari respostaUser : enquesta.values()) {
            if (respostaUser.get(index) == null) respostaUser.modificarResposta(index,novaResposta);
        }
    }

    /**
     * @brief Genera una resposta numèrica nova.
     * @return Una resposta numèrica nova.
     */
    @Override
    public RespostaNumerica generarResposta() { return new RespostaNumerica(this); }

    /**
     * @brief Obté de quin tipus és la pregunta.
     * @return Un String amb el tipus de la pregunta en minúscula.
     */
    @Override
    public String getTipus() { return "Numerica"; }

    /**
     * @brief Treu per pantalla la pregunta.
     */
    @Override
    public void imprimir() { System.out.println(enunciat+"\n"); }

    /**
     * @brief Canvia el valor del màxim si el paràmetre és major.
     * @param val Valor numèric.
     * @post max ara té el valor val si aquest és major.
     */
    public void setMaxIfPossible(double val) { if (val > max) max = val; }

    /**
     * @brief Retorna max.
     * @return Retorna el valor numèric més gran de totes les respostes de la pregunta.
     */
    public double getMax() { return max; }

    /**
     * @brief Canvia el valor del mínim si el paràmetre és menor.
     * @param val Valor numèric.
     * @post min ara té el valor val si aquest és menor.
     */
    public void setMinIfPossible(double val) { if (val < min) min = val; }

    /**
     * @brief Retorna min.
     * @return Retorna el valor numèric més petit de totes les respostes de la pregunta.
     */
    public double getMin() { return min; }
}
