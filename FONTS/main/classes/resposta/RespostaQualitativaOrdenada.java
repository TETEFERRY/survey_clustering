package classes.resposta;
/**
 * @class RespostaQualitativaOrdenada
 * @brief Resposta Qualitativa Ordenada
 *
 * Guarda la informació d'una resposta de tipus Qualitativa Ordenada.
 *
 * @author Mario Cid
 */
public class RespostaQualitativaOrdenada extends Resposta {
    /** Resposta */
    private int resp;
    /** Màxim modul */
    int maxMod;
    /**
     * @brief Constructora d'una resposta Qualitativa Ordenada
     * @param max Màxim módul de la pregunta
     * @post Resposta Qualitativa Ordenada amb resposta no valida i mòdul máxim
     */
    public RespostaQualitativaOrdenada(int max) {
        this.maxMod = max;
        if (maxMod<2) System.out.println("Pregunta ha de tenir 2 o més opcions");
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
        if (resposta==null)throw new NullPointerException("Resposta nula");
        RespostaQualitativaOrdenada r = (RespostaQualitativaOrdenada) resposta;
        if (r.getResposta()==-1 && resp==-1) return 0;
        else if (r.getResposta()==-1 || resp==-1) return 1;
        int punt = r.getResposta();
        return (double) Math.abs(resp - punt) / (maxMod - 1);
    }
    /**
     * @brief Crea una còpia de la resposta
     * @return RespostaQualitativaOrdenada amb el mateix valor
     */
    public RespostaQualitativaOrdenada copia() {
        RespostaQualitativaOrdenada r = new RespostaQualitativaOrdenada(maxMod);
        r.setResposta(resp);
        return r;
    }
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public boolean equals(Resposta r){
        RespostaQualitativaOrdenada r2 = (RespostaQualitativaOrdenada) r;
        return resp==r2.getResposta();
    }
}