package interficie;

import controladors.ControladorPresentacio;

/**
 * @class SessionManager
 * @brief Gestor de sessió per mantenir la informació de l'usuari logat
 *
 *        Singleton que emmagatzema el nom d'usuari actual que ha fet login.
 *        Permet accedir a la informació de l'usuari des de qualsevol vista.
 *        No duplica l'objecte Persona que ja existeix al ControladorDomini.
 *
 * @author FerranC
 */
public class SessionManager {

    private static SessionManager instance = null;
    private String usernameActual = null;
    private ControladorPresentacio controladorPresentacio;

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private SessionManager() {
        controladorPresentacio = ControladorPresentacio.getInstance();
    }

    /**
     * @brief Obté l'única instància del gestor de sessió
     * @return La instància del SessionManager
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * @brief Estableix l'usuari que ha fet login
     * @param username El nom d'usuari logat
     */
    public void setUsuariActual(String username) {
        this.usernameActual = username;
        System.out.println("Sessió iniciada per: " + username);
    }

    /**
     * @brief Obté el nom d'usuari actualment logat
     * @return El nom d'usuari o null si no hi ha sessió activa
     */
    public String getUsuariActual() {
        return usernameActual;
    }

    /**
     * @brief Comprova si hi ha una sessió activa
     * @return true si hi ha un usuari logat, false altrament
     */
    public boolean isLoggedIn() {
        return usernameActual != null;
    }

    /**
     * @brief Tanca la sessió actual
     */
    public void logout() {
        if (usernameActual != null) {
            System.out.println("Sessió tancada per: " + usernameActual);
            usernameActual = null;
            controladorPresentacio.logOutUsuari();
        }
    }
}
