package algoritme;

import classes.cluster.Cluster;
import classes.pregunta.Pregunta;
import classes.respostaUsuari.RespostaUsuari;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @class KMeansPlusPlus
 * @brief Implementació de K-means++ millorat amb multi-start i gestió
 *        intel·ligent.
 * @author Ferran C
 */
public class KMeansPlusPlus implements Algoritmo {

    private static final int MAX_ITERACIONS = 100;
    private final Random random;

    public KMeansPlusPlus() {
        this.random = new Random();
    }

    public KMeansPlusPlus(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public List<Cluster> ejecutar(ArrayList<RespostaUsuari> dataset, int k, ArrayList<Pregunta> preguntes) {
        return ejecutarMillor(dataset, k, preguntes, 5);
    }

    /**
     * Executa K-Means++ múltiples vegades i retorna la millor solució (per
     * inèrcia).
     */
    public List<Cluster> ejecutarMillor(ArrayList<RespostaUsuari> dataset, int k,
            ArrayList<Pregunta> preguntes, int numIntents) {
        int n = dataset.size();
        if (n == 0 || k <= 0 || k > n) {
            System.err.println("KMeans++: Paràmetres invàlids!");
            return new ArrayList<>();
        }

        List<Cluster> millorClustering = null;
        double millorInercia = Double.MAX_VALUE;
        long llavorBase = random.nextLong();

        System.out.println("K-Means++ iniciat. " + numIntents + " intents, k=" + k + ", n=" + n);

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
     * Executa una única vegada K-Means++ (lògica original millorada).
     */
    private List<Cluster> executarUnaVegada(ArrayList<RespostaUsuari> dataset, int k, ArrayList<Pregunta> preguntes) {
        ArrayList<RespostaUsuari> centroides = inicialitzarCentroidesPlusPlus(dataset, k);
        List<Cluster> clusters = inicialitzarClusters(centroides, preguntes);

        boolean canvi = true;
        int iteracio = 0;
        double inerciaAnterior = Double.MAX_VALUE;

        while (canvi && iteracio < MAX_ITERACIONS) {
            iteracio++;
            canvi = false;
            // Assignació de punts als clústers
            for (Cluster cluster : clusters)
                cluster.netejarRespostes();

            for (RespostaUsuari resposta : dataset) {
                int millor = trobarClusterMesProper(resposta, centroides);
                clusters.get(millor).afegirRespostaUsuari(resposta);
            }
            // Actualització de centroides
            for (int i = 0; i < k; i++) {
                Cluster cluster = clusters.get(i);

                if (cluster.obtenirRespostes().isEmpty()) {
                    RespostaUsuari nouCentroide = trobarPuntMesLlunyaDelClusterMesGran(clusters);
                    if (nouCentroide != null) {
                        cluster.establirCentroide(nouCentroide);
                        centroides.set(i, nouCentroide);
                        canvi = true;
                        System.out.println("Cluster " + i + " buit! Reassignat.");
                    }
                    continue;
                }

                RespostaUsuari nouCentroide = cluster.calcularCentroideRespostes();
                if (nouCentroide != null && !cluster.getCentroide().equals(nouCentroide)) {
                    cluster.establirCentroide(nouCentroide);
                    centroides.set(i, nouCentroide);
                    canvi = true;
                }
            }

            double inerciaActual = calcularInercia(clusters);
            double canviPercentual = Math.abs(inerciaActual - inerciaAnterior) / inerciaAnterior;

            if (canviPercentual < 0.001) {
                System.out.println("   Convergència per inèrcia a iteració " + iteracio);
                break;
            }
            inerciaAnterior = inerciaActual;
        }
        System.out.println("   Iteracions: " + iteracio + ", Inèrcia final: " + String.format("%.2f", inerciaAnterior));
        return clusters;
    }

    private ArrayList<RespostaUsuari> inicialitzarCentroidesPlusPlus(ArrayList<RespostaUsuari> dataset, int k) {
        ArrayList<RespostaUsuari> centroides = new ArrayList<>();
        int n = dataset.size();

        RespostaUsuari primer = dataset.get(random.nextInt(n)).copiaProfunda();
        centroides.add(primer);

        for (int i = 1; i < k; i++) {
            double[] distQuadrat = new double[n];
            double sumaDist = 0.0;

            for (int j = 0; j < n; j++) {
                RespostaUsuari r = dataset.get(j);
                double dMin = calcularDistanciaMinimaCentroides(r, centroides);
                distQuadrat[j] = dMin * dMin;
                sumaDist += distQuadrat[j];
            }

            int index = seleccionarPuntProbabilistic(distQuadrat, sumaDist);
            centroides.add(dataset.get(index).copiaProfunda());
        }

        return centroides;
    }

    // Mètodes auxiliars
    private List<Cluster> inicialitzarClusters(ArrayList<RespostaUsuari> centroides, ArrayList<Pregunta> preguntes) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < centroides.size(); i++) {
            clusters.add(new Cluster(i, centroides.get(i), preguntes));
        }
        return clusters;
    }

    /**
    
     */
    private double calcularDistanciaMinimaCentroides(RespostaUsuari resposta, ArrayList<RespostaUsuari> centroides) {
        double dMin = Double.MAX_VALUE;
        for (RespostaUsuari c : centroides) {
            double d = resposta.calcularDistancia(c);
            if (d < dMin)
                dMin = d;
        }
        return dMin;
    }

    private int seleccionarPuntProbabilistic(double[] distQuadrat, double sumaDist) {
        // Cas límit: si tots els punts són idèntics als centroides
        if (sumaDist < 1e-10) {
            return random.nextInt(distQuadrat.length);
        }

        // Normalitzar probabilitats (més estable numèricament)
        double[] probs = new double[distQuadrat.length];
        for (int i = 0; i < distQuadrat.length; i++) {
            probs[i] = distQuadrat[i] / sumaDist;
        }

        // Selecció amb distribució acumulativa
        double valorAleatori = random.nextDouble();
        double acumulat = 0.0;

        for (int i = 0; i < probs.length; i++) {
            acumulat += probs[i];
            if (valorAleatori <= acumulat) {
                return i;
            }
        }

        // Fallback (arrodoniment numèric)
        return distQuadrat.length - 1;
    }

    private int trobarClusterMesProper(RespostaUsuari resposta, ArrayList<RespostaUsuari> centroides) {
        int millor = 0;
        double dMin = Double.MAX_VALUE;
        for (int i = 0; i < centroides.size(); i++) {
            double d = resposta.calcularDistancia(centroides.get(i));
            if (d < dMin) {
                dMin = d;
                millor = i;
            }
        }
        return millor;
    }

    // NOUS MÈTODES PER MILLORAR LA QUALITAT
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

    private RespostaUsuari trobarPuntMesLlunyaDelClusterMesGran(List<Cluster> clusters) {
        Cluster gran = null;
        int maxSize = -1;
        for (Cluster c : clusters) {
            int size = c.obtenirRespostes().size();
            if (size > maxSize) {
                maxSize = size;
                gran = c;
            }
        }

        if (gran == null || gran.obtenirRespostes().isEmpty())
            return null;

        RespostaUsuari centroide = gran.getCentroide();
        RespostaUsuari llunya = null;
        double maxDist = -1.0;

        for (RespostaUsuari p : gran.obtenirRespostes()) {
            double d = p.calcularDistancia(centroide);
            if (d > maxDist) {
                maxDist = d;
                llunya = p;
            }
        }

        return llunya != null ? llunya.copiaProfunda() : null;
    }
}