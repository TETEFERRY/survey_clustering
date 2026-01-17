package test.resposta;

import classes.pregunta.PreguntaNumerica;
import classes.resposta.RespostaNumerica;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RespostaNumericaTest {

    @Mock
    PreguntaNumerica pn;

    @Test
    public void testSetResposta() {
        System.out.println("Es comproba que es posa el valor correcte (5)\n");
        RespostaNumerica r = new RespostaNumerica(pn);

        r.setResposta(5.0);

        assertEquals(5.0, r.getResposta(), 0.0001);

        verify(pn).setMaxIfPossible(5.0);
        verify(pn).setMinIfPossible(5.0);
        System.out.println("Es posa a 5\n");
    }

    @Test
    public void testCopia() {
        System.out.println("Es comproba si es crea una copia de la resposta\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        r.setResposta(7.0);

        RespostaNumerica copia = r.copia();

        assertEquals(7.0, copia.getResposta(), 0.0001);
        assertNotSame(r, copia);
        System.out.println("Es crea una instancia diferent copia de la resposta\n\n");
    }

    @Test
    public void testEquals() {
        System.out.println("Es comproba si Equals retorna true si son iguals y false si no\n");
        RespostaNumerica r1 = new RespostaNumerica(pn);
        RespostaNumerica r2 = new RespostaNumerica(pn);

        r1.setResposta(3.0);
        r2.setResposta(3.0);

        assertTrue(r1.equals(r2));
        System.out.println("3 i 3 son iguals\n");
        r2.setResposta(4.0);
        assertFalse(r1.equals(r2));
        System.out.println("3 i 4 no son iguals\n");
    }

    @Test
    public void testDistanciaNormal() {
        System.out.println("Es comproba la distancia entre 10 y 5, sent el maxim 10 y minim 0\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        RespostaNumerica punt = new RespostaNumerica(pn);
        r.setResposta(10.0);
        punt.setResposta(5.0);

        when(pn.getMin()).thenReturn(0.0);
        when(pn.getMax()).thenReturn(10.0);

        double dist = r.distancia(punt);

        assertEquals(0.5, dist, 0.0001);
        System.out.println("la distancia es 0.5\n");
    }

    @Test
    public void testDistanciaNegatius() {
        System.out.println("Es comproba la distancia entre -10 y -5, sent el minim -10 y maxim 0\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        RespostaNumerica punt = new RespostaNumerica(pn);
        r.setResposta(-10.0);
        punt.setResposta(-5.0);

        when(pn.getMin()).thenReturn(0.0);
        when(pn.getMax()).thenReturn(-10.0);

        double dist = r.distancia(punt);

        assertEquals(0.5, dist, 0.0001);
        System.out.println("la distancia es 0.5\n");
    }

    @Test
    public void testDistanciaNegatiusYPositius() {
        System.out.println("Es comproba la distancia entre 10 y -5, sent el minim -10 y maxim 10\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        RespostaNumerica punt = new RespostaNumerica(pn);
        r.setResposta(10.0);
        punt.setResposta(-5.0);

        when(pn.getMin()).thenReturn(10.0);
        when(pn.getMax()).thenReturn(-10.0);

        double dist = r.distancia(punt);

        assertEquals(0.75, dist, 0.0001);
        System.out.println("la distancia es 0.75\n");
    }

    @Test
    public void testDistancia0y0() {
        System.out.println("Es comproba la distancia entre 0 y 0\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        RespostaNumerica punt = new RespostaNumerica(pn);
        r.setResposta(0.0);
        punt.setResposta(0.0);

        when(pn.getMin()).thenReturn(0.0);
        when(pn.getMax()).thenReturn(0.0);

        double dist = r.distancia(punt);

        assertEquals(0, dist, 0.0001);
        System.out.println("la distancia es 0\n");
    }

    @Test(expected = NullPointerException.class)
    public void testDistanciaNull() {
        System.out.println("Es comproba que no es pot fer distancia entre algo i null\n");
        RespostaNumerica r = new RespostaNumerica(pn);
        r.distancia(null);
    }
}
