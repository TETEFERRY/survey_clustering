package test.pregunta;

import classes.persona.Persona;
import classes.pregunta.PreguntaNumerica;
import classes.resposta.RespostaNumerica;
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
public class PreguntaNumericaTest {

    @Mock
    private RespostaNumerica respostaNumericaMock;

    @Mock
    private RespostaUsuari respostaMock1;
    @Mock
    private RespostaUsuari respostaMock2;
    @Mock
    private RespostaUsuari respostaMock3;

    private PreguntaNumerica preguntaNumerica;

    @Before
    public void setUp() {
        preguntaNumerica = new PreguntaNumerica("Pregunta test", true);
    }

    @Test
    public void mitjanaSensePunts() {
        System.out.println("Test 1: Mitjana sense punts\n");
        System.out.println("Candidats:\n");
        System.out.println("Esperat: 0\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        RespostaNumerica resultat = preguntaNumerica.mitjana(punts,0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(0.0d, resultat.getResposta(), 0.000001);
    }

    @Test
    public void mitjanaAmbPuntsValids() {
        System.out.println("Test 2: Mitjana amb punts diferents\n");
        System.out.println("Candidats:\n- " + 1.0 + "\n- " + 3.0 + "\n- " + 5.0 + "\n");
        System.out.println("Esperat: 3.0\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        Mockito.when(respostaMock1.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock3.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaNumericaMock.getResposta())
                .thenReturn(1.0)
                .thenReturn(3.0)
                .thenReturn(5.0);

        RespostaNumerica resultat = preguntaNumerica.mitjana(punts,0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(3.0d, resultat.getResposta(),0.000001);
    }

    @Test
    public void mitjanaAmbNegatius() {
        System.out.println("Test 3: Mitjana amb algun valor negatiu\n");
        System.out.println("Candidats:\n- " + -8.4 + "\n- " + 3.0 + "\n- " + 1.2 + "\n");
        System.out.println("Esperat: -1.4\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        Mockito.when(respostaMock1.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock3.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaNumericaMock.getResposta())
                .thenReturn(-8.4)
                .thenReturn(3.0)
                .thenReturn(1.2);

        RespostaNumerica resultat = preguntaNumerica.mitjana(punts,0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(-1.4d, resultat.getResposta(),0.000001);
    }

    @Test
    public void mitjanaAmbZeros() {
        System.out.println("Test 4: Mitjana amb zeros\n");
        System.out.println("Candidats:\n- 0.0\n- 3.0\n- 0.0\n");
        System.out.println("Esperat: 1.0\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        Mockito.when(respostaMock1.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock3.get(0)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaNumericaMock.getResposta())
                .thenReturn(0.0)
                .thenReturn(3.0)
                .thenReturn(0.0);

        RespostaNumerica resultat = preguntaNumerica.mitjana(punts,0);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(1.0d, resultat.getResposta(),0.000001);
    }

    @Test
    public void mitjanaSegonaColumnaCorrecta() {
        System.out.println("Test 5: Mitjana de la segons columna\n");
        System.out.println("Candidats:\n- -1.4\n- 0.0\n- 0.2\n");
        System.out.println("Esperat: -0.4\n");

        ArrayList<RespostaUsuari> punts = new ArrayList<>();
        punts.add(respostaMock1);
        punts.add(respostaMock2);
        punts.add(respostaMock3);

        Mockito.when(respostaMock1.get(1)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(1)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock3.get(1)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaNumericaMock.getResposta())
                .thenReturn(-1.4)
                .thenReturn(0.0)
                .thenReturn(0.2);

        RespostaNumerica resultat = preguntaNumerica.mitjana(punts,1);

        assertNotNull(resultat);
        System.out.println("Resultat: " + resultat.getResposta() + "\n");
        assertEquals(-0.4d, resultat.getResposta(),0.000001);
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbUnNul() {
        System.out.println("Test 6: Arreglar un valor null opcional\n");
        System.out.println("Candidats:\n- 2.8\n- 1.3\n- null\n");
        System.out.println("Candidat 3 esperat: 2.05\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaNumericaMock.getResposta())
                .thenReturn(2.8)
                .thenReturn(1.3);

        RespostaNumerica[] saved = new RespostaNumerica[1];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));

        preguntaNumerica.arreglarOpcionalsNuls(punts,index);

        assertNotNull(saved[0]);
        System.out.println("Candidat 3 final: " + saved[0].getResposta() + "\n");
        assertEquals(2.05d, saved[0].getResposta(),0.000001);
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbVarisNuls() {
        System.out.println("Test 7: Arreglar mes d'un valor null opcional\n");
        System.out.println("Candidats:\n- 2.8\n- null\n- null\n");
        System.out.println("Candidats esperats: 2.8\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(respostaNumericaMock);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);
        Mockito.when(respostaNumericaMock.getResposta()).thenReturn(2.8);

        RespostaNumerica[] saved = new RespostaNumerica[2];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));

        preguntaNumerica.arreglarOpcionalsNuls(punts,index);

        System.out.println("Candidats finals:\n");
        for (RespostaNumerica respostaNumerica : saved) {
            assertNotNull(respostaNumerica);
            System.out.println(respostaNumerica.getResposta());
            assertEquals(2.8, respostaNumerica.getResposta(),0.000001);
        }
        System.out.println();
    }

    @Test
    public void arreglarOpcionalsNulsFuncionaAmbTotNuls() {
        System.out.println("Test 8: Arreglar tots els valor nulls opcionals\n");
        System.out.println("Candidats:\n- null\n- null\n- null\n");
        System.out.println("Candidats esperats: 0.0\n");

        HashMap<Persona,RespostaUsuari> punts = new HashMap<>();
        punts.put(new Persona("juan",null,null),respostaMock1);
        punts.put(new Persona("paco",null,null),respostaMock2);
        punts.put(new Persona("rigoberto",null,null),respostaMock3);

        int index = 0;

        Mockito.when(respostaMock1.get(index)).thenReturn(null);
        Mockito.when(respostaMock2.get(index)).thenReturn(null);
        Mockito.when(respostaMock3.get(index)).thenReturn(null);

        RespostaNumerica[] saved = new RespostaNumerica[3];
        Mockito.doAnswer(invocationOnMock -> {
            saved[0] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock1).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[1] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock2).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));
        Mockito.doAnswer(invocationOnMock -> {
            saved[2] = invocationOnMock.getArgument(1);
            return null;
        }).when(respostaMock3).modificarResposta(Mockito.eq(index),Mockito.any(RespostaNumerica.class));

        preguntaNumerica.arreglarOpcionalsNuls(punts,index);

        System.out.println("Candidats finals:");
        for (RespostaNumerica respostaNumerica : saved) {
            assertNotNull(respostaNumerica);
            System.out.println(respostaNumerica.getResposta());
            assertEquals(0.0, respostaNumerica.getResposta(),0.000001);
        }
        System.out.println();
    }
}