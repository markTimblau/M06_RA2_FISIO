package com.fisiofino;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fisiofino.model.Disease;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

/**
 * Llegeix un XML amb DOM i en mostra el contingut sense conèixer-ne l'estructura.
 *
 * Important: amb DOM, builder.parse() llegeix TOT el fitxer i construeix l'arbre
 * sencer en memòria. Només després el recorrem i el mostrem.
 */
public class LectorXML {
    static Pacient p;

    static MalaltiaPacient mp;

    public static List<Pacient> llegirPacients(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
            Document doc = obtenirDocument(entradaXML);
            Element arrel = doc.getDocumentElement();
            List<Pacient> pacients = new ArrayList<>();

            p = null;
            mp = null;
            // Comencem el recorregut recursiu per l'arrel, al nivell 0
            recorrer(arrel, 0,pacients,new ArrayList<>());
            return pacients;
    }

    public static List<MalaltiaPacient> llegirMalalties(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
            Document doc = obtenirDocument(entradaXML);
            Element arrel = doc.getDocumentElement();
            List<MalaltiaPacient> malalties = new ArrayList<>();

            p = null;
            mp = null;
            // Comencem el recorregut recursiu per l'arrel, al nivell 0
            recorrer(arrel, 0,new ArrayList<>(),malalties);
            return malalties;
    }

    public static List<Disease> llegirDiseases(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
        Document doc = obtenirDocument(entradaXML);
        NodeList codis = doc.getElementsByTagName("code");
        Map<String, Disease> diseases = new LinkedHashMap<>();

        for (int i = 0; i < codis.getLength(); i++) {
            Element codi = (Element) codis.item(i);
            if ("SNOMED-CT".equals(codi.getAttribute("codeSystem"))) {
                String snomedCode = codi.getAttribute("code");
                String nom = codi.getTextContent().trim();
                if (!snomedCode.isEmpty() && !nom.isEmpty()) {
                    diseases.putIfAbsent(snomedCode, new Disease(snomedCode, nom));
                }
            }
        }

        return new ArrayList<>(diseases.values());
    }

    /**
     * Carrega el fitxer XML (Path de NIO) i retorna l'arbre DOM.
     * parse() no accepta un Path, per això li passem un InputStream de NIO.
     */
    public static Document obtenirDocument(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

        try (InputStream is = Files.newInputStream(entradaXML)) {
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();   // fusiona nodes de text adjacents
            return doc;
        }
    }

    /**
     * Recorre recursivament l'arbre a partir d'un node.
     *  - Cas base 1: el node no és un element (text de la indentació) -> no fem res.
     *  - Cas base 2: element fulla (només conté text) -> el mostrem i tornem.
     *  - Cas recursiu: element pare -> el mostrem i explorem els seus fills.
     *
     * node:   node que estem visitant
     * nivell: profunditat dins l'arbre (0 = arrel, 1 = registres com <alumne>..., 
     *                                   2 = registres com <nom>)
     */
    public static void recorrer(Node node, int nivell, List<Pacient> pacients, List<MalaltiaPacient> malPacients) {
        
        // Cas base 1: només tractem elements; els nodes de text de la indentació s'ignoren
        if (node.getNodeType() != Node.ELEMENT_NODE) return;

        // Llegim les dades de contacte emmagatzemades a l'atribut value.
        NamedNodeMap atributs = node.getAttributes();
        if (node.getNodeName().equals("telecom") && p != null) {
            Node value = atributs.getNamedItem("value");
            if (value != null) {
                String contacte = value.getNodeValue();
                if (contacte.startsWith("tel:")) {
                    p.setTelephone(contacte.substring(4));
                } else if (contacte.startsWith("mailto:")) {
                    p.setEmail(contacte.substring(7));
                }
            }
        }
 
        // Cas base 2: element fulla (nom, cognoms...) -> mostrem nom i text a la mateixa línia
        if (esFulla(node)) {
            if (p != null && node.getNodeName().equals("given")) {
                p.setGivenName(node.getTextContent().trim());
            } 
            if (p != null && node.getNodeName().equals("family")) {
                p.setFamilyName(node.getTextContent().trim());
            }
            if (p != null && node.getNodeName().equals("dni")) {
                p.setNif(node.getTextContent().trim());
            }
            if (p != null && node.getNodeName().equals("birthTime")) {
                Node value = node.getAttributes().getNamedItem("value");
                if (value != null) {
                    p.setBirthDate(LocalDate.parse(value.getNodeValue(), DateTimeFormatter.BASIC_ISO_DATE));
                }
            }
            if (p != null && node.getNodeName().equals("administrativeGenderCode")) {
                Node code = node.getAttributes().getNamedItem("code");
                if (code != null) {
                    p.setGender(code.getNodeValue());
                }
            }
            if (p != null && node.getNodeName().equals("postalCode")) {
                p.setPostalCode(node.getTextContent().trim());
            }
            if (p != null && node.getNodeName().equals("city")) {
                p.setCity(node.getTextContent().trim());
            }
            if (p != null && node.getNodeName().equals("streetAddressLine")) {
                p.setAddress(node.getTextContent().trim());
            }
            if (p != null && node.getNodeName().equals("country")) {
                p.setCountry(node.getTextContent().trim());
            }

            if (mp != null && node.getNodeName().equals("status")) {
                mp.setStatus(node.getTextContent().trim());
            }
            if (node.getNodeName().equals("code") && mp != null) {
                Node codeSystem = node.getAttributes().getNamedItem("codeSystem");
                Node code = node.getAttributes().getNamedItem("code");
                if (codeSystem != null && code != null
                        && codeSystem.getNodeValue().equals("SNOMED-CT")) {
                    mp.setSnomed_code(code.getNodeValue());
                }
            }
            return;
        /****************** HAS DE COMPLETAR EL CODI ********************/
        }

        if (node.getNodeName().equals("treatment") && mp != null) {
            afegirTractament((Element) node);
        }

        // Element pare significa que creem un nou pacient
        if (nivell == 1) {
            p = new Pacient();
        } 

        if (node.getNodeName().equals("problem")) {
            mp = new MalaltiaPacient();
            if (p != null) {
                mp.setDniPacient(p.getNif());
            }
        }

        // Cas recursiu: explorem els fills un nivell més avall
        NodeList fills = node.getChildNodes();
        for (int i = 0; i < fills.getLength(); i++) {
            recorrer(fills.item(i), nivell + 1,pacients,malPacients);
        }

        if (node.getNodeName().equals("problem")) {
            malPacients.add(mp);
            mp = null;
        }
        if (nivell == 1) {
            pacients.add(p);
            p = null;
        }
    }

    private static void afegirTractament(Element node) {
        StringJoiner tractament = new StringJoiner(" ");
        NodeList medicaments = node.getElementsByTagName("medication");
        if (medicaments.getLength() > 0) {
            String nom = medicaments.item(0).getTextContent().trim();
            if (!nom.isEmpty()) {
                tractament.add(nom);
            }
        }

        NodeList dosis = node.getElementsByTagName("dose");
        if (dosis.getLength() > 0) {
            Element dosi = (Element) dosis.item(0);
            String valor = dosi.getAttribute("value").trim();
            String unitat = dosi.getAttribute("unit").trim();
            if (!valor.isEmpty()) {
                tractament.add(valor + (unitat.isEmpty() ? "" : " " + unitat));
            }
        }

        NodeList frequencies = node.getElementsByTagName("frequency");
        if (frequencies.getLength() > 0) {
            String frequencia = frequencies.item(0).getTextContent().trim();
            if (!frequencia.isEmpty()) {
                tractament.add(frequencia);
            }
        }

        if (tractament.length() > 0) {
            String tractamentsAnteriors = mp.getTreatment();
            mp.setTreatment(tractamentsAnteriors == null || tractamentsAnteriors.isBlank()
                    ? tractament.toString()
                    : tractamentsAnteriors + "; " + tractament);
        }
    }

    /**
     * Un element és fulla si no té cap fill de tipus element (només text, o res).
     * Atenció: un element buit també es considera fulla.
     */
    static boolean esFulla(Node node) {
        NodeList fills = node.getChildNodes();
        for (int i = 0; i < fills.getLength(); i++) {
            if (fills.item(i).getNodeType() == Node.ELEMENT_NODE) return false;
        }
        return true;
    }
}
