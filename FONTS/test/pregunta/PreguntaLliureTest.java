package test.pregunta;

import classes.persona.Persona;
import classes.pregunta.PreguntaLliure;
import classes.resposta.RespostaLliure;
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
public class PreguntaLliureTest {
    @Mock
    private RespostaLliure respostaLliureMock1;
    @Mock
    private RespostaLliure respostaLliureMock2;
    @Mock
    private RespostaLliure respostaLliureMock3;

    @Mock
    private RespostaUsuari respostaMock1;
    @Mock
    private RespostaUsuari respostaMock2;
    @Mock
    private RespostaUsuari respostaMock3;

    private PreguntaLliure preguntaLliure;

    @Before
    public void setUp() {
        preguntaLliure = new PreguntaLliure("Pregunta test", true);
    }

    @Test
    public void mitjanaSensePunts() {
        System.out.println("Test 1: Mitjana sense punts\n");
        System.out.println("Candidats:\n");
        System.out.println("Esperat: \n");
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        RespostaLliure resultat = preguntaLliure.mitjana(punts,0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals("", resultat.getResposta());
    }

    @Test
    public void mitjanaAmbStringsSimilars() {
        System.out.println("Test 2: Mitjana amb strings similars\n");
        System.out.println("Candidats:\n- resposta1\n- resposta2\n- resposta3\n");
        System.out.println("Esperat: resposta1\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaLliureMock2);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaLliureMock3);

        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");
        Mockito.when(respostaLliureMock2.getResposta()).thenReturn("resposta2");
        Mockito.when(respostaLliureMock3.getResposta()).thenReturn("resposta3");

        Mockito.when(respostaLliureMock1.distancia(Mockito.any())).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(Mockito.any())).thenReturn(1.0);
        Mockito.when(respostaLliureMock3.distancia(Mockito.any())).thenReturn(1.0);

        RespostaLliure resultat = preguntaLliure.mitjana(punts,index);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals("resposta1", resultat.getResposta());
    }

    @Test
    public void mitjanaAmbStringsNotablementDiferents() {
        System.out.println("Test 3: Mitjana amb strings diferents\n");
        System.out.println("Candidats:\n- resposta1\n- answer2\n- answer3\n");
        System.out.println("Esperat: answer2\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaLliureMock2);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaLliureMock3);

        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");
        Mockito.when(respostaLliureMock2.getResposta()).thenReturn("answer2");
        Mockito.when(respostaLliureMock3.getResposta()).thenReturn("answer3");

        Mockito.when(respostaLliureMock1.distancia(respostaLliureMock2)).thenReturn(1.0);
        Mockito.when(respostaLliureMock1.distancia(respostaLliureMock3)).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(respostaLliureMock1)).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(respostaLliureMock3)).thenReturn(0.125);
        Mockito.when(respostaLliureMock3.distancia(respostaLliureMock1)).thenReturn(1.0);
        Mockito.when(respostaLliureMock3.distancia(respostaLliureMock2)).thenReturn(0.125);

        RespostaLliure resultat = preguntaLliure.mitjana(punts,index);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals("answer2", resultat.getResposta());
    }

    @Test
    public void mitjanaAmbTotsElsStringsDiferents() {
        System.out.println("Test 4: Mitjana amb tots els strings diferents\n");
        System.out.println("Candidats:\n- resposta1\n- answer2\n- resultat\n");
        System.out.println("Esperat: resultat\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaLliureMock2);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaLliureMock3);

        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");
        Mockito.when(respostaLliureMock2.getResposta()).thenReturn("answer2");
        Mockito.when(respostaLliureMock3.getResposta()).thenReturn("resultat");

        Mockito.when(respostaLliureMock1.distancia(respostaLliureMock2)).thenReturn(1.0);
        Mockito.when(respostaLliureMock1.distancia(respostaLliureMock3)).thenReturn(0.5);
        Mockito.when(respostaLliureMock2.distancia(respostaLliureMock1)).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(respostaLliureMock3)).thenReturn(0.875);
        Mockito.when(respostaLliureMock3.distancia(respostaLliureMock1)).thenReturn(0.5);
        Mockito.when(respostaLliureMock3.distancia(respostaLliureMock2)).thenReturn(0.875);

        RespostaLliure resultat = preguntaLliure.mitjana(punts,index);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals("resultat", resultat.getResposta());
    }

    @Test
    public void mitjanaSegonaColumnaCorrecta() {
        System.out.println("Test 5: Mitjana a la segona columna\n");
        System.out.println("Candidats:\n- resposta1\n- answer2\n- answer3\n");
        System.out.println("Esperat: resposta1\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        int index = 1;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaLliureMock2);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaLliureMock3);

        Mockito.when(respostaLliureMock2.getResposta()).thenReturn("resposta2");
        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");
        Mockito.when(respostaLliureMock3.getResposta()).thenReturn("resposta3");

        Mockito.when(respostaLliureMock3.distancia(Mockito.any())).thenReturn(1.0);
        Mockito.when(respostaLliureMock1.distancia(Mockito.any())).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(Mockito.any())).thenReturn(1.0);

        RespostaLliure resultat = preguntaLliure.mitjana(punts,index);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals("resposta1", resultat.getResposta());
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbUnNul() {
        System.out.println("Test 6: Arreglar un valor null opcional\n");
        System.out.println("Candidats:\n- resposta1\n- resposta2\n- null\n");
        System.out.println("Candidat 3 esperat: resposta1 o resposta2 (els dos estan a la mateixa distancia)\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaLliureMock2);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");
        Mockito.when(respostaLliureMock2.getResposta()).thenReturn("resposta2");

        Mockito.when(respostaLliureMock1.distancia(respostaLliureMock2)).thenReturn(1.0);
        Mockito.when(respostaLliureMock2.distancia(respostaLliureMock1)).thenReturn(1.0);

        RespostaLliure[] saved = new RespostaLliure[1];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));

        preguntaLliure.arreglarOpcionalsNuls(punts,index);

        assertNotNull(saved[0]);
        System.out.println("Candidat 3 final: " + saved[0].getResposta() + "\n");
        assertTrue((saved[0].getResposta().equals("resposta1")) || (saved[0].getResposta().equals("resposta2")));
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbVarisNuls() {
        System.out.println("Test 7: Arreglar mes d'un valor null opcional\n");
        System.out.println("Candidats:\n- resposta1\n- null\n- null\n");
        System.out.println("Candidats esperats: resposta1\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaLliureMock1);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        Mockito.when(respostaLliureMock1.getResposta()).thenReturn("resposta1");

        RespostaLliure[] saved = new RespostaLliure[2];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));

        preguntaLliure.arreglarOpcionalsNuls(punts,index);

        System.out.println("Candidats finals:\n");
        for (RespostaLliure respostaNumerica : saved) {
            assertNotNull(respostaNumerica);
            System.out.println(respostaNumerica.getResposta());
            assertEquals("resposta1", respostaNumerica.getResposta());
        }
        System.out.println();
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbTotNuls() {
        System.out.println("Test 8: Arreglar tots els valor nulls opcionals\n");
        System.out.println("Candidats:\n- null\n- null\n- null\n");
        System.out.println("Candidats esperats: \n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(null);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        RespostaLliure[] saved = new RespostaLliure[3];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock1).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[2] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaLliure.class));

        preguntaLliure.arreglarOpcionalsNuls(punts,index);

        System.out.println("Candidats finals:");
        for (RespostaLliure respostaNumerica : saved) {
            assertNotNull(respostaNumerica);
            System.out.println(respostaNumerica.getResposta());
            assertEquals("", respostaNumerica.getResposta());
        }
        System.out.println();
    }

}