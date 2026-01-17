package classes.resposta;

import java.util.ArrayList;
/**
 * @class RespostaMultipleChoice
 * @brief Resposta Multiple Choice
 *
 * Guarda la informació d'una resposta de tipus Multiple Choice.
 *
 * @author Mario Cid
 */
public class RespostaMultipleChoice extends Resposta{
    /** Resposta */
    private ArrayList<Integer> resp;
    /** Màxim modul */
    int maxMod;
    /**
     * @brief Constructora d'una resposta Multiple Choice
     * @param max Màxim módul de la pregunta
     * @post Resposta Multiple Choice amb resposta buida i mòdul máxim
     */
    public RespostaMultipleChoice(int max) {
        this.maxMod=max;
        this.resp = new ArrayList<Integer>();
    }
    /**
     * @brief Cambia el valor de la resposta
     * @param r ArrayList<Integer> amb la resposta
     * @post El valor de la resposta és el del parametre
     */
    public void setResposta(Object r){
        this.resp=(ArrayList<Integer>) r;
    }
    /**
     * @brief Obté el valor de la respsota
     * @return Un ArrayList<Integer> amb el valor de la resposta
     */
    public ArrayList<Integer> getResposta(){
        return resp;
    }
    /**
     * @brief Afegeix una tria a la resposta
     * @post La resposta té una nova opció triada, si ja la tenia es manté igual
     */
    public void afegirResposta(Object r) {
        if (!resp.contains((Integer)r)) this.resp.add((int)r);
        if ((int)r>=maxMod) System.out.println("Resposta no valida per la pregunta");
    }
    /**
     * @brief Calcul de la distància amb una altra resposta
     * @param r Resposta del mateix tipus
     * @pre La Resposta R és del mateix tipus i no nula
     * @return Distància normalitzada entre les 2 respostes
     */
    public double distancia(Resposta r){
        if (r==null)throw new NullPointerException("Resposta nula");
        RespostaMultipleChoice p = (RespostaMultipleChoice) r;
        ArrayList<Integer> punt = p.getResposta();
        if(resp.size()==0 && p.getResposta().size()==0) return 0;
        int c=0;
        int n1 = resp.size();
        int n2 = punt.size();
        for(int i=0; i<n1;++i){
            for(int j=0;j<n2;++j){
                if(resp.get(i)==punt.get(j)) ++c;
            }
        }
        int u=resp.size()+punt.size()-c;
        return 1.0-((double)c/(double)u);
    }
    /**
     * @brief Crea una còpia de la resposta
     * @return RespostaMultipleChoice amb el mateix valor
     */
    public RespostaMultipleChoice copia() {
        RespostaMultipleChoice r = new RespostaMultipleChoice(maxMod);
        r.setResposta(new ArrayList<>(resp));
        return r;
    }
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public boolean equals(Resposta r){
        RespostaMultipleChoice r2 = (RespostaMultipleChoice) r;
        return resp.equals(r2.getResposta());
    }
}