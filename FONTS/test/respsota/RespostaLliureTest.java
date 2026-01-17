package test.resposta;

import classes.resposta.RespostaLliure;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import classes.resposta.RespostaMultipleChoice;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.internal.matchers.Null;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RespostaLliureTest {

    @Test
    public void testCopia() {
        System.out.println("Es comproba si es crea una copia de la resposta\n");
        RespostaLliure r = new RespostaLliure();
        r.setResposta("test");

        RespostaLliure copia = r.copia();

        assertEquals("test", copia.getResposta());
        assertNotSame(r, copia);
        System.out.println("Es crea una instancia diferent copia de la resposta\n\n");
    }

    @Test
    public void testEquals() {
        System.out.println("Es comproba si Equals retorna true si son iguals y false si no\n");
        RespostaLliure r1 = new RespostaLliure();
        RespostaLliure r2 = new RespostaLliure();
        r1.setResposta("test");
        r2.setResposta("test");
        assertTrue(r1.equals(r2));
        System.out.println("test y test son iguals");
        r2.setResposta("no");
        assertFalse(r1.equals(r2));
        System.out.println("test y no no son iguals\n\n");
    }

    @Test
    public void testDistancia() {
        System.out.println("Es comproba la distancia entre test i lest\n");
        RespostaLliure d = new RespostaLliure();
        RespostaLliure r = new RespostaLliure();
        d.setResposta("test");
        r.setResposta("lest");
        double dist=d.distancia(r);
        assertEquals(0.25, dist,0.0001);
        System.out.println("la distancia es de 0.25\n\n");
    }

    @Test
    public void testDistanciaAsimateix() {
        System.out.println("es comproba la distancia amb si mateix\n");
        RespostaLliure d = new RespostaLliure();
        d.setResposta("test");
        double dist=d.distancia(d);
        assertEquals(0, dist,0.0001);
        System.out.println("la distancia es 0\n\n");
    }

    @Test
    public void testDistanciaIguals() {
        System.out.println("es comproba la distancia entre 2 iguals (test y test)\n");
        RespostaLliure d = new RespostaLliure();
        RespostaLliure r = new RespostaLliure();
        d.setResposta("test");
        r.setResposta("test");
        double dist=d.distancia(r);
        assertEquals(0, dist,0.0001);
        System.out.println("la distancia es 0\n\n");
    }

    @Test
    public void testDistanciaBuit() {
        System.out.println("es comproba la distancia entre algo i string buida\n");
        RespostaLliure d = new RespostaLliure();
        RespostaLliure r = new RespostaLliure();
        d.setResposta("test");
        r.setResposta("");
        double dist=d.distancia(r);
        assertEquals(1, dist,0.0001);
        System.out.println("la distancia entre algo i buit es 1");
        r.setResposta("test");
        d.setResposta("");
        dist=d.distancia(r);
        assertEquals(1, dist,0.0001);
        System.out.println("la distancia entre buit i algo es 1\n\n");
    }

    @Test
    public void testDistancia2Buits() {
        System.out.println("es comproba la distancia entre 2 buits\n");
        RespostaLliure d = new RespostaLliure();
        RespostaLliure r = new RespostaLliure();
        d.setResposta("");
        r.setResposta("");
        double dist=d.distancia(r);
        assertEquals(0, dist,0.0001);
        System.out.println("la distancia es 0\n\n");
    }
    @Test
    public void testDistanciaMaxima() {
        System.out.println("es comproba la distancia entre abcd y xwyz es la maxima posible\n");
        RespostaLliure d = new RespostaLliure();
        RespostaLliure r = new RespostaLliure();
        d.setResposta("abcd");
        r.setResposta("wxyz");
        double dist=d.distancia(r);
        assertEquals(1, dist,0.0001);
        System.out.println("la distancia es 1\n\n");
    }

    @Test(expected = NullPointerException.class)
    public void testDistanciaMaxIncorrecte() {
        System.out.println("Es comproba que no es pot fer distancia entre algo i null\n");
        RespostaLliure r = new RespostaLliure();
        r.distancia(null);
    }
}
