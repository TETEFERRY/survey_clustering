package test.enquesta;

import classes.pregunta.Pregunta;
import classes.persona.Persona;
import classes.respostaUsuari.RespostaUsuari;
import classes.enquesta.Enquesta;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;

@RunWith(MockitoJUnitRunner.class)
public class EnquestaTest {
    
    @Mock
    private Persona personaMock;
    @Mock
    private Persona personaMock1;
    @Mock
    private Persona personaMock2;
    @Mock
    private Persona personaMock3;

    @Mock
    private Pregunta preguntaMock1;
    @Mock
    private Pregunta preguntaMock2;
    @Mock
    private Pregunta preguntaMock3;

    @Mock
    private RespostaUsuari respostaUsuariMock1;
    @Mock
    private RespostaUsuari respostaUsuariMock2;
    @Mock
    private RespostaUsuari respostaUsuariMock3;

    @Test
    public void gestionsPregunta() {
        System.out.println("Executant test general de les principals gestions de Preguntes a Enquesta");

        Enquesta enq = new Enquesta(personaMock, "Primera Enquesta");

        assertEquals(personaMock, enq.getCreador());
        assertEquals("Primera Enquesta", enq.getId());

        enq.afegir_pregunta(preguntaMock1);
        enq.afegir_pregunta(preguntaMock2);

        assertEquals(2, enq.getNumeroPreguntes());
        assertEquals(preguntaMock1, enq.getPregunta(0));
        assertEquals(preguntaMock2, enq.getPregunta(1));

        enq.modificar_pregunta(1, preguntaMock3);

        assertEquals(2, enq.getNumeroPreguntes());
        assertEquals(preguntaMock1, enq.getPregunta(0));
        assertEquals(preguntaMock3, enq.getPregunta(1));

        ArrayList<Pregunta> preguntes = new ArrayList<Pregunta>();
        preguntes.add(preguntaMock1);
        preguntes.add(preguntaMock3);

        assertEquals(preguntes, enq.obtenirPreguntes());

        enq.eliminar_pregunta(0);

        assertEquals(1, enq.getNumeroPreguntes());
        assertEquals(preguntaMock3, enq.getPregunta(0));

        enq.eliminar_pregunta(0);

        assertEquals(0, enq.getNumeroPreguntes());
    }

    @Test
    public void gestionsRespostes() {
        System.out.println("Executant test general de les principals gestions de Respostes a Enquesta");

        when(respostaUsuariMock1.getUsuari()).thenReturn(personaMock1);
        when(respostaUsuariMock2.getUsuari()).thenReturn(personaMock2);
        when(respostaUsuariMock3.getUsuari()).thenReturn(personaMock2);

        Enquesta enq = new Enquesta(personaMock, "Primera Enquesta");

        enq.afegir_resposta(respostaUsuariMock1);
        enq.afegir_resposta(respostaUsuariMock2);

        assertEquals(2, enq.getNumeroRespostes());
        assertEquals(respostaUsuariMock2, enq.getRespostaUsuari(personaMock2));
        assertEquals(respostaUsuariMock1, enq.getRespostaUsuari(personaMock1));

        HashMap<Persona, RespostaUsuari> map = new HashMap<Persona, RespostaUsuari>();
        map.put(personaMock1, respostaUsuariMock1);
        map.put(personaMock2, respostaUsuariMock2);

        assertEquals(map, enq.getMapaRespostes());

        enq.modificar_resposta(respostaUsuariMock3);

        assertEquals(2, enq.getNumeroRespostes());
        assertEquals(respostaUsuariMock3, enq.getRespostaUsuari(personaMock2));
        assertEquals(respostaUsuariMock1, enq.getRespostaUsuari(personaMock1));

        enq.eliminar_resposta(personaMock1);

        assertEquals(1, enq.getNumeroRespostes());
        assertEquals(respostaUsuariMock3, enq.getRespostaUsuari(personaMock2));

        enq.eliminar_resposta(personaMock2);

        assertEquals(0, enq.getNumeroRespostes());
    }

    @Test
    public void gestionsNull() {
        System.out.println("Fent tests amb parametres Nulls a Enquesta");

        when(respostaUsuariMock1.getUsuari()).thenReturn(personaMock1);

        Enquesta enq = new Enquesta(null, null);

        assertEquals(null, enq.getCreador());
        assertEquals(null, enq.getId());
        assertEquals(0, enq.getNumeroPreguntes());
        assertEquals(0, enq.getNumeroRespostes());
        assertEquals(null, enq.getPregunta(0));
        assertEquals(null, enq.getRespostaUsuari(personaMock));
        assertEquals(null, enq.getRespostaUsuari(null));

        enq.afegir_pregunta(null);
        enq.afegir_resposta(null);

        assertEquals(1, enq.getNumeroPreguntes());
        assertEquals(null, enq.getPregunta(0));
        assertEquals(1, enq.getNumeroRespostes());
        assertEquals(null, enq.getRespostaUsuari(null));

        enq.eliminar_pregunta(0);
        enq.eliminar_resposta(null);

        enq.modificar_pregunta(0, preguntaMock1);
        enq.modificar_resposta(respostaUsuariMock1);

        assertEquals(0, enq.getNumeroPreguntes());
        assertEquals(0, enq.getNumeroRespostes());

        enq.eliminar_pregunta(0);
        enq.eliminar_resposta(personaMock);

        assertEquals(0, enq.getNumeroPreguntes());
        assertEquals(0, enq.getNumeroRespostes());
    }

    @Test
    public void gestionsForaDeRang() {
        System.out.println("Fent tests amb accessos fora de rang a Enquesta");

        when(respostaUsuariMock1.getUsuari()).thenReturn(personaMock1);
        when(respostaUsuariMock2.getUsuari()).thenReturn(personaMock2);

        Enquesta enq = new Enquesta(personaMock, "Primera Enquesta");

        enq.afegir_pregunta(preguntaMock1);
        enq.afegir_resposta(respostaUsuariMock1);

        assertEquals(1, enq.getNumeroPreguntes());
        assertEquals(null, enq.getPregunta(1));
        assertEquals(null, enq.getPregunta(-1));
        assertEquals(preguntaMock1, enq.getPregunta(0));

        assertEquals(null, enq.getRespostaUsuari(personaMock2));
        assertEquals(respostaUsuariMock1, enq.getRespostaUsuari(personaMock1));

        enq.modificar_pregunta(-1, preguntaMock2);
        enq.modificar_pregunta(1, preguntaMock2);
        
        assertEquals(1, enq.getNumeroPreguntes());
        assertEquals(preguntaMock1, enq.getPregunta(0));

        enq.eliminar_pregunta(-1);
        enq.eliminar_pregunta(1);
        
        assertEquals(1, enq.getNumeroPreguntes());
        assertEquals(preguntaMock1, enq.getPregunta(0));

        enq.modificar_resposta(respostaUsuariMock2);
        enq.modificar_resposta(null);
        
        assertEquals(1, enq.getNumeroRespostes());
        assertEquals(respostaUsuariMock1, enq.getRespostaUsuari(personaMock1));
        assertEquals(null, enq.getRespostaUsuari(personaMock2));

        enq.eliminar_resposta(personaMock2);
        enq.eliminar_resposta(null);
        
        assertEquals(1, enq.getNumeroRespostes());
        assertEquals(respostaUsuariMock1, enq.getRespostaUsuari(personaMock1));
        assertEquals(null, enq.getRespostaUsuari(personaMock2));

        enq.eliminar_resposta(personaMock1);

        assertEquals(0, enq.getNumeroRespostes());

        enq.eliminar_pregunta(0);

        assertEquals(0, enq.getNumeroPreguntes());
    }

    @Test
    public void copiaProfunda() {
        System.out.println("Test de la funció copia profunda de Enquesta");

        when(respostaUsuariMock1.getUsuari()).thenReturn(personaMock1);
        when(respostaUsuariMock2.getUsuari()).thenReturn(personaMock2);
        when(respostaUsuariMock3.getUsuari()).thenReturn(personaMock3);
        when(respostaUsuariMock1.copiaProfunda()).thenReturn(respostaUsuariMock1);
        when(respostaUsuariMock2.copiaProfunda()).thenReturn(respostaUsuariMock2);
        when(respostaUsuariMock3.copiaProfunda()).thenReturn(respostaUsuariMock3);

        Enquesta enq1 = new Enquesta(personaMock, "Primera Enquesta");

        enq1.afegir_pregunta(preguntaMock1);
        enq1.afegir_pregunta(preguntaMock2);
        enq1.afegir_resposta(respostaUsuariMock1);
        enq1.afegir_resposta(respostaUsuariMock2);
        enq1.afegir_resposta(respostaUsuariMock3);

        Enquesta enq2 = enq1.copiaProfunda();

        assertEquals(enq1.obtenirPreguntes(), enq2.obtenirPreguntes());
        assertEquals(enq1.getMapaRespostes(), enq2.getMapaRespostes());
    }

    @Test
    public void copiaProdundaBuit() {
        System.out.println("Test de la funció copia profunda amb paràmetres null de Enquesta");

        Enquesta enq1 = new Enquesta(personaMock, "Primera enquesta");

        Enquesta enq2 = enq1.copiaProfunda();

        assertEquals(enq1.obtenirPreguntes(), enq2.obtenirPreguntes());
        assertEquals(enq1.getMapaRespostes(), enq2.getMapaRespostes());
    }
}