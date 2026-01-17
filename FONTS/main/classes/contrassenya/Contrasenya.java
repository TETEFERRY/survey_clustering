
package classes.contrassenya;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Random;

/**
 * @class Contrasenya
 * @brief Controlador del hashing de contrasenyes
 *
 *        Ofereix funcions per a fer el hash de les contrasenyes dels usuaris.
 *
 * @author Pol Parera
 */
public class Contrasenya {

    // --- ATRIBUTS ---

    /** Instància de la classe SecureRandom per generar la salt */
    private static final Random RANDOM = new SecureRandom();

    /** Nombre d'iteracions per a l'algoritme de hashing */
    private static final int ITERACIONS = 65536;

    /** Nombre de bits del hash */
    private static final int LLARGADA = 128;

    // --- CONSTRUCTORA ---

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private Contrasenya() {
    }


    // --- FUNCIONS ---

    /**
     * @brief Genera la sal per a l'algoritme de hashing (un array de 16 bytes aleatòris).
     * @return Retorna la salt per al hashing.
     */
    public static byte[] salt() {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        return sal;
    }

    /**
     * @brief Genera el hash d'una contrasenya segons una sal.
     *
     * @param contrasenya Contrasenya a convertir en un hash.
     * @param sal Bytes extra a afegir a la contrasenya.
     *
     * @return La contrasenya en format hash (un array de 16 bytes).
     */
    public static byte[] hash(String contrasenya, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(contrasenya.toCharArray(), sal, ITERACIONS, LLARGADA);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException(e);
        }
    }
}
