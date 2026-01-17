package classes.pregunta;

import classes.persona.Persona;
import classes.resposta.Resposta;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @class Pregunta
 * @brief Representació abstracta d'una pregunta qualsevol
 */
public abstract class Pregunta {
    // --- ATRIBUTS ---
    /** Enunciat de la pregunta */
    protected String enunciat;

    /** Booleà per saber si és opcinal */
    protected boolean opcional;


    // --- FUNCIONS ABSTRACTES ---

    /**
     * @brief Calcula la mitjana d'una columna (equivalent a un tipus de resposta)
     *
     * @param punts Els punts d'un cluster.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @return Una resposta amb la mitjana de les respostes a l'índex donat
     */
    public abstract Resposta mitjana(ArrayList<RespostaUsuari> punts, final int index);

    /**
     * @brief Calcula la mitjana d'una columna sense tenir en compte els nulls, als que dóna aquest valor mitjà
     *
     * @param enquesta Enquesta a arreglar.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @post L'enquesta no té respostes nules a l'índex. Aqueslles que eren nules ara tenen el valor mitjà de les que no ho eren des d'un principi.
     */
    public abstract void arreglarOpcionalsNuls(HashMap<Persona,RespostaUsuari> enquesta, final int index);

    /**
     * @brief Genera una resposta del tipus de la pregunta.
     * @return Una resposta del tipus de la pregunta.
     */
    public abstract Resposta generarResposta();

    /**
     * @brief Obté de quin tipus és la pregunta.
     * @return Un String amb el tipus de la pregunta en minúscula.
     */
    public abstract String getTipus();

    /**
     * @brief Treu per pantalla la pregunta (i les possibilitats, si en té).
     */
    public abstract void imprimir();


    // --- FUNCIONS PÚBLIQUES GENERALS ---

    /**
     * @brief Canvia l'enunciat que hi havia per un de nou.
     *
     * @param text Nou enunciat
     *
     * @post L'enunciat ara és el del text proporcionat.
     */
    public void setEnunciat(String text) {
        if (text == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        enunciat = text;
    }

    /**
     * @brief Obté l'enunciat.
     * @return L'enunciat de la pregunta.
     */
    public String getEnunciat() { return enunciat; }

    /**
     * @brief Canvia la opcinalitat de la pregunta.
     *
     * @param opcional Booleà per saber si la pregunta és opcional o no.
     *
     * @post opcional té el valor proporiconat.
     */
    public void setOpcional(boolean opcional) { this.opcional = opcional; }

    /**
     * @brief Obté si la pregunta és opcional o no.
     * @return true si la pregunta és opcinal i false si no ho és.
     */
    public boolean esOpcional() { return this.opcional; }
}
