package classes.persistencia;

import controladors.ControladorPersistencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * @class Persistencia
 * @brief Persistencia (Singleton)
 *
 *        Guarda o llegeix de memoria els fixers que contenen les dades que utilitza el programa.
 *
 * @author Mario Cid
 */

public class Persistencia {
    /**
     * Instància única per al singleton
     */
    private static Persistencia p = null;
    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private Persistencia() {
    }
    /**
     * @return La instància de la classe Persistencia
     * @brief Obté l'única instància de la classe Persistencia
     */
    public static Persistencia getInstance() {
        if (p == null) {
            p = new Persistencia();
        }
        return p;
    }
    /**
     * @param id Nom de l'enquesta a importar.
     * @brief retorna en forma de string l'enquesta guardada en exportades.
     * @pre Existeix enquesta amb nom id
     * @post String conté el mateix que el arxiu.
     */
    public String importarEnquesta(String id) {
        StringBuilder enquesta = new StringBuilder();
        try (BufferedReader br = Files.newBufferedReader(Path.of("EXE/DATA/exportades/enquestes/" + id + ".csv"))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                enquesta.append(linea);
                enquesta.append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al importar l'enquesta: "+ ex.getMessage());
        }
        return enquesta.toString();
    }
    /**
     * @param id Nom de l'enquesta a importar les respostes.
     * @brief retorna en forma de string les respostes a l'enquesta guardades en exportades.
     * @pre Existeix enquesta amb nom id
     * @post String conté el mateix que el arxiu.
     */
    public String importarRespostes(String id) {
        StringBuilder enquesta = new StringBuilder();
        try (BufferedReader br = Files
                .newBufferedReader(Path.of("EXE/DATA/exportades/respostes/" + id + "_respostes.csv"))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                enquesta.append(linea);
                enquesta.append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al importar respostes: "+ ex.getMessage());
        }
        return enquesta.toString();
    }
    /**
     * @brief retorna una string amb els usuaris registrats.
     * @pre Existeix arxius de usuaris
     * @post la String retornada conté el mateix que el arxiu.
     */
    public String importarUsers() {
        StringBuilder usuaris = new StringBuilder();
        try (BufferedReader br = Files.newBufferedReader(Path.of("EXE/DATA/usuaris.csv"))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                usuaris.append(linea);
                usuaris.append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al importar usuaris: "+ ex.getMessage());
        }
        return usuaris.toString();
    }
    /**
     * @param id Nom de l'enquesta a exportar.
     * @param enquesta Contingut a exportar.
     * @brief guarda l'enquesta en forma de string.
     * @post L'arxiu de nom id.csv en exportades té la enquesta en forma de String.
     */
    public void exportarEnquesta(String id, String enquesta) {
        try {
            FileWriter myWriter = new FileWriter("EXE/DATA/exportades/enquestes/" + id + ".csv");
            myWriter.write(enquesta);
            myWriter.close();
            File resp = new File("EXE/DATA/exportades/respostes/" + id + "_respostes.csv");
            resp.createNewFile();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al exportar l'enquesta: "+ ex.getMessage());
        }
    }
    /**
     * @param id Nom de les respostes a exportar.
     * @param enquesta Contingut a exportar.
     * @brief guarda les respostes en forma de string.
     * @post L'arxiu de nom id_respostes.csv en exportades té les respostes en forma de String.
     */
    public void exportarRespostes(String id, String resposta) {
        try {
            FileWriter myWriter = new FileWriter("EXE/DATA/exportades/respostes/" + id + "_respostes.csv");
            myWriter.write(resposta);
            myWriter.close();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al exportar respostes: "+ ex.getMessage());
        }
    }
    /**
     * @param id Nom de l'enquesta a llegir.
     * @param user usuari que té la enquesta.
     * @brief retorna una String amb el contingut de l'enquesta guardada id a la carpeta del usuari user.
     * @post La Sting retornada té el contingut del arxiu.
     */
    public String loadEnquesta(String id, String user) {
        StringBuilder enquesta = new StringBuilder();
        try (BufferedReader br = Files.newBufferedReader(Path.of("EXE/DATA/" + user + "/" + id + ".csv"))) {

            String linea;
            while ((linea = br.readLine()) != null) {
                enquesta.append(linea);
                enquesta.append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al carregar l'enquesta: "+ ex.getMessage());
        }
        return enquesta.toString();
    }
    /**
     * @param file Llista de usuaris a guardar.
     * @brief guarda la string rebuda per parametre al arxiu de usuaris registrats.
     */
    public void guardarUsuaris(String file) {
        try {
            FileWriter myWriter = new FileWriter("EXE/DATA/usuaris.csv");
            myWriter.write(file);
            myWriter.close();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al guardar usuaris: "+ ex.getMessage());
        }
    }
    /**
     * @param file Nom de l'enquesta a guardar.
     * @brief guarda en String el contingut de l'enquesta id a la carpeta del usuari user.
     */
    public void guardarComoEnquesta(String user, String id, String enquesta) {
        try {
            FileWriter myWriter = new FileWriter("EXE/DATA/" + user + "/" + id + ".csv");
            myWriter.write(enquesta);
            myWriter.close();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al guardar enquesta: "+ ex.getMessage());
        }
    }
    /**
     * @param file Nom de les respostes a guardar.
     * @brief guarda en String el contingut de les respostes a l'enquesta id.
     */
    public void guardarComoRespostes(String id, String respostes) {
        try {
            FileWriter myWriter = new FileWriter("EXE/DATA/exportades/respostes/" + id + "_respostes.csv");
            myWriter.write(respostes);
            myWriter.close();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Error al guardar respostes: "+ ex.getMessage());
        }
    }
    /**
     * @brief retorna una String amb totes les enquestes dins de la carpeta exportades.
     */
    public String[] enquestesPossiblesImportables() {
        File directory = new File("EXE/DATA/exportades/enquestes");
        String[] lista = directory.list((dir, name) -> {
            File f = new File(dir, name);
            return f.isFile()
                    && !f.isHidden();
        });
        if (lista == null) {
            return new String[0];
        }
        for (int i = 0; i < lista.length; i++) {
            lista[i] = lista[i].substring(0, lista[i].length() - 4);
        }
        return lista;
    }
    /**
     * @brief retorna una String amb totes les respostes dins de la carpeta exportades.
     */
    public String[] respostesPossiblesImportables() {
        File directory = new File("EXE/DATA/exportades/respostes");
        String[] lista = directory.list((dir, name) -> {
            File f = new File(dir, name);
            return f.isFile()
                    && !f.isHidden();
        });
        if (lista == null) {
            return new String[0];
        }
        for (int i = 0; i < lista.length; i++) {
            lista[i] = lista[i].substring(0, lista[i].length() - 14);
        }
        return lista;
    }
    /**
     * @param user Usuari a consultar enquestes
     * @brief retorna una String amb les enquestes dins la carpeta de usuari.
     */
    public String[] enquestesUsuari(String user) {
        File directory = new File("EXE/DATA/" + user);
        String[] lista = directory.list((dir, name) -> {
            File f = new File(dir, name);
            return f.isFile()
                    && !f.isHidden();
        });
        if (lista == null) {
            return new String[0];
        }
        for (int i = 0; i < lista.length; i++) {
            lista[i] = lista[i].substring(0, lista[i].length() - 4);
        }
        return lista;
    }
    /**
     * @param id Nom de l'enquesta a borrar.
     * @param user usuari que té la enquesta.
     * @brief borra l'enquesta de un usuari.
     * @post ja no existeix l'arxiu de l'enquesta.
     */
    public void borrarEnquesta(String id, String user) {
        File b = new File("EXE/DATA/" + user + "/" + id + ".csv");
        b.delete();
    }
    /**
     * @param id Nom del usuari a borrar.
     * @brief borra la carpeta i les enquestes del usuari, també borra totes les respotes que hagi fet a cualsevol enquesta.
     * @post ja no existeix existencia de l'usuari en els arxius.
     */
    public void borrarUsuari(String id) {
        String[] enquestes = enquestesUsuari(id);
        for (String e : enquestes) {
            File f = new File("EXE/DATA/" + id + "/" + e + ".csv");
            borrarEnquesta(e, id);
        }
        File directory = new File("EXE/DATA/" + id);
        directory.delete();
        int borrar = -1;
        String[] respostes = respostesPossiblesImportables();
        for (String r : respostes) {
            String resp = importarRespostes(r);
            String[] individuales = resp.split("\n");
            for (int i = 0; i < individuales.length; i++) {
                String[] aux = individuales[i].split(";");
                if (aux[0].equals(id)) {
                    borrar = i;
                    break;
                }
            }
            if (borrar != -1) {
                StringBuilder novaResposta = new StringBuilder();
                boolean first = true;
                for (int i = 0; i < individuales.length; i++) {
                    if (i != borrar) {
                        if (!first) {
                            novaResposta.append("\n");
                        }
                        novaResposta.append(individuales[i]);
                        first = false;
                    }
                }
                guardarComoRespostes(r, novaResposta.toString());
                borrar = -1;
            }
        }
    }
    /**
     * @param id Nom de la carpeta d'usuari a crear.
     * @brief crea una nova carpeta d'usuari.
     * @post existeix una carpeta d'usuari de nom id.
     */
    public void creaCarpetaUsuari(String id) {
        new File("EXE/DATA/" + id).mkdirs();
    }
}