package com.fisiofino.database;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.fisiofino.model.Disease;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

//Apartat 1: Insercions a partir del XML
    public boolean CreatePatient(Pacient p) throws SQLException {
        if (findBydniNie(p.getNif()) != null) {
            return false;
        }

        boolean pacientCreat = false;

        String sql = "INSERT INTO patient (given_name, family_name, nif, birth_date, gender, address, city, postal_code, country, telephone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

         try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {
        
            ps.setString(1, p.getGivenName());
            ps.setString(2, p.getFamilyName());
            ps.setString(3, p.getNif());
            ps.setDate(4, java.sql.Date.valueOf(p.getBirthDate()));
            ps.setString(5, p.getGender());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getCity());
            ps.setString(8, p.getPostalCode());
            ps.setString(9, p.getCountry());
            ps.setString(10, p.getTelephone());
            ps.setString(11, p.getEmail());
            
            pacientCreat = ps.executeUpdate() > 0;
        }

        return pacientCreat;
    }

    public boolean CreateMalaltia(Disease d) throws SQLException {
        if (findMalaltia(d.getSnomedCode())) {
            return false;
        }

        boolean malaltiaCreada = false;

        String sql = "INSERT INTO disease (snomed_code, name_disease) VALUES (?, ?)";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {
        
            ps.setString(1, d.getSnomedCode());
            ps.setString(2, d.getNameDisease());
            
            malaltiaCreada = ps.executeUpdate() > 0;
        }
        
        return malaltiaCreada;
    }    

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {
        if (mp.getId_patient() <= 0) {
            if (mp.getDniPacient() == null || mp.getDniPacient().isBlank()) {
                throw new SQLException("El diagnòstic no té DNI/NIE per localitzar el pacient.");
            }
            Pacient pacient = findBydniNie(mp.getDniPacient());
            if (pacient == null) {
                throw new SQLException("No existeix cap pacient amb DNI/NIE " + mp.getDniPacient());
            }
            mp.setId_patient(pacient.getIdPatient());
        }
        if (!findMalaltia(mp.getSnomed_code())) {
            throw new SQLException("No existeix la malaltia SNOMED " + mp.getSnomed_code());
        }
        if ("Activo".equalsIgnoreCase(mp.getStatus())
                && findMalaltiaPacient(mp.getDniPacient(), mp.getSnomed_code(), "Activo")) {
            return false;
        }

        boolean malaltiaPacientCreada = false;

        String sql = "INSERT INTO patient_disease (id_patient, snomed_code, status, treatment) VALUES (?, ?, ?, ?)";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {
        
            ps.setInt(1, mp.getId_patient());
            ps.setString(2, mp.getSnomed_code());
            ps.setString(3, mp.getStatus());
            ps.setString(4, mp.getTreatment());
            
            malaltiaPacientCreada = ps.executeUpdate() > 0;
        }
        
        return malaltiaPacientCreada;
    }    

//Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
            
        Pacient p = null;

        String sql = "SELECT * FROM patient WHERE nif = ?";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                p = new Pacient();
                p.setIdPatient(rs.getInt("id_patient"));
                p.setGivenName(rs.getString("given_name"));
                p.setFamilyName(rs.getString("family_name"));
                p.setNif(rs.getString("nif"));
                p.setBirthDate(rs.getDate("birth_date").toLocalDate());
                p.setGender(rs.getString("gender"));
                p.setAddress(rs.getString("address"));
                p.setCity(rs.getString("city"));
                p.setPostalCode(rs.getString("postal_code"));
                p.setCountry(rs.getString("country"));
                p.setTelephone(rs.getString("telephone"));
                p.setEmail(rs.getString("email"));
            }
        }
        return  p;
    }

//Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseByDniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malaltiespacient = new ArrayList<MalaltiaPacient>();

        String sql = "SELECT pd.id_diagnosis, pd.id_patient, pd.snomed_code, pd.status, "
                + "pd.treatment, d.name_disease, p.given_name, p.family_name, p.nif "
                + "FROM patient_disease pd "
                + "JOIN patient p ON pd.id_patient = p.id_patient "
                + "JOIN disease d ON pd.snomed_code = d.snomed_code "
                + "WHERE p.nif = ?";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MalaltiaPacient mp = new MalaltiaPacient();
                mp.setId_diagnosis(rs.getInt("id_diagnosis"));
                mp.setId_patient(rs.getInt("id_patient"));
                mp.setSnomed_code(rs.getString("snomed_code"));
                mp.setStatus(rs.getString("status"));
                mp.setTreatment(rs.getString("treatment"));
                Disease disease = new Disease(
                        rs.getString("snomed_code"),
                        rs.getString("name_disease"));
                mp.setDisease(disease);
                Pacient pacient = new Pacient();
                pacient.setIdPatient(rs.getInt("id_patient"));
                pacient.setGivenName(rs.getString("given_name"));
                pacient.setFamilyName(rs.getString("family_name"));
                pacient.setNif(rs.getString("nif"));
                mp.setPacient(pacient);
                malaltiespacient.add(mp);
            }
        }
        return malaltiespacient;
    }

//Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients () throws SQLException {
        List<Pacient> pacients = new ArrayList<>();

        String sql = "SELECT * from patient";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Pacient p = new Pacient();
                p.setIdPatient(rs.getInt("id_patient"));
                p.setGivenName(rs.getString("given_name"));
                p.setFamilyName(rs.getString("family_name"));
                p.setNif(rs.getString("nif"));
                p.setBirthDate(rs.getDate("birth_date").toLocalDate());
                p.setGender(rs.getString("gender"));
                p.setAddress(rs.getString("address"));
                p.setCity(rs.getString("city"));
                p.setPostalCode(rs.getString("postal_code"));
                p.setCountry(rs.getString("country"));
                p.setTelephone(rs.getString("telephone"));
                p.setEmail(rs.getString("email"));
                pacients.add(p);
            }
        }
        return pacients;
    }

//Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus (int idPacient, String snomedCode, String status) throws SQLException {
        boolean modificat = false;

        String sql = "UPDATE patient_disease SET status = ? WHERE id_patient = ? AND snomed_code = ?";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idPacient);
            ps.setString(3, snomedCode);

            modificat = ps.executeUpdate() > 0;
        }

        return  modificat;
    }

// funcions i mètodes accesoris i necessaris per saber si s'ha d'insertar o modificar    
    public boolean findMalaltia (String SnomedCode) throws SQLException {
        boolean esMalaltia = false;
        
        String sql = "SELECT EXISTS (SELECT 1 FROM disease WHERE snomed_code = ?)";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {
        
            ps.setString(1, SnomedCode);
            
            ResultSet rs = ps.executeQuery();

            if (rs.next()){
                esMalaltia = rs.getBoolean(1);
            }
        }

        return esMalaltia;
    }

    public boolean findMalaltiaPacient (String dniPacient, String SnomedCode, String status) throws SQLException {
        boolean esMalaltiaPacient = false;

        String sql = "SELECT EXISTS (SELECT 1 FROM patient_disease pd "
                + "JOIN patient p ON p.id_patient = pd.id_patient "
                + "WHERE p.nif = ? AND pd.snomed_code = ? AND pd.status = ?)";

        try (Connection con = Connexio.obtenirConnexio();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dniPacient);
            ps.setString(2, SnomedCode);
            ps.setString(3, status);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                esMalaltiaPacient = rs.getBoolean(1);
            }
        }
        return esMalaltiaPacient;
    }


}
