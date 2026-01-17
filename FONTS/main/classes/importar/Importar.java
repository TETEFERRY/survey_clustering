package classes.importar;

import classes.enquesta.Enquesta;
import classes.contrassenya.Contrasenya;
import classes.persona.Admin;
import classes.persona.Persona;
import classes.pregunta.*;
import classes.resposta.RespostaLliure;
import classes.respostaUsuari.RespostaUsuari;
import classes.resposta.RespostaNumerica;
import classes.resposta.RespostaQualitativaNoOrdenada;
import classes.resposta.RespostaQualitativaOrdenada;
import classes.resposta.RespostaMultipleChoice;
import controladors.ControladorPersistencia;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.*;

/**
 * @class Importar
 * @brief Importar (Singleton)
 *
 *        Els métodes transformen de String a objecte. Obté els Strings cridant al controlador de Persistencia.
 *
 * @author Mario Cid
 */

public class Importar {
    /** Instància única de controlador de persistencia */
    private static ControladorPersistencia controladorP;
    /**
     * Instància única per al singleton
     */
    private static Importar instance = null;

    /**
     * @brief Constructora privada per evitar instanciació externa
     */
    private Importar() {
        controladorP = ControladorPersistencia.getInstance();
    }

    /**
     * @return La instància de la classe importar
     * @brief Obté l'única instància de la classe importar
     */

    public static Importar getInstance() {
        if (instance == null) {
            instance = new Importar();
        }
        return instance;
    }

    /**
     * @param id Nom de l'enquesta.
     * @param creador Persona que importa l'enquesta.
     * @return Enquesta importada del archiu id.csv.
     * @brief Pasa la informació de String a una nova Enquesta.
     *
     */

    public Enquesta importarEnquesta(String id, Persona creador) {
        Enquesta e = null;
            String enquesta = controladorP.importarEnquesta(id);
            String[] lineas = enquesta.split("\n");
            e = new Enquesta(creador, id);
            if (lineas.length==1 && lineas[0].equals("")) return e;
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i];
                String[] pregunta = linea.split(";", -1);
                if (pregunta.length < 3)
                    throw new IllegalArgumentException("CSV en mal format");
                String tipus = pregunta[0];
                String enunciat = pregunta[1];
                boolean op = pregunta[2].equals("opcional");

                switch (tipus) {
                    case "Numerica": {
                        PreguntaNumerica preg = new PreguntaNumerica(enunciat, op);
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "Lliure": {
                        PreguntaLliure preg = new PreguntaLliure(enunciat, op);
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "MultipleChoice": {
                        PreguntaMultipleChoice preg = new PreguntaMultipleChoice(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "QualitativaOrdenada": {
                        PreguntaQualitativaOrdenada preg = new PreguntaQualitativaOrdenada(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "QualitativaNoOrdenada": {
                        PreguntaQualitativaNoOrdenada preg = new PreguntaQualitativaNoOrdenada(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }
                    default:
                        throw new IllegalArgumentException("CSV en mal format");
                }
            }
        return e;
    }


    /**
     * @param id Nom de l'enquesta.
     * @param creador Persona que importa l'enquesta.
     * @brief Pasa la informació de String a una nova Enquesta.
     * @pre Existeix una enquesta guardada en la carpeta de usuari del creador amb el nom id.
     * @post Es crea una enquesta amb la informació de l'enquesta guardada
     *
     */
    public Enquesta loadEnquesta(String id, Persona creador) {
        Enquesta e = null;
            String enquesta = controladorP.loadEnquesta(id, creador.getNom());
            String[] lineas = enquesta.split("\n");
            e = new Enquesta(creador, id);
            if (lineas.length==1 && lineas[0].equals("")) return e;
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i];
                String[] pregunta = linea.split(";", -1);
                if (pregunta.length < 3)
                    throw new IllegalArgumentException("CSV en mal format");
                String tipus = pregunta[0];
                String enunciat = pregunta[1];
                boolean op = pregunta[2].equals("opcional");

                switch (tipus) {
                    case "Numerica": {
                        PreguntaNumerica preg = new PreguntaNumerica(enunciat, op);
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "Lliure": {
                        PreguntaLliure preg = new PreguntaLliure(enunciat, op);
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "MultipleChoice": {
                        PreguntaMultipleChoice preg = new PreguntaMultipleChoice(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "QualitativaOrdenada": {
                        PreguntaQualitativaOrdenada preg = new PreguntaQualitativaOrdenada(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }

                    case "QualitativaNoOrdenada": {
                        PreguntaQualitativaNoOrdenada preg = new PreguntaQualitativaNoOrdenada(enunciat, op);
                        for (int j = 3; j < pregunta.length; ++j) {
                            preg.afegirPossibilitat(pregunta[j]);
                        }
                        e.afegir_pregunta(preg);
                        break;
                    }
                    default:
                        throw new IllegalArgumentException("CSV en mal format");
                }
            }
        return e;
    }

    /**
     * @param e Enquesta a la que es vol importar respostes.
     * @param usuarios Mapa de usuaris registrats
     * @brief afegeix a l'enquesta les respostes.
     * @pre L'enquesta té nom y preguntes
     * @post L'enquesta té afegides les respostes guardades.
     */
    public void importRespostes(Enquesta e, HashMap<String,Persona> usuarios) {
            String respostes = controladorP.importarRespostes(e.getId());
            String linea;
            String[] lineas = respostes.split("\n");
            if (lineas.length==1 && lineas[0].equals("")) return;
            for (int k = 0; k < lineas.length; k++) {
                linea = lineas[k];
                String[] resposta = linea.split(";", -1);
                if (resposta.length != e.getNumeroPreguntes() + 1)
                    throw new IllegalArgumentException("CSV en mal format");
                String usuari = resposta[0];
                if (!usuarios.containsKey(usuari)) throw new IllegalArgumentException("Usuario no encontrado " +  usuari);
                RespostaUsuari r = new RespostaUsuari(usuarios.get(usuari));

                int i = 1;
                for (Pregunta p : e.obtenirPreguntes()) {
                    if (resposta[i] == "" && p.esOpcional()) {
                        r.afegirRespostaUsuari(null);
                        ++i;
                        continue;
                    } else if (resposta[i] == "" && !p.esOpcional())
                        throw new IllegalArgumentException("Hi ha una resposta olbigatoria sense contestar");

                    if (p instanceof PreguntaLliure) {
                        RespostaLliure l = new RespostaLliure();
                        l.setResposta(resposta[i]);
                        r.afegirRespostaUsuari(l);

                    } else if (p instanceof PreguntaNumerica) {
                        RespostaNumerica l = new RespostaNumerica((PreguntaNumerica) p);
                        l.setResposta(Double.parseDouble(resposta[i]));
                        r.afegirRespostaUsuari(l);

                    } else if (p instanceof PreguntaQualitativaNoOrdenada) {
                        PreguntaQualitativaNoOrdenada pqno = (PreguntaQualitativaNoOrdenada) p;
                        ArrayList<String> possibilitats = pqno.getPossibilitats();
                        RespostaQualitativaNoOrdenada l = new RespostaQualitativaNoOrdenada(possibilitats.size());
                        boolean found = false;

                        for (int j = 0; j < possibilitats.size(); j++) {
                            if (possibilitats.get(j).equals(resposta[i])) {
                                l.setResposta(j);
                                found = true;
                                break;
                            }
                        }
                        if (!found)
                            throw new IllegalArgumentException(
                                    "Una resposta no forma part de les possibles de la pregunta");
                        r.afegirRespostaUsuari(l);

                    } else if (p instanceof PreguntaQualitativaOrdenada) {
                        PreguntaQualitativaOrdenada pqo = (PreguntaQualitativaOrdenada) p;
                        ArrayList<String> possibilitats = pqo.getPossibilitats();
                        RespostaQualitativaOrdenada l = new RespostaQualitativaOrdenada(possibilitats.size());
                        boolean found = false;

                        for (int j = 0; j < possibilitats.size(); j++) {
                            if (possibilitats.get(j).equals(resposta[i])) {
                                l.setResposta(j);
                                found = true;
                                break;
                            }
                        }
                        if (!found)
                            throw new IllegalArgumentException(
                                    "Una resposta no forma part de les possibles de la pregunta");
                        r.afegirRespostaUsuari(l);

                    } else if (p instanceof PreguntaMultipleChoice) {
                        String[] aux = resposta[i].split(",", -1);
                        PreguntaMultipleChoice pmc = (PreguntaMultipleChoice) p;
                        ArrayList<String> possibilitats = pmc.getPossibilitats();
                        RespostaMultipleChoice l = new RespostaMultipleChoice(possibilitats.size());

                        for (String s : aux) {
                            boolean found = false;
                            for (int j = 0; j < possibilitats.size(); j++) {
                                if (s.equals(possibilitats.get(j))) {
                                    l.afegirResposta(j);
                                    found = true;
                                    break;
                                }
                            }
                            if (!found)
                                throw new IllegalArgumentException(
                                        "Una resposta no forma part de les possibles de la pregunta");
                        }
                        r.afegirRespostaUsuari(l);
                    }
                    ++i;
                }
                e.afegir_resposta(r);
            }
    }
    /**
     * @brief Crea el mapa de usuaris registrats amb els usuaris guardats.
     * @post El mapa té tots els usuaris registrats anteriorment.
     */
    public HashMap<String, Persona> importUsers() {
        HashMap<String, Persona> map = new HashMap<String, Persona>();
            String[] usuaris = controladorP.importarUsers().split("\n");
            for (String u : usuaris) {
                String[] aux = u.split(";", -1);
                byte[] contra = Base64.getDecoder().decode(aux[1]);
                byte[] salt = Base64.getDecoder().decode(aux[2]);
                if (aux[0].equals("admin")) {
                    Admin p = new Admin(aux[0], contra, salt);
                    map.put(aux[0], p);
                }
                else {
                    Persona p = new Persona(aux[0], contra, salt);
                    map.put(aux[0], p);
                }

            }
        return map;
    }
}
