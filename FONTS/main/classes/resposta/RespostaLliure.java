package classes.resposta;
/**
 * @class RespostaLliure
 * @brief Resposta Lliure
 *
 * Guarda la informació d'una resposta de tipus lliure.
 *
 * @author Mario Cid
 */

public class RespostaLliure extends Resposta{
    /** Resposta */
    private String resp;
    /**
     * @brief Constructora d'una resposta lliure
     * @post Resposta Lliure amb resposta buida
    */
    public RespostaLliure() {
        this.resp= "";
    }
    /**
     * @brief Cambia el valor de la resposta
     * @param r String amb la resposta
     * @post El valor de la resposta és el del parametre
     */
    public void setResposta(Object r){
        this.resp=(String) r;
    }
    /**
     * @brief Obté el valor de la respsota
     * @return Un string amb el valor de la resposta
     */
    public String getResposta(){
        return resp;
    }
    /**
     * @brief Calcul de la distància amb un altre resposta
     * @param r Resposta del mateix tipus
     * @pre La Resposta R es del mateix tipus i no nula
     * @return Distància normalitzada entre les 2 respostes
     */
    public double distancia(Resposta r){
        if (r==null)throw new NullPointerException("Resposta nula");
        RespostaLliure punt = (RespostaLliure) r;
        String s = punt.getResposta();
        double l=Math.abs(resp.length()-s.length());
        double m=Math.max(resp.length(),s.length());
        if (m==0) return 0;
        if (l==m) l=0;
        else if (resp.isEmpty() || s.isEmpty()) l=0;
        return ((levenshteinDistance(resp, s)-l)/Math.abs(m-l));
    }
    /**
     * @brief Calcul de la distància levenshtein entre 2 strins
     * @param s1 Primera String
     * @param s2 Segona String
     * @return Distància levenshtein entre les 2 strings
     */
    private static int levenshteinDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();

        int[][] Dist = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            Dist[i][0] = i;
        }
        for (int j = 0; j <= n; j++) {
            Dist[0][j] = j;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1))? 0 : 1;
                int del    = Dist[i - 1][j] + 1;     // borrar
                int ins   = Dist[i][j - 1] + 1;     // insertar
                int sub= Dist[i - 1][j - 1] + cost; // sustituir o nada
                Dist[i][j] = Math.min(Math.min(del, ins), sub);
            }
        }
        return Dist[m][n];
    }
    /**
     * @brief Crea una còpia de la resposta
     * @return RespostaLliure amb el mateix valor
     */
    public RespostaLliure copia() {
        RespostaLliure r = new RespostaLliure();
        r.setResposta(resp);
        return r;
    }
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public boolean equals(Resposta r){
        RespostaLliure r2 = (RespostaLliure) r;
        return resp.equals(r2.getResposta());
    }
}