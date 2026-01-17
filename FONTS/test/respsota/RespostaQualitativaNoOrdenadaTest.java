package test.resposta;

import static org.junit.Assert.*;

import classes.resposta.RespostaQualitativaNoOrdenada;
import org.junit.Test;

public class RespostaQualitativaNoOrdenadaTest {
    @Test
    public void testCopia() {
        System.out.println("Es comproba si es crea una copia de la resposta\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        r.setResposta(2);

        RespostaQualitativaNoOrdenada copia = r.copia();

        assertEquals(2, copia.getResposta(), 0.0001);
        assertNotSame(r, copia);
        System.out.println("Es crea una instancia diferent copia de la resposta\n\n");
    }

    @Test
    public void testEquals() {
        System.out.println("Es comproba si Equals retorna true si son iguals y false si no\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        RespostaQualitativaNoOrdenada r2 = new RespostaQualitativaNoOrdenada(4);
        r.setResposta(2);
        r2.setResposta(2);

        assertTrue(r.equals(r2));
        System.out.println("2 i 2 son iguals\n");
    }
    @Test
    public void testDistancia() {
        System.out.println("Es comproba la distancia entre 2 y 3\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        RespostaQualitativaNoOrdenada r2 = new RespostaQualitativaNoOrdenada(4);
        r.setResposta(2);
        r2.setResposta(3);

        assertEquals(1, r.distancia(r2), 0.0001);
        System.out.println("la distancia es 1\n");
    }
    @Test
    public void testDistanciaMin() {
        System.out.println("Es comproba la distancia entre 2 y 3\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        RespostaQualitativaNoOrdenada r2 = new RespostaQualitativaNoOrdenada(4);
        r.setResposta(3);
        r2.setResposta(3);

        assertEquals(0, r.distancia(r2), 0.0001);
        System.out.println("la distancia es 0\n");
    }

    @Test
    public void testDistanciaMax() {
        System.out.println("Es comproba la distancia entre 0 y 3\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        RespostaQualitativaNoOrdenada r2 = new RespostaQualitativaNoOrdenada(4);
        r.setResposta(0);
        r2.setResposta(3);

        assertEquals(1, r.distancia(r2), 0.0001);
        System.out.println("la distancia es 1\n");
    }

    @Test
    public void testDistanciaBuides() {
        System.out.println("es comproba la distancia entre algo i buit\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        RespostaQualitativaNoOrdenada r2 = new RespostaQualitativaNoOrdenada(4);

        assertEquals(0, r.distancia(r2), 0.0001);
        System.out.println("la distancia entre buit i buit es 0\n");
        r.setResposta(2);
        assertEquals(1, r.distancia(r2), 0.0001);
        System.out.println("la distancia entre algo i buit es 1\n");
        r.setResposta(-1);
        r2.setResposta(2);
        assertEquals(1, r.distancia(r2), 0.0001);
        System.out.println("la distancia entre buit i algo es 1\n");
    }

    @Test(expected = NullPointerException.class)
    public void testDistanciaNulo() {
        System.out.println("Es comproba que no es pot fer distancia entre algo i null\n");
        RespostaQualitativaNoOrdenada r = new RespostaQualitativaNoOrdenada(4);
        r.distancia(null);
    }

}

