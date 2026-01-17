package algoritme;

import classes.cluster.Cluster;
import classes.pregunta.Pregunta;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.List;

/**
 * @interface Algoritmo
 * @brief Contracte per a algoritmes de clustering.
 *
 * Defineix el mètode principal per executar clustering sobre un dataset vectorial.
 * Cada implementació (KMeans, KMeansPlusPlus, KMedoids) proporciona la seva pròpia estratègia
 * d'agrupament, però totes retornen una llista de clústers amb els punts assignats.
 *
 * @author Ferran C
 */
public interface Algoritmo {

    /**
     * @brief Executa l'algorisme de clustering sobre el dataset.
     *
     * Aquest mètode rep un conjunt de punts (respostes vectoritzades), el nombre de clústers
     * desitjat i els tipus de preguntes per calcular distàncies heterogènies. Retorna els
     * clústers resultants amb els punts assignats a cadascun.
     *
     * @param dataset Representació vectorial de les respostes. Cada ArrayList<Object> és un punt
     *                amb N components corresponents a les N preguntes de l'enquesta.
     * @param k Nombre de clústers desitjat (k > 0).
     *
     * @pre dataset no buit, k > 0, k <= dataset.size(), vt_preg.size() == dataset.get(0).size()
     * @post Retorna exactament k clústers (o menys si algun queda buit durant l'execució).
     *       Cada punt del dataset està assignat a exactament un clúster.
     *
     * @return Llista de clústers resultants. Cada Cluster conté:
     *         - Un centroide (ArrayList<Double>)
     *         - Les respostes assignades (però aquest mètode treballa amb vectors, no amb Resposta)
     *         - Per tant, el controlador haurà de mapear els punts a Resposta després.
     */
    List<Cluster> ejecutar(ArrayList<RespostaUsuari> dataset, int k, ArrayList<Pregunta> preguntes);
}
