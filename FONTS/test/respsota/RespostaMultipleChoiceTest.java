package test.resposta;

import classes.resposta.RespostaMultipleChoice;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import classes.resposta.RespostaQualitativaOrdenada;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class RespostaMultipleChoiceTest {

    @Test
    public void testCopia() {
        System.out.println("Es comproba si es crea una copia de la resposta\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        resp.add(1);
        resp.add(3);
        r.setResposta(resp);

        RespostaMultipleChoice copia = r.copia();

        assertEquals(resp, copia.getResposta());
        assertNotSame(r, copia);
        System.out.println("Es crea una instancia diferent copia de la resposta\n\n");
    }

    @Test
    public void testEquals() {
        System.out.println("Es comproba si Equals retorna true si son iguals y false si no\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        RespostaMultipleChoice r2 = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        resp.add(1);
        resp.add(3);
        r.setResposta(resp);
        r2.setResposta(resp);

        assertTrue(r.equals(r2));
        System.out.println("Retorna true si ho són\n\n");
    }

    @Test
    public void testDistancia() {
        System.out.println("Es comproba la distancia entre 1,3 y 1,4\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        RespostaMultipleChoice r2 = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        ArrayList<Integer> resp1 = new ArrayList<Integer>();
        resp.add(1);
        resp.add(3);
        resp1.add(1);
        resp1.add(4);
        r.setResposta(resp);
        r2.setResposta(resp1);
        double dist=r.distancia(r2);
        assertEquals(0.66666,dist,0.0001);
        System.out.println("la distancia entre 1,3 y 1,4 es 0.6666\n");
    }

    @Test
    public void testDistanciaMin() {
        System.out.println("Es comproba la distancia minima (2 iguals)\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        RespostaMultipleChoice r2 = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        ArrayList<Integer> resp1 = new ArrayList<Integer>();
        resp.add(1);
        resp.add(2);
        resp.add(3);
        resp.add(4);
        resp1.add(1);
        resp1.add(2);
        resp1.add(3);
        resp1.add(4);
        r.setResposta(resp);
        r2.setResposta(resp1);
        double dist=r.distancia(r2);
        assertEquals(0,dist,0.0001);
        System.out.println("la distancia es 0\n");
    }

    @Test
    public void testDistanciaMax() {
        System.out.println("Es comproba la distancia maxima 1 i 4\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        RespostaMultipleChoice r2 = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        ArrayList<Integer> resp1 = new ArrayList<Integer>();
        resp.add(1);
        resp1.add(4);
        r.setResposta(resp);
        r2.setResposta(resp1);
        double dist=r.distancia(r2);
        assertEquals(1,dist,0.0001);
        System.out.println("la distancia es 1\n");
    }

    @Test
    public void testDistanciaBuits() {
        System.out.println("es comproba la distancia entre algo i buit\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        RespostaMultipleChoice r2 = new RespostaMultipleChoice(4);
        ArrayList<Integer> resp = new ArrayList<Integer>();
        ArrayList<Integer> resp1 = new ArrayList<Integer>();
        r.setResposta(resp);
        r2.setResposta(resp1);
        double dist = r.distancia(r2);
        assertEquals(0, dist, 0.0001);
        System.out.println("la distancia entre buit i buit es 0");
        resp.add(1);
        r.setResposta(resp);
        dist = r.distancia(r2);
        assertEquals(1, dist, 0.0001);
        System.out.println("la distancia entre algo i buit es 1");
        resp = new ArrayList<Integer>();
        r.setResposta(resp);
        resp1.add(1);
        r2.setResposta(resp1);
        dist = r.distancia(r2);
        assertEquals(1, dist, 0.0001);
        System.out.println("la distancia entre buit i algo es 1");
    }

    @Test(expected = NullPointerException.class)
    public void testDistanciaNull() {
        System.out.println("Es comproba que no es pot fer distancia entre algo i null\n");
        RespostaMultipleChoice r = new RespostaMultipleChoice(4);
        r.distancia(null);
    }

}
