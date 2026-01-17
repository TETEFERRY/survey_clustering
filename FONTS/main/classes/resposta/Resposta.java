package classes.resposta;
/**
 * @brief Classe abstracta que representa una resposta genèrica.
 *
 * Totes les respostes específiques (numèriques, lliures, qualitatives, etc.)
 * hereten d’aquesta classe i han d’implementar els seus mètodes abstractes.
 */
public abstract class Resposta {

    public Resposta(){
    }
    /**
     * @brief Cambia el valor de la resposta.
     * @param resposta valor que tindrá la resposta
     * @post El valor de la resposta cambia.
     */
    public abstract void setResposta(Object resposta);

    /**
     * @brief Retorna el contingut de la resposta.
     * @return Objecte que representa la resposta concreta.
     */
    public abstract Object getResposta();
    /**
     * @brief Calcula la distància entre la resposta i un altre del mateix tipus.
     * @return Distància entre les 2 respostes.
     */
    public abstract double distancia(Resposta r);
    /**
     * @brief Retorna una resposta amb el mateix valor.
     * @return Resposta amb el mateix valor.
     */
    public abstract Resposta copia();
    /**
     * @brief Comproba si 2 respostes són iguals
     * @param r Resposta del mateix tipus
     * @return True si tenen el mateix valor, false si no.
     */
    public abstract boolean equals(Resposta r);
}
