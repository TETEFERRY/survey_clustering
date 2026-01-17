package test.pregunta;

import classes.persona.Persona;
import classes.pregunta.PreguntaMultipleChoice;
import classes.resposta.RespostaMultipleChoice;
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
public class PreguntaMultipleChoiceTest {

    @Mock
    private RespostaMultipleChoice respostaMCMock;

    @Mock
    private RespostaUsuari respostaMock1;
    @Mock
    private RespostaUsuari respostaMock2;
    @Mock
    private RespostaUsuari respostaMock3;

    private PreguntaMultipleChoice preguntaMC;

    @Before
    public void setUp() {
        preguntaMC = new PreguntaMultipleChoice("Pregunta test", true);
        preguntaMC.afegirPossibilitat("Resposta1");
        preguntaMC.afegirPossibilitat("Resposta2");
        preguntaMC.afegirPossibilitat("Resposta3");
    }

    @Test
    public void mitjanaSensePunts() {
        System.out.println("Test 1: Mitjana sense punts\n");
        System.out.println("Candidats:\n");
        System.out.println("Esperat: [0]\n");
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        RespostaMultipleChoice resultat = preguntaMC.mitjana(punts,0);
        ArrayList<Integer> expected = new ArrayList<>();
        expected.add(0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(expected, resultat.getResposta());
    }

    @Test
    public void mitjanaAmbValorsDiferents() {
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        array1.add(0);
        ArrayList<Integer> array2 = new ArrayList<>();
        array2.add(0);
        array2.add(1);
        ArrayList<Integer> array3 = new ArrayList<>();
        array3.add(0);
        array3.add(1);
        array3.add(2);

        System.out.println("Test 2: Mitjana amb punts diferents\n");
        System.out.println("Candidats:\n" + array1 + "\n" + array2 + "\n" + array3 + "\n");
        System.out.println("Esperat: [0, 1]\n");

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMCMock.getResposta())
                .thenReturn(array1)
                .thenReturn(array2)
                .thenReturn(array3);

        RespostaMultipleChoice resultat = preguntaMC.mitjana(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();
        nouArray.add(0);
        nouArray.add(1);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(nouArray, resultat.getResposta());
    }

    @Test
    public void mitjanaAmbElsMateixosValors() {
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        array1.add(0);
        array1.add(2);
        ArrayList<Integer> array2 = new ArrayList<>();
        array2.add(0);
        array2.add(2);
        ArrayList<Integer> array3 = new ArrayList<>();
        array3.add(0);
        array3.add(2);

        int index = 0;

        System.out.println("Test 3: Mitjana amb els mateixos valors\n");
        System.out.println("Candidats:\n" + array1 + "\n" + array2 + "\n" + array3 + "\n");
        System.out.println("Esperat: [0, 2]\n");

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMCMock.getResposta())
                .thenReturn(array1)
                .thenReturn(array2)
                .thenReturn(array3);

        RespostaMultipleChoice resultat = preguntaMC.mitjana(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();
        nouArray.add(0);
        nouArray.add(2);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(nouArray, resultat.getResposta());
    }

    @Test
    public void mitjanaAmbPuntsSenseValor() {
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        ArrayList<Integer> array2 = new ArrayList<>();
        ArrayList<Integer> array3 = new ArrayList<>();

        System.out.println("Test 4: Mitjana amb punts pero sense valors\n");
        System.out.println("Candidats:\n" + array1 + "\n" + array2 + "\n" + array3 + "\n");
        System.out.println("Esperat: []\n");

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMCMock.getResposta())
                .thenReturn(array1)
                .thenReturn(array2)
                .thenReturn(array3);

        RespostaMultipleChoice resultat = preguntaMC.mitjana(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(nouArray, resultat.getResposta());
    }

    @Test
    public void mitjanaSegonaColumnaCorrecta() {
        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        ArrayList<Integer> array2 = new ArrayList<>();
        array2.add(1);
        array2.add(2);
        ArrayList<Integer> array3 = new ArrayList<>();
        array3.add(2);

        System.out.println("Test 5: Mitjana de la segona columna\n");
        System.out.println("Candidats:\n" + array1 + "\n" + array2 + "\n" + array3 + "\n");
        System.out.println("Esperat: [2]\n");

        int index = 1;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMCMock.getResposta())
                .thenReturn(array1)
                .thenReturn(array2)
                .thenReturn(array3);

        RespostaMultipleChoice resultat = preguntaMC.mitjana(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();
        nouArray.add(2);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(nouArray, resultat.getResposta());
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbUnNul() {
        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        array1.add(1);
        ArrayList<Integer> array2 = new ArrayList<>();
        array2.add(0);
        array2.add(1);

        System.out.println("Test 6: Arreglar un opcional null\n");
        System.out.println("Candidats:\n" + array1 + "\n" + array2 + "\n" + "null\n");
        System.out.println("Candidat 3 esperat: [1]\n");

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaMCMock.getResposta())
                .thenReturn(array1)
                .thenReturn(array2);

        RespostaMultipleChoice[] saved = new RespostaMultipleChoice[1];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));

        preguntaMC.arreglarOpcionalsNuls(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();
        nouArray.add(1);

        assertNotNull(saved[0]);
        System.out.println("Candidat 3: " + saved[0].getResposta() + "\n");
        assertEquals(nouArray, saved[0].getResposta());
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbVarisNuls() {
        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        ArrayList<Integer> array1 = new ArrayList<>();
        array1.add(1);

        System.out.println("Test 7: Arreglar mes d'un null\n");
        System.out.println("Candidats:\n" + array1 + "\n" + "null\n" + "null\n");
        System.out.println("Candidats esperats: " + array1 + "\n");

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaMCMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaMCMock.getResposta()).thenReturn(array1);

        RespostaMultipleChoice[] saved = new RespostaMultipleChoice[2];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));

        preguntaMC.arreglarOpcionalsNuls(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();
        nouArray.add(1);

        System.out.println("Candidats finals:");
        for (RespostaMultipleChoice resposta : saved) {
            assertNotNull(resposta);
            System.out.println(resposta.getResposta());
            assertEquals(nouArray, resposta.getResposta());
        }
        System.out.println();
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbTotNuls() {
        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        System.out.println("Test 8: Arreglar tots els valors sent null\n");
        System.out.println("Candidats:\n" + null + "\n" + null + "\n" + null + "\n");
        System.out.println("Candidats esperats: []\n");

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(null);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        RespostaMultipleChoice[] saved = new RespostaMultipleChoice[3];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock1).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[2] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaMultipleChoice.class));

        preguntaMC.arreglarOpcionalsNuls(punts,index);

        ArrayList<Integer> nouArray = new ArrayList<>();

        System.out.println("Candidats finals:\n");
        for (RespostaMultipleChoice resposta : saved) {
            assertNotNull(resposta);
            System.out.println(resposta.getResposta());
            assertEquals(nouArray, resposta.getResposta());
        }
        System.out.println();
    }
}