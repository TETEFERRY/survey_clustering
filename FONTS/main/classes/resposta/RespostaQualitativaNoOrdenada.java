package classes.resposta;
/**
 * @class RespostaQualitativaNoOrdenada
 * @brief Resposta Qualitativa No Ordenada
 *
 * Guarda la informació d'una resposta de tipus Qualitativa No Ordenada.
 *
 * @author Mario Cid
 */
public class RespostaQualitativaNoOrdenada extends Resposta {
    /** Resposta */
    private int resp;
    /** Màxim modul */
    int maxMod;
    /**
     * @brief Constructora d'una resposta Qualitativa No Ordenada
     * @param max Màxim módul de la pregunta
     * @post Resposta Qualitativa No Ordenada amb resposta no valida i mòdul máxim
     */
    public RespostaQualitativaNoOrdenada(int max) {
        this.maxMod = max;
        this.resp = -1;
    }
    /**
     * @brief Obté el valor de la respsota
     * @return Un int amb el valor de la resposta
     */
    public Integer getResposta() {
        return resp;
    }
    /**
     * @brief Cambia el valor de la resposta
     * @param r int amb la resposta
     * @post El valor de la resposta és el del parametre si el valor es correcte
     */
    public void setResposta(Object r) {
        this.resp = (int) r;
        if (resp >= maxMod) System.out.println("Resposta no valida per la pregunta");
    }
    /**
     * @brief Calcul de la distància amb una altra resposta
     * @param resposta Resposta del mateix tipus
     * @pre La Resposta resposta és del mateix tipus i no nula
     * @return Distància normalitzada entre les 2 respostes
     */
    public double distancia(Resposta resposta) {
        if (resposta==null) throw new NullPointerException("Resposta nula");
        RespostaQualitativaNoOrdenada r = (RespostaQualitativaNoOrdenada) resposta;
        int punt = r.getResposta();
        if (punt == resp) return 0;
        else return 1;
    }
    /**
     * @brief Crea una còpia de la resposta
     * @return RespostaQualitativaNoOrdenada amb el mateix valor
     */
    public RespostaQualitativaNoOrdenada copia() {
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(maxMod);
        r.setResposta(resp);
        return r;
    }
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public boolean equals(Resposta r){
        RespostaQualitativaNoOrdenada r2 = (RespostaQualitativaNoOrdenada) r;
        return resp==r2.getResposta();
    }
}
