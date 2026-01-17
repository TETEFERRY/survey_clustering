package test.pregunta;

import classes.persona.Persona;
import classes.pregunta.PreguntaQualitativaNoOrdenada;
import classes.resposta.RespostaQualitativaNoOrdenada;
import classes.respostaUsuari.RespostaUsuari;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;

@RunWith(MockitoJUnitRunner.class)
public class PreguntaQualitativaNoOrdenadaTest {

    @Mock
    private RespostaQualitativaNoOrdenada respostaQNOMock;

    @Mock
    private RespostaUsuari respostaMock1;
    @Mock
    private RespostaUsuari respostaMock2;
    @Mock
    private RespostaUsuari respostaMock3;

    private PreguntaQualitativaNoOrdenada preguntaQNO;

    @Before
    public void setUp() {
        preguntaQNO = new PreguntaQualitativaNoOrdenada("Pregunta test", true);
        preguntaQNO.afegirPossibilitat("Resposta1");
        preguntaQNO.afegirPossibilitat("Resposta2");
        preguntaQNO.afegirPossibilitat("Resposta3");
    }

    @Test
    public void mitjanaSensePunts() {
        System.out.println("Test 1: Mitjana sense punts\n");
        System.out.println("Candidats:\n");
        System.out.println("Esperat: 0\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        RespostaQualitativaNoOrdenada resultat = preguntaQNO.mitjana(punts,0);
        int expected = 0;

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(expected, (int)resultat.getResposta());
    }

    @Test
    public void mitjanaAmbValorsDiferents() {
        System.out.println("Test 2: Mitjana amb punts diferents\n");
        System.out.println("Candidats:\n- " + 0 + "\n- " + 0 + "\n- " + 1 + "\n");
        System.out.println("Esperat: 0\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaQNOMock.getResposta())
                .thenReturn(0)
                .thenReturn(0)
                .thenReturn(1);

        RespostaQualitativaNoOrdenada resposta = preguntaQNO.mitjana(punts,index);
        int expected = 0;

        assertNotNull(resposta);
        System.out.println("Resultat: " + resposta.getResposta() + "\n");
        assertEquals(expected, (int)resposta.getResposta());
    }

    @Test
    public void mitjanaAmbElsMateixosValors() {
        System.out.println("Test 3: Mitjana amb els mateixos valors\n");
        System.out.println("Candidats:\n- " + "1\n- " + "1\n- " + "1\n");
        System.out.println("Esperat: 1\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaQNOMock.getResposta())
                .thenReturn(1)
                .thenReturn(1)
                .thenReturn(1);

        RespostaQualitativaNoOrdenada resposta = preguntaQNO.mitjana(punts,index);
        int expected = 1;

        assertNotNull(resposta);
        System.out.println("Resultat: " + resposta.getResposta() + "\n");
        assertEquals(expected, (int)resposta.getResposta());
    }

    @Test
    public void mitjanaSegonaColumnaCorrecta() {
        System.out.println("Test 4: Mitjana de la segons columna\n");
        System.out.println("Candidats:\n- 2\n- 0\n- 1\n");
        System.out.println("Esperat: 0 (la primera)\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 1;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaQNOMock.getResposta())
                .thenReturn(2)
                .thenReturn(0)
                .thenReturn(1);

        RespostaQualitativaNoOrdenada resposta = preguntaQNO.mitjana(punts,index);
        int expected = 0;

        assertNotNull(resposta);
        System.out.println("Resultat: " + resposta.getResposta() + "\n");
        assertEquals(expected, (int)resposta.getResposta());
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbUnNul() {
        System.out.println("Test 5: Arreglar un valor null opcional\n");
        System.out.println("Candidats:\n- 2\n- 1\n- null\n");
        System.out.println("Candidat 3 esperat: 1\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaQNOMock.getResposta())
                .thenReturn(2)
                .thenReturn(1);

        RespostaQualitativaNoOrdenada[] saved = new RespostaQualitativaNoOrdenada[1];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));

        preguntaQNO.arreglarOpcionalsNuls(punts,index);

        int expected = 1;

        assertNotNull(saved[0]);
        System.out.println("Candidat 3 final: " + saved[0].getResposta() + "\n");
        assertEquals(expected, (int)saved[0].getResposta());
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbVarisNuls() {
        System.out.println("Test 6: Arreglar mes d'un valor null opcional\n");
        System.out.println("Candidats:\n- 2\n- null\n- null\n");
        System.out.println("Candidats esperats: 2\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaQNOMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaQNOMock.getResposta()).thenReturn(2);

        RespostaQualitativaNoOrdenada[] saved = new RespostaQualitativaNoOrdenada[2];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));

        preguntaQNO.arreglarOpcionalsNuls(punts,index);

        int expected = 2;

        System.out.println("Candidats finals:\n");
        for (RespostaQualitativaNoOrdenada resposta : saved) {
            assertNotNull(resposta);
            System.out.println(resposta.getResposta());
            assertEquals(expected, (int)resposta.getResposta());
        }
        System.out.println();
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbTotNuls() {
        System.out.println("Test 7: Arreglar tots els valor nulls opcionals\n");
        System.out.println("Candidats:\n- null\n- null\n- null\n");
        System.out.println("Candidats esperats: 0\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(null);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        RespostaQualitativaNoOrdenada[] saved = new RespostaQualitativaNoOrdenada[3];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock1).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[2] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaQualitativaNoOrdenada.class));

        preguntaQNO.arreglarOpcionalsNuls(punts,index);

        int expected = 0;

        System.out.println("Candidats finals:");
        for (RespostaQualitativaNoOrdenada resposta : saved) {
            assertNotNull(resposta);
            System.out.println(resposta.getResposta());
            assertEquals(expected, (int)resposta.getResposta());
        }
        System.out.println();
    }
}