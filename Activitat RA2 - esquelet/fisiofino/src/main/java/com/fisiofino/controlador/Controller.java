package com.fisiofino.controlador;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import com.fisiofino.LectorXML;
import com.fisiofino.database.GestioPacients;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;
import com.fisiofino.model.Disease;
import com.fisiofino.vista.MenuView;

public class Controller {

    private final MenuView vista;
    private final GestioPacients gestiopacients;

    public Controller(MenuView vista, GestioPacients gestiopacients) {
        this.vista = vista;
        this.gestiopacients = gestiopacients;
    }

    public void inicia() {
        vista.mostraBenvinguda();
        boolean sortir = false;

        while (!sortir) {
            vista.MenuOpcions();
            try {
                String opcio = vista.demanaOpcio();
                if (opcio == null) break;

                switch (opcio.toUpperCase()) {
                    case "1": 
                    carregarXml();
                        break;
                    case "2": 
                    consultarInfoPersonal();
                        break;
                    case "3":
                    consultarInfoMedica();
                        break;
                    case "4":
                    consultarAllPacients();
                        break;
                    case "5":
                    modificarEstatMalaltiaPacient();
                        break;
                    case "X": sortir = true;
                        break;
                    default:  vista.mostraError("Opció no vàlida");
                }
            } catch (IOException e) {
                vista.mostraError("Error de lectura: " + e.getMessage());
                sortir = true;
            } catch (Exception e) {
                vista.mostraError(e.toString());
            }
        }
        
        vista.mostraMissatge("Fins aviat!");
    }

    private void modificarEstatMalaltiaPacient() throws IOException, SQLException{
        String dni = demanarValorObligatori(
                "Escriu el DNI/NIE del pacient: ", "Cal introduir un DNI/NIE");
        String codiSnomed = demanarValorObligatori(
                "Escriu el codi snomed de la malaltia: ", "Cal introduir un codi SNOMED");
        String newStatus = demanarValorObligatori(
                "Escriu el nou status de la malaltia: ", "Cal introduir un estat");
        if (dni.isBlank() || codiSnomed.isBlank() || newStatus.isBlank()) {
            return;
        }
        Pacient p = gestiopacients.findBydniNie(dni);
        if (p != null){
            boolean modificat = gestiopacients.updateStatus(p.getIdPatient(), codiSnomed, newStatus);
            if (modificat) {
                vista.mostraMissatge("S'ha actualitzat l'estat de la malaltia.");
            } else {
                vista.mostraMissatge("No s'ha trobat aquesta malaltia per al pacient.");
            }
        } else {
            vista.mostraMissatge("El pacient no existeix.");
        }
    }

    private void consultarAllPacients() throws IOException, SQLException {
        List<Pacient> llistaP = gestiopacients.findAllPacients();
        vista.mostraPacients(llistaP);
    }

    private void consultarInfoMedica() throws IOException, SQLException{
        String dni = demanarDNI();
        if (dni == null || dni.isBlank()) {
            return;
        }
        List<MalaltiaPacient> diseaseFound = gestiopacients.findDiseaseByDniNie(dni);

        vista.mostraMalaltiesPacient(diseaseFound);
    }

    private void consultarInfoPersonal() throws IOException, SQLException {
        String dni = demanarDNI();
        if (dni == null || dni.isBlank()) {
            return;
        }

        Pacient pacient = gestiopacients.findBydniNie(dni);
        if (pacient == null) {
            vista.mostraMissatge("No s'ha trobat cap pacient amb aquest DNI/NIE");
            return;
        }

        vista.mostraPacient(pacient);
    }

    private String demanarDNI() throws IOException{
        return demanarValorObligatori(
                "Escriu el DNI/NIE del pacient: ", "Cal introduir un DNI/NIE");
    }

    private String demanarValorObligatori(String pregunta, String missatgeError) throws IOException {
        String valor = vista.demana(pregunta);
        if (valor == null || valor.isBlank()) {
            vista.mostraError(missatgeError);
            return "";
        }
        return valor;
    }

    private void carregarXml()
            throws IOException, ParserConfigurationException, SAXException, SQLException {
        Path xmlFile = Path.of("pacientes_bluebutton.xml").toAbsolutePath();
        if (!Files.isRegularFile(xmlFile)) {
            try {
                if (Controller.class.getProtectionDomain().getCodeSource() != null) {
                    Path classes = Path.of(Controller.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI());
                    Path projectRoot = classes.getParent().getParent();
                    Path xmlInProject = projectRoot.resolve("pacientes_bluebutton.xml");
                    if (Files.isRegularFile(xmlInProject)) {
                        xmlFile = xmlInProject;
                    }
                }
            } catch (URISyntaxException e) {
                throw new IOException("No s'ha pogut resoldre la ruta del fitxer XML.", e);
            }
        }
        if (!Files.isRegularFile(xmlFile)) {
            throw new IOException("No s'ha trobat pacientes_bluebutton.xml. Ruta comprovada: " + xmlFile);
        }

        List<Pacient> pacients = LectorXML.llegirPacients(xmlFile);
        for (Pacient pacient : pacients) {
            if (gestiopacients.findBydniNie(pacient.getNif()) == null) {
                gestiopacients.CreatePatient(pacient);
            }
        }

        List<Disease> diseases = LectorXML.llegirDiseases(xmlFile);
        for (Disease disease : diseases) {
            if (!gestiopacients.findMalaltia(disease.getSnomedCode())) {
                gestiopacients.CreateMalaltia(disease);
            }
        }

        List<MalaltiaPacient> diagnostics = LectorXML.llegirMalalties(xmlFile);
        for (MalaltiaPacient diagnosis : diagnostics) {
            Pacient pacient = gestiopacients.findBydniNie(diagnosis.getDniPacient());
            if (pacient == null) {
                vista.mostraError("S'omet un diagnòstic perquè no existeix el pacient "
                        + diagnosis.getDniPacient());
                continue;
            }

            diagnosis.setId_patient(pacient.getIdPatient());
            if (!gestiopacients.CreateMalaltiaPacient(diagnosis)) {
                vista.mostraMissatge("S'ha omès un diagnòstic actiu duplicat: "
                        + diagnosis.getSnomed_code() + " per al pacient "
                        + diagnosis.getDniPacient());
            }
        }

        vista.mostraMissatge("S'ha acabat de carregar l'XML.");
    }
}
