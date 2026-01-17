package classes.persona;

import classes.contrassenya.Contrasenya;

import java.util.Arrays;
import java.util.Base64;

/**
 * Representa una persona usuaria de l'aplicaciÃ³
 *
 * Cada Persona tÃ© un identificador, un nom, una puntuaciÃ³ i unes fitxes.
 * TambÃ© es gestionen els torns passats consecutius, els torns invÃ lids
 * consecutius
 * i la contrasenya associada al Persona.
 */
public class Persona {
    protected String nom;
    protected byte[] hashedPW;
    protected byte[] salt;

    /**
     * Constructor de la classe Persona.
     *
     * Inicialitza un Persona amb un identificador, un nom i una contrasenya.
     *
     * @param nom  L'identificador de l'Usuari.
     * @param hash La contrasenya de l'Usuari feta hash.
     * @param salt La part afegida a la contrasenya de l'Usuari.
     * @author Ferran C
     */
    public Persona(String nom, byte[] hash, byte[] salt) {
        this.nom = nom;
        this.hashedPW = hash;
        this.salt = salt;
    }

    /**
     * Retorna el nom de la Persona.
     *
     * @return Torna el nom del Persona
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retorna el hash de la contrasenya de la Persona.
     *
     * @return Torna el hash de la contrasenya de la Persona
     */
    public String getHash() {
        return Base64.getEncoder().encodeToString(hashedPW);
    }

    /**
     * Retorna els caracters afegits (salt) a la contrasenya de la Persona.
     *
     * @return Torna els caracters afegits (salt) a la contrasenya de la Persona
     */
    public String getSalt() {
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Compara la contrasenya proporcionada amb la contrasenya del Persona.
     *
     * @param contrasenyaProporcionada La contrasenya a comparar.
     * @return true si les contrasenyes coincideixen, false en cas contrari.
     */
    public boolean compararContrasenya(String contrasenyaProporcionada) {
        return Arrays.equals(Contrasenya.hash(contrasenyaProporcionada, salt), hashedPW);
    }

    /**
     * Indica si aquesta persona és un administrador.
     * Per defecte retorna false. Les subclasses poden sobreescriure aquest mètode.
     *
     * @return false per defecte (Usuari normal), true si és Admin (sobreescrit)
     */
    public boolean esAdmin() {
        return false;
    }
}