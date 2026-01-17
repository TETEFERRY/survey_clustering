
package classes.persona;

/**
 * @brief Classe que representa un administrador.
 *        De moment classe buida sense atributs ni metodes.Ja que no té cap
 *        fuincionalitat que no tingui Usuari pertant per disseny creem aquesta
 *        classe per a que pugui heredar tot de Persona. Per el principi de
 *        Reutilitzacio de codi creem aquesta classe per a futures
 *        funcionalitats que tinguem per a implementar.
 */
public class Admin extends Persona {
    public Admin(String nom, byte[] hashedPW, byte[] salt) {
        super(nom, hashedPW, salt);
    }

    /**
     * Sobreescriu el mètode esAdmin() de Persona.
     *
     * @return true perquè aquesta instància és un Admin
     */
    @Override
    public boolean esAdmin() {
        return true;
    }
}
