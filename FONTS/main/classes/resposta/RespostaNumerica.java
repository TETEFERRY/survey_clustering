package classes.resposta;

import classes.pregunta.PreguntaNumerica;
/**
 * @class RespostaNumerica
 * @brief Resposta Numerica
 *
 * Guarda la informació d'una resposta de tipus Numerica.
 *
 * @author Mario Cid
 */
public class RespostaNumerica extends Resposta {
    /** Resposta */
    private double resp;
    /** Pregunta asociada */
    private PreguntaNumerica pn;
    /**
     * @brief Constructora d'una resposta Numerica
     * @param pn Pregunta asociada a la resposta
     * @post Resposta Numerica amb resposta buida i pregunta asociada
     */
    public RespostaNumerica(PreguntaNumerica pn) {
        this.resp=-1;
        this.pn = pn;
    }
    /**
     * @brief Obté el valor de la respsota
     * @return Un ArrayList<Integer> amb el valor de la resposta
     */
    public Double getResposta(){
        return resp;
    }
    /**
     * @brief Cambia el valor de la resposta
     * @param r double amb la resposta
     * @post El valor de la resposta és el del parametre i actualització de maxim i mínim de la pregunta
     */
    public void setResposta(Object r){
        this.resp=(double) r;
        pn.setMaxIfPossible((double)r);
        pn.setMinIfPossible((double)r);
    }
    /**
     * @brief Calcul de la distància amb una altra resposta
     * @param r Resposta del mateix tipus
     * @pre La Resposta R és del mateix tipus i no nula
     * @return Distància normalitzada entre les 2 respostes
     */
    public double distancia(Resposta r){
        if (r==null)throw new NullPointerException("Resposta nula");
        RespostaNumerica punt = (RespostaNumerica) r;
        double max = pn.getMax();
        double min = pn.getMin();
        if (max==min) return 0;
        return Math.abs(resp-punt.getResposta())/Math.abs(max-min);
    }
    /**
     * @brief Crea una còpia de la resposta
     * @return RespostaNumerica amb el mateix valor
     */
    public RespostaNumerica copia() {
        RespostaNumerica r = new RespostaNumerica(pn);
        r.setResposta(resp);
        return r;
    }
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public boolean equals(Resposta r){
        RespostaNumerica r2 = (RespostaNumerica) r;
        return resp==r2.getResposta();
    }
}