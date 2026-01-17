package test.respostaUsuari;

import classes.resposta.Resposta;
import classes.persona.Persona;
import classes.respostaUsuari.RespostaUsuari;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class RespostaUsuariTest {
    
    @Mock
    private Persona personaMock;

    @Mock
    private Resposta respostaMock1;
    @Mock
    private Resposta respostaMock2;
    @Mock
    private Resposta respostaMock3;
    @Mock
    private Resposta respostaMock4;

    @Test
    public void afegirRespostes() {
        System.out.println("Test afegir respostes a RespostaUsuari");

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);
        respU1.afegirRespostaUsuari(respostaMock1);

        assertEquals(personaMock, respU1.getUsuari());
        assertEquals(1, respU1.size());
        assertEquals(respostaMock1, respU1.get(0));

        ArrayList<Resposta> respostes = new ArrayList<Resposta>();
        respostes.add(respostaMock2);
        respostes.add(respostaMock1);
        RespostaUsuari respU2 = new RespostaUsuari(personaMock, respostes);

        assertEquals(personaMock, respU1.getUsuari());
        assertEquals(2, respU2.size());
        assertEquals(respostaMock2, respU2.get(0));
        assertEquals(respostaMock1, respU2.get(1));
    }

    @Test
    public void afegirNull() {
        System.out.println("Test afegir respostes null a RespostaUsuari");

        RespostaUsuari respU = new RespostaUsuari(null);
        respU.afegirRespostaUsuari(respostaMock1);

        assertEquals(null, respU.getUsuari());
        assertEquals(respostaMock1, respU.get(0));

        respU = new RespostaUsuari(personaMock);

        respU.afegirRespostaUsuari(null);
        respU.afegirRespostaUsuari(respostaMock2);
        respU.afegirRespostaUsuari(null);
        
        assertEquals(null, respU.get(0));
        assertEquals(respostaMock2, respU.get(1));
        assertEquals(null, respU.get(2));
    }

    @Test
    public void llegirForaDeRang() {
        System.out.println("Test fer get fora de rang a RespostaUsuari");

        RespostaUsuari respU = new RespostaUsuari(personaMock);
        respU.afegirRespostaUsuari(respostaMock1);

        assertEquals(null, respU.get(1));
        assertEquals(null, respU.get(-1));
        assertEquals(null, respU.get(40));
        assertEquals(null, respU.get(-40));

        assertEquals(respostaMock1, respU.get(0));
    }

    @Test
    public void modificarRespostes() {
        System.out.println("Test modificar respostes a RespostaUsuari");

        RespostaUsuari respU = new RespostaUsuari(personaMock);
        respU.afegirRespostaUsuari(respostaMock1);
        respU.afegirRespostaUsuari(respostaMock2);

        respU.modificarResposta(0, respostaMock4);
        respU.modificarResposta(1, respostaMock3);

        assertEquals(respostaMock4, respU.get(0));
        assertEquals(respostaMock3, respU.get(1));
    }

    @Test
    public void modificarForaDeRang() {
        System.out.println("Test modificar respostes fora de rang a RespostaUsuari");

        RespostaUsuari respU = new RespostaUsuari(personaMock);
        respU.afegirRespostaUsuari(respostaMock1);

        respU.modificarResposta(1, respostaMock2);
        respU.modificarResposta(-1, respostaMock2);
        respU.modificarResposta(32, respostaMock2);
        respU.modificarResposta(-45, respostaMock2);

        assertEquals(respostaMock1, respU.get(0));
    }

    @Test
    public void calcularDistancies() {
        System.out.println("Test funció calcular distàncies a RespostaUsuari");

        when(respostaMock1.distancia(respostaMock3)).thenReturn(3.0);
        when(respostaMock3.distancia(respostaMock1)).thenReturn(3.0);
        when(respostaMock2.distancia(respostaMock4)).thenReturn(2.0);
        when(respostaMock4.distancia(respostaMock2)).thenReturn(2.0);

        ArrayList<Resposta> resp1 = new ArrayList<Resposta>();
        resp1.add(respostaMock1);
        resp1.add(respostaMock2);
        RespostaUsuari respU1 = new RespostaUsuari(personaMock, resp1);

        ArrayList<Resposta> resp2 = new ArrayList<Resposta>();
        resp2.add(respostaMock3);
        resp2.add(respostaMock4);
        RespostaUsuari respU2 = new RespostaUsuari(personaMock, resp2);

        assertEquals(3.6, respU1.calcularDistancia(respU2), 0.01);
        assertEquals(3.6, respU2.calcularDistancia(respU1), 0.01);
    }

    @Test
    public void calcularDistanciesBuit() {
        System.out.println("Test funció calcular distàncies amb paràmetres buits a RespostaUsuari");

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);
        RespostaUsuari respU2 = new RespostaUsuari(personaMock);
        
        assertEquals(0.0, respU1.calcularDistancia(respU2), 0);
    }

    @Test
    public void copiarProfund() {
        System.out.println("Test funció copiar profund a RespostaUsuari");

        when(respostaMock1.copia()).thenReturn(respostaMock1);
        when(respostaMock2.copia()).thenReturn(respostaMock2);
        when(respostaMock3.copia()).thenReturn(respostaMock3);

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);
        respU1.afegirRespostaUsuari(respostaMock1);
        respU1.afegirRespostaUsuari(respostaMock2);
        respU1.afegirRespostaUsuari(respostaMock3);

        RespostaUsuari respU2 = respU1.copiaProfunda();

        assertEquals(respU1.getUsuari(), respU2.getUsuari());
        assertEquals(respU1.get(0), respU2.get(0));
        assertEquals(respU1.get(1), respU2.get(1));
        assertEquals(respU1.get(2), respU2.get(2));
    }

    @Test
    public void copiarBuit() {
        System.out.println("Test funció copiar profund amb paràmetres buits a RespostaUsuari");

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);

        RespostaUsuari respU2 = respU1.copiaProfunda();

        assertEquals(respU1.getUsuari(), respU2.getUsuari());
        assertEquals(respU1.size(), respU2.size());
    }

    @Test
    public void iguals() {
        System.out.println("Test funció comparar iguals a RespostaUsuari");

        when(respostaMock1.equals(respostaMock1)).thenReturn(true);
        when(respostaMock2.equals(respostaMock2)).thenReturn(true);
        when(respostaMock3.equals(respostaMock4)).thenReturn(false);
        when(respostaMock4.equals(respostaMock3)).thenReturn(false);

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);
        RespostaUsuari respU2 = new RespostaUsuari(personaMock);

        respU1.afegirRespostaUsuari(respostaMock1);
        respU2.afegirRespostaUsuari(respostaMock1);
        respU1.afegirRespostaUsuari(respostaMock2);
        respU2.afegirRespostaUsuari(respostaMock2);

        assertEquals(true, respU1.equal(respU2));
        assertEquals(true, respU2.equal(respU1));

        respU1.afegirRespostaUsuari(respostaMock3);
        respU2.afegirRespostaUsuari(respostaMock4);

        assertEquals(false, respU1.equal(respU2));
        assertEquals(false, respU2.equal(respU1));
    }

    @Test
    public void igualsBuit() {
        System.out.println("Test funció comparar iguals amb paràmetres buits a RespostaUsuari");

        RespostaUsuari respU1 = new RespostaUsuari(personaMock);
        RespostaUsuari respU2 = new RespostaUsuari(personaMock);

        assertEquals(true, respU1.equal(respU2));
        assertEquals(true, respU2.equal(respU1));
    }

}
