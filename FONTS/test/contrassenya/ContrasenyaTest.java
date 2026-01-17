package test.contrassenya;

import static org.junit.Assert.*;

import classes.contrassenya.Contrasenya;
import org.junit.Test;

import java.util.Arrays;

public class ContrasenyaTest {

    @Test
    public void saltsDiferents() {
        System.out.println("Test 1: Per tal de que l'algoritme de hashing funcioni bé, s'han de donar diferents sals a cada crida.");
        System.out.println("Esperat: Totes les sals diferents.\n");

        byte[] salt1 = Contrasenya.salt();
        byte[] salt2 = Contrasenya.salt();
        byte[] salt3 = Contrasenya.salt();

        System.out.println("Resultat:" + "\nSal 1: " + Arrays.toString(salt1)
                        + "\nSal 1: " + Arrays.toString(salt2) + "\nSal 1: " + Arrays.toString(salt3) + "\n");

        assertNotEquals(Arrays.toString(salt1),Arrays.toString(salt2));
        assertNotEquals(Arrays.toString(salt1),Arrays.toString(salt3));
        assertNotEquals(Arrays.toString(salt2),Arrays.toString(salt3));
    }

    @Test
    public void hashCorrecte() {
        System.out.println("Test 2: Comprovem que es generi un hash que només permeti entrar si es torna a posar la mateixa contrasenya.");
        System.out.println("Esperat: La mateixa contrasenya obté el mateix hash i una diferent no.\n");

        byte[] salt = Contrasenya.salt();
        byte[] hash1 = Contrasenya.hash("contrasenya123?!:@",salt);
        byte[] hash2 = Contrasenya.hash("contrasenya123?!:@",salt);
        byte[] hash3 = Contrasenya.hash("admin123",salt);

        System.out.println("Resultat:" + "\nSal: " + Arrays.toString(salt)
                + "\nHash 1: " + Arrays.toString(hash1) + "\nHash 2: " + Arrays.toString(hash2)
                + "\nHash 3: " + Arrays.toString(hash3) + "\n");
        assertEquals(Arrays.toString(hash2), Arrays.toString(hash1));
        assertNotEquals(Arrays.toString(hash3), Arrays.toString(hash1));
    }
}
