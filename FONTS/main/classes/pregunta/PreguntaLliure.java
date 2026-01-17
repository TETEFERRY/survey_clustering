package classes.pregunta;

import classes.persona.Persona;
import classes.resposta.RespostaLliure;
import classes.respostaUsuari.RespostaUsuari;

import java.util.*;

/**
 * @class PreguntaLliure
 * @brief Representació d'una pregunta lliure
 *
 * Una pregunta lliure és aquella que pot ser resposta amb un string qualsevol.
 */
public class PreguntaLliure extends Pregunta {

    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora de la pregunta lliure.
     *
     * @param enunciat L'enunciat de la pregunta.
     * @param opcional Si la pregunta és o no opcional.
     *
     * @pre L'enunciat no pot ser null.
     * @post S'ha creat una nova pregunta lliure amb enunciat i opcionalitat corresponents.
     */
    public PreguntaLliure(String enunciat, boolean opcional) {
        if (enunciat == null) throw new IllegalArgumentException("L'enunciat no pot ser null");
        this.enunciat = enunciat;
        this.opcional = opcional;
    }


    // --- FUNCIONS ---

    /**
     * @brief Calcula la mitjana d'una columna (equivalent a una resposta lliure)
     *
     * @param punts Els punts d'un cluster.
     * @param index Índex per determinar la columna a utilitzar.
     *
     * @return Una resposta amb la mitjana de les respostes a l'índex donat
     */
    @Override
    public RespostaLliure mitjana(ArrayList<RespostaUsuari> punts, final int index) {
        if (punts.isEmpty()) {
            RespostaLliure novaResposta = new RespostaLliure();
            novaResposta.setResposta("");
            return novaResposta;
        }

        double menorDistancia = Double.MAX_VALUE;
        String millorResposta = (String) punts.get(0).get(index).getResposta();

        for (RespostaUsuari respostes : punts) {
            RespostaLliure r1 = (RespostaLliure) respostes.get(index);
            String candidat = r1.getResposta();
            double distanciaTotal = 0.0d;
            for (RespostaUsuari respostes2 : punts) {
                if (respostes == respostes2) continue;
                distanciaTotal += r1.distancia(respostes2.get(index));
            }
            if (distanciaTotal < menorDistancia) {
                menorDistancia = distanciaTotal;
                millorResposta = candidat;
            }
        }

        RespostaLliure novaResposta = new RespostaLliure();
        novaResposta.setResposta(millorResposta);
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

        double menorDistancia = Double.MAX_VALUE;
        String millorResposta = "";

        for (RespostaUsuari respostaUser : enquesta.values()) {
            RespostaLliure r1 = (RespostaLliure) respostaUser.get(index);
            if (r1 == null) continue;

            String candidat = r1.getResposta();
            double distanciaTotal = 0.0d;

            for (RespostaUsuari respostaUser2 : enquesta.values()) {
                RespostaLliure r2 = (RespostaLliure) respostaUser2.get(index);
                if (r2 == null || r1 == r2) continue;

                double distancia = r1.distancia(r2);
                distanciaTotal += distancia;
            }

            if (distanciaTotal < menorDistancia) {
                menorDistancia = distanciaTotal;
                millorResposta = candidat;
            }
        }

        System.out.println(millorResposta);

        RespostaLliure novaResposta = new RespostaLliure();
        novaResposta.setResposta(millorResposta);
        for (RespostaUsuari respostaUser : enquesta.values()) {
            if (respostaUser.get(index) == null) respostaUser.modificarResposta(index,novaResposta);
        }
    }

    /**
     * @brief Genera una resposta lliure nova.
     * @return Una resposta lliure nova.
     */
    @Override
    public RespostaLliure generarResposta() { return new RespostaLliure(); }

    /**
     * @brief Obté de quin tipus és la pregunta.
     * @return Un String amb el tipus de la pregunta en minúscula.
     */
    @Override
    public String getTipus() { return "Lliure"; }

    /**
     * @brief Treu per pantalla la pregunta.
     */
    @Override
    public void imprimir() { System.out.println(enunciat+"\n"); }
}
