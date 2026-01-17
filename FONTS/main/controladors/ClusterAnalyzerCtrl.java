package controladors;

import algoritme.Algoritmo;
import classes.cluster.Cluster;
import classes.enquesta.Enquesta;
import classes.persona.Persona;
import classes.pregunta.Pregunta;
import classes.respostaUsuari.RespostaUsuari;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

/**
 * @class ClusterAnalyzerCtrl
 * @brief Controlador principal per a l'anàlisi de clustering d'enquestes
 *        (Singleton).
 *
 *        Gestiona el conjunt de respostes, executa els algoritmes de clustering
 *        i
 *        proporciona accés als resultats.
 * @author Ferran C
 */
public class ClusterAnalyzerCtrl {

    // --- SINGLETON ---
    private static ClusterAnalyzerCtrl instancia = null;

    /**
     * Constructor privat per evitar instanciació externa.
     *
     * @pre Cert.
     * @post Es crea una instància amb dataset i resultatClustering inicialitzats
     *       com a llistes buides.
     */
    private ClusterAnalyzerCtrl() {
        this.dataset = new ArrayList<>();
        this.resultatClustering = new ArrayList<>();
    }

    /**
     * Retorna la instància única del controlador (patró Singleton).
     *
     * @pre Cert.
     * @post Si no existia instància, se'n crea una. En cas contrari, retorna la ja
     *       existent.
     *
     * @return instància única de ClusterAnalyzerCtrl.
     */
    public static ClusterAnalyzerCtrl getInstancia() {
        if (instancia == null) {
            instancia = new ClusterAnalyzerCtrl();
        }
        return instancia;
    }

    /**
     * Assigna una enquesta al controlador i inicialitza el dataset amb les
     * respostes associades.
     *
     * @param enquesta l'enquesta que es vol analitzar.
     *
     * @pre enquesta no és null.
     * @post El dataset queda carregat amb totes les respostes de l'enquesta.
     */
    public void setEnquesta(Enquesta enquesta) {
        this.enquesta = enquesta;
        inicialitzarDataset();
    }

    /**
     * Reinicia l'estat del Singleton, eliminant l'instància actual.
     *
     * @pre Cert.
     * @post La propera crida a getInstancia() crearà una nova instància.
     */
    public static void reiniciar() {
        instancia = null;
    }

    // --- ATRIBUTS ---
    private Enquesta enquesta;
    private ArrayList<RespostaUsuari> dataset;
    private ArrayList<Pregunta> preguntes;
    private List<Cluster> resultatClustering;

    /**
     * Inicialitza el dataset intern amb totes les respostes registrades a
     * l’enquesta.
     *
     * @pre enquesta no és null i conté un mapa de respostes vàlid.
     * @post dataset conté totes les RespostaUsuari de l’enquesta.
     */
    private void inicialitzarDataset() {
        dataset = new ArrayList<>();
        HashMap<Persona, RespostaUsuari> mapaRespostes = enquesta.getMapaRespostes();
        dataset.addAll(mapaRespostes.values());
    }

    /**
     * Executa l'algorisme de clustering proporcionat sobre el dataset intern.
     *
     * @param algoritmo instància de l'algorisme que s'ha d'executar.
     * @param k         nombre de clústers desitjats.
     *
     * @pre algoritmo no és null. dataset està inicialitzat. k > 0 si kmanual, k ==
     *      -1 si colze.
     * @post resultatClustering conté els clústers generats per l'algorisme.
     *
     * @throws NullPointerException si l'algoritme és null.
     */
    public void ejecutarClustering(Algoritmo algoritmo, int k) {
        if (algoritmo == null) {
            throw new NullPointerException("L'algoritme no pot ser null");
        }
        if (k == -1) {
            k = calcularKOptimo();
        }
        ArrayList<Pregunta> preguntes = enquesta.obtenirPreguntes();
        resultatClustering = algoritmo.ejecutar(dataset, k, preguntes);
    }

    /**
     * Accedeix al resultat del clustering.
     *
     * @pre Cert.
     * @post Cap.
     *
     * @return llista de clústers generats.
     */
    public List<Cluster> getResultatClustering() {
        return resultatClustering;
    }

    /**
     * Retorna l'enquesta actual associada al controlador.
     *
     * @pre Cert.
     * @post Cap.
     *
     * @return enquesta utilitzada.
     */
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * Retorna el dataset intern amb totes les respostes d'usuari.
     *
     * @pre Cert.
     * @post Cap.
     *
     * @return llista de respostes carregades.
     */
    public ArrayList<RespostaUsuari> getDataset() {
        return dataset;
    }

    /**
     * Calcula el valor òptim de K utilitzant el Mètode del Colze (Elbow Method).
     *
     * Aquest mètode analitza el dataset actual i determina automàticament
     * el nombre òptim de clústers basant-se en la variància intra-cluster (WCSS).
     * 
     * Algoritme:
     * 1. Executa K-means per a valors de K entre 2 i min(10, dataset.size()-1)
     * 2. Calcula la inèrcia (WCSS) per a cada valor de K
     * 3. Troba el "colze" utilitzant la distància perpendicular màxima
     * a la línia que connecta el primer i últim punt de la corba
     *
     * @pre El dataset ha d'estar inicialitzat amb almenys 2 respostes.
     * @post Retorna un valor de K òptim entre 2 i min(10, dataset.size()-1).
     *
     * @return Valor òptim de K calculat amb el Mètode del Colze.
     *
     * @throws IllegalStateException si el dataset està buit o té menys de 2
     *                               elements.
     */
    public int calcularKOptimo() {
        if (dataset == null || dataset.size() < 2) {
            throw new IllegalStateException("El dataset ha de tenir almenys 2 respostes per calcular K òptim");
        }

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     MÈTODE DEL COLZE ROBUST - ESTRATÈGIA DUAL                ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        // 1. Definir el rang de K a provar
        int kMin = 2;
        int kMax = Math.min(10, dataset.size() - 1);

        if (kMax < 2) {
            return 2;
        }

        // 2. Calcular WCSS i Silhouette per a cada valor de K amb múltiples intents
        ArrayList<Double> wcssValues = new ArrayList<>();
        ArrayList<Double> silhouetteValues = new ArrayList<>();
        ArrayList<Pregunta> preguntes = enquesta.obtenirPreguntes();
        algoritme.KMeans kmeans = new algoritme.KMeans();

        System.out.println(" Executant clustering per a K = " + kMin + " fins a " + kMax + "...\n");

        for (int k = kMin; k <= kMax; k++) {
            // MILLORA 1: Executar múltiples vegades i quedar-se amb el millor WCSS
            double millorWcss = Double.MAX_VALUE;
            List<Cluster> millorClustering = null;

            int numIntents = 5; // 5 intents per estabilitat
            for (int intent = 0; intent < numIntents; intent++) {
                List<Cluster> clusters = kmeans.ejecutarMillor(dataset, k, preguntes, 1);
                double wcss = calcularWCSS(clusters);

                if (wcss < millorWcss) {
                    millorWcss = wcss;
                    millorClustering = clusters;
                }
            }

            wcssValues.add(millorWcss);

            // Calcular Silhouette per aquest K
            resultatClustering = millorClustering; // Temporal per calcular Silhouette
            double silhouette = calcularSilhouetteGlobal();
            silhouetteValues.add(silhouette);

            System.out.printf("  K=%d: WCSS=%.2f, Silhouette=%.4f%n", k, millorWcss, silhouette);
        }

        System.out.println("\n" + "─".repeat(60) + "\n");

        // 3. ESTRATÈGIA DUAL: Elbow + Silhouette
        int kElbow = trobarColzeCurvatura(wcssValues, kMin);
        int kSilhouette = trobarMaximSilhouette(silhouetteValues, kMin);
        double maxSilhouette = silhouetteValues.get(kSilhouette - kMin);

        System.out.println(" ANÀLISI DE RESULTATS:");
        System.out.printf("   • Mètode del Colze (curvatura):  K = %d%n", kElbow);
        System.out.printf("   • Mètode Silhouette (màxim):     K = %d (%.4f)%n", kSilhouette, maxSilhouette);

        // 4. ESTRATÈGIA DE DECISIÓ AVANÇADA
        int kOptimo;

        // Calcular caiguda de Silhouette (K=2 vs K=3)
        double silK2 = silhouetteValues.get(0); // K=2
        double silK3 = silhouetteValues.size() > 1 ? silhouetteValues.get(1) : 0.0; // K=3
        double caigudaSilhouette = silK2 - silK3;
        double percentatgeCaiguda = silK2 > 0 ? (caigudaSilhouette / silK2) * 100 : 0;

        // Detectar si K=2 domina clarament (silhouette >> resta)
        boolean k2Domina = (kSilhouette == 2) && (silK2 > 0.5) && (caigudaSilhouette > 0.15);

        System.out.println("\n ANÀLISI DE SILHOUETTE:");
        System.out.printf("   • Silhouette(K=2): %.4f%n", silK2);
        if (silhouetteValues.size() > 1) {
            System.out.printf("   • Silhouette(K=3): %.4f%n", silK3);
            System.out.printf("   • Caiguda: %.4f (%.1f%%)%n", caigudaSilhouette, percentatgeCaiguda);
        }

        // Cas 1: K=2 domina clarament (silhouette(k=2) >> resta)
        if (k2Domina) {
            kOptimo = 2;
            System.out.println("\n✓ DECISIÓ: Dataset binari detectat");
            System.out.println("   Raó: Silhouette(K=2) >> resta (caiguda significativa)");
        }
        // Cas 2: Silhouette cau poc → permetre més K
        else if (kSilhouette == 2 && silK2 > 0.5 && percentatgeCaiguda < 10) {
            // Si la caiguda és petita (<10%), considerar K més alt
            kOptimo = kElbow; // Prioritzar Elbow si suggereix més clusters
            System.out.println("\n DECISIÓ: Silhouette cau poc → Permetre K més alt");
            System.out.printf("   Raó: Caiguda només %.1f%% (< 10%%), K_elbow=%d%n", percentatgeCaiguda, kElbow);
        }
        // Cas 3: Acord entre mètodes (diferència ≤ 1)
        else if (Math.abs(kElbow - kSilhouette) <= 1) {
            kOptimo = Math.min(kElbow, kSilhouette);
            System.out.println("\n DECISIÓ: Acord entre mètodes → K=" + kOptimo);
        }
        // Cas 4: Desacord → prioritzar Elbow
        else {
            kOptimo = kElbow;
            System.out.println("\n DECISIÓ: Desacord entre mètodes → Prioritzant Elbow (K=" + kOptimo + ")");
        }

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.printf("║  K ÒPTIM FINAL: %d                                           ║%n", kOptimo);
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        return kOptimo;
    }

    /**
     * Calcula el WCSS (Within-Cluster Sum of Squares) per a un conjunt de clústers.
     * 
     * El WCSS és la suma de les distàncies al quadrat de cada punt al centroide
     * del seu clúster. Valors més baixos indiquen millor compacitat dels clústers.
     *
     * @param clusters Llista de clústers a avaluar.
     *
     * @pre clusters no és null.
     * @post Retorna un valor >= 0 que representa la inèrcia total.
     *
     * @return WCSS total del clustering.
     */
    private double calcularWCSS(List<Cluster> clusters) {
        double wcss = 0.0;

        for (Cluster cluster : clusters) {
            RespostaUsuari centroide = cluster.getCentroide();
            ArrayList<RespostaUsuari> punts = cluster.obtenirRespostes();

            for (RespostaUsuari punt : punts) {
                double distancia = punt.calcularDistancia(centroide);
                wcss += distancia * distancia; // Distància al quadrat
            }
        }

        return wcss;
    }

    /**
     * Troba el punt de "colze" utilitzant el mètode de màxima curvatura
     * (distància perpendicular).
     * 
     * Aquest mètode és més robust que la segona derivada perquè:
     * - Considera la geometria global de la corba
     * - Menys sensible al ruido en punts individuals
     * - Funciona bé amb corbes suaus
     *
     * @param wcssValues Llista de valors WCSS normalitzats.
     * @param kMin       Valor mínim de K utilitzat.
     *
     * @pre wcssValues té almenys 3 elements.
     * @post Retorna el K amb màxima curvatura.
     *
     * @return Valor òptim de K segons curvatura.
     */
    private int trobarColzeCurvatura(ArrayList<Double> wcssValues, int kMin) {
        int n = wcssValues.size();

        if (n <= 2) {
            return kMin;
        }

        // Normalitzar valors WCSS
        double minWcss = wcssValues.stream().min(Double::compare).orElse(0.0);
        double maxWcss = wcssValues.stream().max(Double::compare).orElse(1.0);
        double range = maxWcss - minWcss;

        ArrayList<Double> normalized = new ArrayList<>();
        for (double wcss : wcssValues) {
            normalized.add((wcss - minWcss) / (range > 0 ? range : 1.0));
        }

        // Coordenades del primer i últim punt
        double x1 = 0;
        double y1 = normalized.get(0);
        double x2 = n - 1;
        double y2 = normalized.get(n - 1);

        // Calcular distància perpendicular per a cada punt
        double maxDistancia = -1;
        int indexColze = 0;

        for (int i = 1; i < n - 1; i++) {
            double x0 = i;
            double y0 = normalized.get(i);

            // Distància perpendicular punt-línia
            double numerador = Math.abs((y2 - y1) * x0 - (x2 - x1) * y0 + x2 * y1 - y2 * x1);
            double denominador = Math.sqrt((y2 - y1) * (y2 - y1) + (x2 - x1) * (x2 - x1));
            double distancia = numerador / denominador;

            if (distancia > maxDistancia) {
                maxDistancia = distancia;
                indexColze = i;
            }
        }

        return kMin + indexColze;
    }

    /**
     * Troba el valor de K que maximitza el Silhouette Index.
     * 
     * El Silhouette Index mesura la qualitat del clustering:
     * - Valors propers a 1: clusters ben definits
     * - Valors propers a 0: clusters solapats
     * - Valors negatius: punts mal assignats
     *
     * @param silhouetteValues Llista de valors Silhouette per a cada K.
     * @param kMin             Valor mínim de K utilitzat.
     *
     * @pre silhouetteValues té almenys 1 element.
     * @post Retorna el K amb màxim Silhouette.
     *
     * @return Valor de K amb millor Silhouette Index.
     */
    private int trobarMaximSilhouette(ArrayList<Double> silhouetteValues, int kMin) {
        double maxSilhouette = Double.NEGATIVE_INFINITY;
        int indexMax = 0;

        for (int i = 0; i < silhouetteValues.size(); i++) {
            if (silhouetteValues.get(i) > maxSilhouette) {
                maxSilhouette = silhouetteValues.get(i);
                indexMax = i;
            }
        }

        return kMin + indexMax;
    }

    /**
     * Troba el punt de "colze" en la corba WCSS vs K utilitzant la segona
     * derivada discreta.
     * 
     * Aquest mètode calcula la segona derivada (acceleració del canvi) de la
     * corba WCSS.
     * El punt amb la màxima segona derivada indica on la millora es ralentitza
     * més bruscament,
     * que és el "colze" òptim.
     * 
     * Aquest mètode és més robust que la distància perpendicular perquè:
     * 1. No depèn de la geometria de la línia
     * 2. Detecta canvis locals en la taxa de millora
     * 3. És menys sensible a outliers
     *
     * @param wcssValues Llista de valors WCSS per a cada K.
     * @param kMin       Valor mínim de K utilitzat.
     *
     * @pre wcssValues té almenys 3 elements. kMin >= 2.
     * @post Retorna un índex vàlid dins del rang [kMin, kMin +
     *       wcssValues.size()-1].
     *
     * @return Valor òptim de K (el punt del colze).
     */
    private int trobarColze(ArrayList<Double> wcssValues, int kMin) {
        int n = wcssValues.size();

        // Si només tenim 2 o 3 punts, retornem el primer valor de K
        if (n <= 2) {
            return kMin;
        }

        // Normalitzar els valors WCSS per evitar problemes d'escala
        double minWcss = wcssValues.stream().min(Double::compare).orElse(0.0);
        double maxWcss = wcssValues.stream().max(Double::compare).orElse(1.0);
        double range = maxWcss - minWcss;

        ArrayList<Double> normalizedWcss = new ArrayList<>();
        for (double wcss : wcssValues) {
            normalizedWcss.add((wcss - minWcss) / (range > 0 ? range : 1.0));
        }

        // Calcular la primera derivada (taxa de canvi)
        ArrayList<Double> firstDerivative = new ArrayList<>();
        for (int i = 0; i < n - 1; i++) {
            double slope = normalizedWcss.get(i + 1) - normalizedWcss.get(i);
            firstDerivative.add(slope);
        }

        // Calcular la segona derivada (acceleració del canvi)
        ArrayList<Double> secondDerivative = new ArrayList<>();
        for (int i = 0; i < firstDerivative.size() - 1; i++) {
            double acceleration = firstDerivative.get(i + 1) - firstDerivative.get(i);
            secondDerivative.add(acceleration);
        }

        // Trobar el punt amb la màxima segona derivada (màxim canvi en la millora)
        // Això indica on la corba "gira" més bruscament
        double maxSecondDerivative = Double.NEGATIVE_INFINITY;
        int elbowIndex = 0;

        for (int i = 0; i < secondDerivative.size(); i++) {
            if (secondDerivative.get(i) > maxSecondDerivative) {
                maxSecondDerivative = secondDerivative.get(i);
                elbowIndex = i + 1; // +1 perquè la segona derivada està desplaçada
            }
        }

        // Validació: assegurar que l'índex és vàlid
        if (elbowIndex >= n) {
            elbowIndex = n - 1;
        }

        // DEBUG: Imprimir els valors per analitzar
        System.out.println("\n=== MÈTODE DEL COLZE - DEBUG ===");
        System.out.println("Valors WCSS:");
        for (int i = 0; i < n; i++) {
            System.out.printf("  K=%d: WCSS=%.2f (norm=%.4f)%n",
                    kMin + i, wcssValues.get(i), normalizedWcss.get(i));
        }
        System.out.println("\nSegona derivada:");
        for (int i = 0; i < secondDerivative.size(); i++) {
            System.out.printf("  K=%d: d²=%.4f%s%n",
                    kMin + i + 1, secondDerivative.get(i),
                    (i + 1 == elbowIndex) ? " ← COLZE" : "");
        }
        System.out.printf("\nK òptim seleccionat: %d%n", kMin + elbowIndex);
        System.out.println("================================\n");

        // Retornar el valor de K corresponent a l'índex del colze
        return kMin + elbowIndex;
    }

    /**
     * Genera un resum textual dels clústers obtinguts, incloent:
     * - Número de clústers
     * - Membres de cada clúster (fins a 10 identificadors)
     * - Mostra del centroide de cada clúster
     *
     * @pre resultatClustering no és null (pot estar buit).
     * @post Retorna una cadena sempre (text de resum o missatge d'avís).
     *
     * @return cadena amb la informació dels perfils agrupats.
     */
    public String consultarPerfilsAgrupats() {
        if (resultatClustering.isEmpty()) {
            return "No s'ha executat cap clustering encara.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== RESULTATS DEL CLUSTERING ===\n");
        sb.append("Nombre de clústers: ").append(resultatClustering.size()).append("\n\n");

        for (Cluster cluster : resultatClustering) {
            sb.append("┌─────────────────────────────────────────┐\n");
            sb.append(String.format("│ CLÚSTER %d (%d individus)%s│\n",
                    cluster.getId(),
                    cluster.obtenirRespostes().size(),
                    " ".repeat(Math.max(0, 18 - String.valueOf(cluster.obtenirRespostes().size()).length()
                            - String.valueOf(cluster.getId()).length()))));
            sb.append("└─────────────────────────────────────────┘\n");

            // Membres del cluster
            ArrayList<RespostaUsuari> punts = cluster.obtenirRespostes();
            if (punts.isEmpty()) {
                sb.append("  [Cluster buit]\n");
            } else {
                sb.append("  Membres: ");
                for (int i = 0; i < punts.size(); i++) {
                    sb.append(punts.get(i).getUsuari().getNom());
                    if (i < punts.size() - 1)
                        sb.append(", ");
                }
                sb.append("\n");
            }

            // Centroide del cluster
            sb.append("\n  Centroide: ");
            RespostaUsuari centroide = cluster.getCentroide();
            if (centroide != null && centroide.size() > 0) {
                sb.append("[");
                for (int i = 0; i < centroide.size(); i++) {
                    Object valor = centroide.get(i).getResposta();
                    sb.append(valor != null ? valor : "null");
                    if (i < centroide.size() - 1)
                        sb.append(", ");
                }
                sb.append("]");
            } else {
                sb.append("[sense centroide]");
            }
            sb.append("\n\n");
        }
        /*
         * double sil=silhouette();
         * sb.append("\n\n");
         * sb.append("Silhouette index: " + sil);
         * sb.append("\n\n");
         */
        // SILHOUETTE CORREGIT
        double sil = calcularSilhouetteGlobal();
        sb.append("Silhouette Index: ").append(String.format("%.4f", sil));
        sb.append("\n");

        // Interpretació
        if (sil > 0.7)
            sb.append("→ Clusters molt ben definits (excel·lent)");
        else if (sil > 0.5)
            sb.append("→ Clusters ben definits (bo)");
        else if (sil > 0.25)
            sb.append("→ Clusters amb separació moderada (acceptable)");
        else if (sil > 0)
            sb.append("→ Clusters feblement definits (pobre)");
        else
            sb.append("→ Possible clustering erroni (negatiu!)");
        sb.append("\n");
        return sb.toString();
    }

    /* posible millora de silhoutte */

    private double calcularSilhouetteGlobal() {
        if (resultatClustering.isEmpty() || dataset.isEmpty()) {
            return 0.0;
        }

        double sumSilhouette = 0.0;
        int count = 0;

        for (RespostaUsuari punt : dataset) {
            Double si = calcularSilhouettePunt(punt);
            if (si != null) { // Només punts assignats a clusters
                // VALIDACIÓ CRÍTICA
                if (si < -1.0 || si > 1.0) {
                    throw new IllegalStateException(
                            String.format("SILHOUETTE INVÀLID: %.4f per a punt %s. a=%.4f, b=%.4f",
                                    si, punt.getUsuari().getNom(),
                                    calcularCohesio(punt), calcularSeparacio(punt)));
                }
                sumSilhouette += si;
                count++;
            }
        }

        return count > 0 ? sumSilhouette / count : 0.0;
    }

    /**
     * Calcula Silhouette per a un punt individual.
     *
     * @return Silhouette del punt o null si no pertany a cap cluster.
     */
    private Double calcularSilhouettePunt(RespostaUsuari punt) {
        Double a = calcularCohesio(punt);
        Double b = calcularSeparacio(punt);

        if (a == null || b == null)
            return null;

        // Cas especial: punt sol en cluster
        if (a == 0.0 && b == 0.0)
            return 0.0;

        return (b - a) / Math.max(a, b);
    }

    /**
     * Calcula cohesió: distància mitjana als altres punts DEL MATEIX cluster.
     *
     * @return Cohesió o null si el punt no està a cap cluster.
     */
    private Double calcularCohesio(RespostaUsuari punt) {
        Cluster clusterPunt = trobarClusterDePunt(punt);
        if (clusterPunt == null)
            return null;

        List<RespostaUsuari> membres = clusterPunt.obtenirRespostes();
        int n = membres.size();

        if (n <= 1)
            return 0.0; // Sol en cluster → cohesió 0

        double suma = 0.0;
        for (RespostaUsuari altre : membres) {
            if (altre != punt) { // No comparar amb un mateix
                suma += punt.calcularDistancia(altre);
            }
        }

        return suma / (n - 1);
    }

    /**
     * Calcula separació: distància mitjana AL CLUSTER MÉS PROPER diferent.
     *
     * @return Separació o null si només hi ha 1 cluster.
     */
    private Double calcularSeparacio(RespostaUsuari punt) {
        if (resultatClustering.size() <= 1)
            return null;

        Cluster clusterPunt = trobarClusterDePunt(punt);
        if (clusterPunt == null)
            return null;

        double distanciaMinima = Double.MAX_VALUE;

        for (Cluster altreCluster : resultatClustering) {
            if (altreCluster == clusterPunt)
                continue; // Saltar cluster propi

            // VERSIÓ EXACTA: distància mitjana a TOTS els punts de l'altre cluster
            double sumaDistancies = 0.0;
            List<RespostaUsuari> membresAltre = altreCluster.obtenirRespostes();

            if (membresAltre.isEmpty())
                continue; // Cluster buit

            for (RespostaUsuari puntAltre : membresAltre) {
                sumaDistancies += punt.calcularDistancia(puntAltre);
            }

            double distanciaMitjana = sumaDistancies / membresAltre.size();
            distanciaMinima = Math.min(distanciaMinima, distanciaMitjana);
        }

        return distanciaMinima;
    }

    /**
     * Troba a quin cluster pertany un punt.
     *
     * @return Cluster que conté el punt o null si no el troba.
     */
    private Cluster trobarClusterDePunt(RespostaUsuari punt) {
        for (Cluster cluster : resultatClustering) {
            if (cluster.obtenirRespostes().contains(punt)) {
                return cluster;
            }
        }
        return null; // No hauria de passar mai si el clustering és coherent
    }

    /**
     * Retorna el Silhouette Index global del clustering actual.
     *
     * @pre resultatClustering no és null.
     * @post Cap.
     *
     * @return Valor del Silhouette Index (entre -1 i 1).
     */
    public double obtenirSilhouetteIndex() {
        return calcularSilhouetteGlobal();
    }

    /**
     * Retorna la interpretació textual del Silhouette Index.
     *
     * @param silhouette Valor del Silhouette Index.
     *
     * @pre silhouette és un valor vàlid (entre -1 i 1).
     * @post Cap.
     *
     * @return Text descriptiu de la qualitat del clustering.
     */
    public String interpretarSilhouette(double silhouette) {
        if (silhouette > 0.7)
            return "Excel·lent";
        else if (silhouette > 0.5)
            return "Bo";
        else if (silhouette > 0.25)
            return "Moderat";
        else if (silhouette > 0)
            return "Acceptable";
        else
            return "Erroni";
    }

}
