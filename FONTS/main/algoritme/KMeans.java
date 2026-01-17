package algoritme;

import classes.cluster.Cluster;
import classes.pregunta.Pregunta;
import classes.respostaUsuari.RespostaUsuari;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @class KMeans
 * @brief Implementació de K-means amb multi-start per a objectes de tipus
 *        RespostaUsuari.
 *
 *        Agrupa les respostes en k clústers:
 *        1. Inicialitza centroides aleatoris.
 *        2. Assigna cada resposta al centroide més proper.
 *        3. Recalcula els centroides com la resposta mitjana o representativa.
 *        4. Repeteix fins a convergència o fins al màxim d'iteracions.
 *        5. Executa múltiples vegades (multi-start) i retorna la millor solució
 *        per inèrcia.
 *
 * @author Ferran C
 */
public class KMeans implements Algoritmo {

    private static final int MAX_ITERACIONS = 100;
    private final Random random;

    /**
     * @pre Cert.
     * @post Crea una instància de KMeans amb generador aleatori per defecte.
     */
    public KMeans() {
        this.random = new Random();
    }

    /**
     * @param seed llavor per inicialitzar el generador aleatori.
     * @pre Cert.
     * @post Crea una instància de KMeans utilitzant la llavor indicada, garantint
     *       reproduïbilitat en la inicialització dels centroides.
     */
    public KMeans(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Executa l'algorisme k-means amb multi-start sobre un conjunt de respostes.
     * Executa 5 intents amb diferents inicialitzacions aleatòries i retorna
     * el clustering amb menor inèrcia.
     *
     * @param dataset   conjunt de respostes dels usuaris.
     * @param k         nombre de clústers que es volen crear.
     * @param preguntes llista de preguntes associades a les respostes.
     *
     * @pre dataset no és null. preguntes no és null. 0 < k ≤ dataset.size().
     * @post Retorna una llista de k clústers amb les respostes assignades i els
     *       centroides calculats.
     *       Si k és invàlid o dataset és buit, retorna una llista buida.
     *
     * @return llista de clústers resultants amb la millor inèrcia.
     */
    @Override
    public List<Cluster> ejecutar(ArrayList<RespostaUsuari> dataset, int k, ArrayList<Pregunta> preguntes) {
        return ejecutarMillor(dataset, k, preguntes, 15);
    }

    /**
     * Executa K-Means múltiples vegades i retorna la millor solució segons inèrcia.
     *
     * @param dataset    conjunt de respostes dels usuaris.
     * @param k          nombre de clústers desitjat.
     * @param preguntes  llista de preguntes associades.
     * @param numIntents nombre d'execucions a realitzar.
     *
     * @pre dataset no és null. k > 0. numIntents > 0.
     * @post Retorna el clustering amb menor inèrcia de tots els intents.
     *
     * @return millor solució de clustering trobada.
     */
    public List<Cluster> ejecutarMillor(ArrayList<RespostaUsuari> dataset, int k,
            ArrayList<Pregunta> preguntes, int numIntents) {
        int n = dataset.size();
        if (n == 0 || k <= 0 || k > n) {
            System.err.println("KMeans: Paràmetres invàlids!");
            return new ArrayList<>();
        }

        List<Cluster> millorClustering = null;
        double millorInercia = Double.MAX_VALUE;
        long llavorBase = random.nextLong();

        System.out.println("K-Means iniciat. " + numIntents + " intents, k=" + k + ", n=" + n);

        for (int intent = 0; intent < numIntents; intent++) {
            random.setSeed(llavorBase + intent);
            List<Cluster> clusters = executarUnaVegada(dataset, k, preguntes);
            double inercia = calcularInercia(clusters);

            System.out.println(String.format("   Intent %d: Inèrcia = %.2f", intent + 1, inercia));

            if (inercia < millorInercia) {
                millorInercia = inercia;
                millorClustering = clusters;
            }
        }

        System.out.println(String.format("Millor solució: Inèrcia = %.2f", millorInercia));
        return millorClustering;
    }

    /**
     * Executa una única vegada l'algorisme K-Means (lògica original sense
     * modificar).
     *
     * @param dataset   conjunt de respostes dels usuaris.
     * @param k         nombre de clústers.
     * @param preguntes llista de preguntes associades.
     *
     * @pre dataset no és buit. 0 < k ≤ dataset.size().
     * @post Retorna una llista de k clústers amb les respostes assignades i els
     *       centroides calculats.
     *
     * @return llista de clústers resultants d'una execució.
     */
    private List<Cluster> executarUnaVegada(ArrayList<RespostaUsuari> dataset, int k, ArrayList<Pregunta> preguntes) {
        int n = dataset.size();

        ArrayList<RespostaUsuari> centroides = inicialitzarCentroidesAleatoris(dataset, k);

        boolean canvi = true;
        int iteracio = 0;

        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; ++i) {
            clusters.add(new Cluster(i, centroides.get(i), preguntes));
        }

        while (canvi && iteracio < MAX_ITERACIONS) {
            iteracio++;
            canvi = false;

            for (Cluster cluster : clusters)
                cluster.netejarRespostes();

            for (RespostaUsuari resposta : dataset) {
                int millor = trobarClusterMesProper(resposta, centroides);
                clusters.get(millor).afegirRespostaUsuari(resposta);
            }

            for (int i = 0; i < k; ++i) {
                Cluster cluster = clusters.get(i);

                if (cluster.obtenirRespostes().isEmpty()) {
                    RespostaUsuari respostaAleatoria = dataset.get(random.nextInt(dataset.size())).copiaProfunda();
                    cluster.establirCentroide(respostaAleatoria);
                    centroides.set(i, respostaAleatoria);
                    canvi = true;
                    continue;
                }

                RespostaUsuari nouCentroide = cluster.calcularCentroideRespostes();
                if (nouCentroide != null && !cluster.getCentroide().equals(nouCentroide)) {
                    cluster.establirCentroide(nouCentroide);
                    centroides.set(i, nouCentroide);
                    canvi = true;
                }
            }
        }

        return clusters;
    }

    /**
     * Inicialitza k centroides aleatoris escollint respostes del dataset sense
     * repetició.
     *
     * @param dataset conjunt de respostes disponibles.
     * @param k       nombre de centroides a inicialitzar.
     *
     * @pre dataset no és buit. 0 < k ≤ dataset.size().
     * @post Retorna una llista de k respostes seleccionades aleatòriament com a
     *       centroides,
     *       sense duplicats i copiades profundament.
     *
     * @return llista de centroides inicials.
     */
    private ArrayList<RespostaUsuari> inicialitzarCentroidesAleatoris(ArrayList<RespostaUsuari> dataset, int k) {
        ArrayList<RespostaUsuari> centroides = new ArrayList<>();
        ArrayList<Integer> indexosSeleccionats = new ArrayList<>();

        while (centroides.size() < k) {
            int index = random.nextInt(dataset.size());
            if (!indexosSeleccionats.contains(index)) {
                indexosSeleccionats.add(index);
                centroides.add(dataset.get(index).copiaProfunda());
            }
        }
        return centroides;
    }

    /**
     * Troba el clúster (centroide) més proper a una resposta.
     *
     * @param resposta   resposta de l'usuari a avaluar.
     * @param centroides llista de centroides actuals.
     *
     * @pre resposta no és null. centroides no és buit.
     * @post Retorna l'índex del centroide amb distància mínima respecte la
     *       resposta.
     *
     * @return índex del millor clúster.
     */
    private int trobarClusterMesProper(RespostaUsuari resposta, ArrayList<RespostaUsuari> centroides) {
        int millor = 0;
        double dMin = Double.MAX_VALUE;
        for (int i = 0; i < centroides.size(); ++i) {
            double d = resposta.calcularDistancia(centroides.get(i));
            if (d < dMin) {
                dMin = d;
                millor = i;
            }
        }
        return millor;
    }

    /**
     * Calcula la inèrcia total del clustering.
     *
     * La inèrcia és la suma de les distàncies quadràtiques de cada punt
     * al centroide del seu clúster. Valor més baix indica millor clustering.
     *
     * @param clusters llista de clústers a avaluar.
     *
     * @pre clusters no és null.
     * @post Retorna un valor >= 0 que representa la inèrcia total.
     *
     * @return inèrcia total del clustering.
     */
    private double calcularInercia(List<Cluster> clusters) {
        double inercia = 0.0;
        for (Cluster cluster : clusters) {
            RespostaUsuari centroide = cluster.getCentroide();
            if (centroide == null)
                continue;

            for (RespostaUsuari punt : cluster.obtenirRespostes()) {
                double dist = punt.calcularDistancia(centroide);
                inercia += dist * dist;
            }
        }
        return inercia;
    }
}