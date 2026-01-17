package controladors;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import classes.enquesta.Enquesta;
import classes.importar.Importar;
import classes.persistencia.Persistencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.FileWriter;
/**
 * @class ControladorPersistencia
 * @brief ControladorPersistencia (Singleton)
 *
 *        Controla l'us dels metodes de persistencia.
 *
 * @author Mario Cid
 */
public class ControladorPersistencia {
    /**
     * Instància única per al singleton
     */
    private static ControladorPersistencia controlador = null;
    /**
     * Instància única de Persistencia
     */
    private static Persistencia persistencia = Persistencia.getInstance();
    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private ControladorPersistencia() {
    }
    /**
     * @return La instància de la classe ControladorPersistencia
     * @brief Obté l'única instància de la classe ControladorPersistencia
     */
    public static ControladorPersistencia getInstance() {
        if (controlador == null) {
            controlador = new ControladorPersistencia();
        }
        return controlador;
    }
    /**
     * @param id Nom de l'enquesta a importar.
     * @brief retorna en forma de string l'enquesta guardada en exportades.
     * @pre Existeix enquesta amb nom id
     * @post String conté el mateix que el arxiu.
     */
    public String importarEnquesta(String id) {
        return persistencia.importarEnquesta(id);
    }
    /**
     * @param id Nom de l'enquesta a importar les respostes.
     * @brief retorna en forma de string les respostes a l'enquesta guardades en exportades.
     * @pre Existeix enquesta amb nom id
     * @post String conté el mateix que el arxiu.
     */
    public String importarRespostes(String id) {
        return persistencia.importarRespostes(id);
    }
    /**
     * @brief retorna una string amb els usuaris registrats.
     * @pre Existeix arxius de usuaris
     * @post la String retornada conté el mateix que el arxiu.
     */
    public String importarUsers() {
        return persistencia.importarUsers();
    }
    /**
     * @param id Nom de l'enquesta a exportar.
     * @param enquesta Contingut a exportar.
     * @brief guarda l'enquesta en forma de string.
     * @post L'arxiu de nom id.csv en exportades té la enquesta en forma de String.
     */
    public void exportarEnquesta(String id, String enquesta) {
        persistencia.exportarEnquesta(id, enquesta);
    }
    /**
     * @param id Nom de les respostes a exportar.
     * @param enquesta Contingut a exportar.
     * @brief guarda les respostes en forma de string.
     * @post L'arxiu de nom id_respostes.csv en exportades té les respostes en forma de String.
     */
    public void exportarRespostes(String id, String resposta) {
        persistencia.exportarRespostes(id, resposta);
    }
    /**
     * @param id Nom de l'enquesta a llegir.
     * @param user usuari que té la enquesta.
     * @brief retorna una String amb el contingut de l'enquesta guardada id a la carpeta del usuari user.
     * @post La Sting retornada té el contingut del arxiu.
     */
    public String loadEnquesta(String id, String user) {
        return persistencia.loadEnquesta(id, user);
    }
    /**
     * @param file Llista de usuaris a guardar.
     * @brief guarda la string rebuda per parametre al arxiu de usuaris registrats.
     */
    public void guardarUsuaris(String file) {
        persistencia.guardarUsuaris(file);
    }
    /**
     * @param file Nom de l'enquesta a guardar.
     * @brief guarda en String el contingut de l'enquesta id a la carpeta del usuari user.
     */
    public void guardarComoEnquesta(String user, String id, String enquesta) {
        persistencia.guardarComoEnquesta(user, id, enquesta);
    }
    /**
     * @param file Nom de les respostes a guardar.
     * @brief guarda en String el contingut de les respostes a l'enquesta id.
     */
    public void guardarComoRespostes(String id, String respostes) {
        persistencia.guardarComoRespostes(id, respostes);
    }
    /**
     * @brief retorna una String amb totes les enquestes dins de la carpeta exportades.
     */
    public String[] enquestesPossiblesImportables() {
        return persistencia.enquestesPossiblesImportables();
    }
    /**
     * @brief retorna una String amb totes les respostes dins de la carpeta exportades.
     */
    public String[] respostesPossiblesImportables() {
        return persistencia.respostesPossiblesImportables();
    }
    /**
     * @param user Usuari a consultar enquestes
     * @brief retorna una String amb les enquestes dins la carpeta de usuari.
     */
    public String[] enquestesUsuari(String user) {
        return persistencia.enquestesUsuari(user);
    }
    /**
     * @param id Nom de l'enquesta a borrar.
     * @param user usuari que té la enquesta.
     * @brief borra l'enquesta de un usuari.
     * @post ja no existeix l'arxiu de l'enquesta.
     */
    public void borrarEnquesta(String id, String user) {
        persistencia.borrarEnquesta(id, user);
    }
    /**
     * @param id Nom del usuari a borrar.
     * @brief borra la carpeta i les enquestes del usuari, també borra totes les respotes que hagi fet a cualsevol enquesta.
     * @post ja no existeix existencia de l'usuari en els arxius.
     */
    public void borrarUsuari(String id) {
        persistencia.borrarUsuari(id);
    }
    /**
     * @param id Nom de la carpeta d'usuari a crear.
     * @brief crea una nova carpeta d'usuari.
     * @post existeix una carpeta d'usuari de nom id.
     */
    public void creaCarpetaUsuari(String id) {
        persistencia.creaCarpetaUsuari(id);
    }

}