package com.fisiofino.database;


import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

//Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {
        int idPacient = 0;
        String sql = "INSERT INTO patient (given_name, family_name, nif, birth_date, gender, address, city, postal_code, country, telephone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getGivenName());
            ps.setString(2, p.getFamilyName());
            ps.setString(3, p.getDni());
            if (p.getBirthDate() == null) {
                ps.setDate(4, null);
            } else {
                ps.setDate(4, Date.valueOf(p.getBirthDate()));
            }
            ps.setString(5, p.getGender());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getCity());
            ps.setString(8, p.getPostalCode());
            ps.setString(9, p.getCountry());
            ps.setString(10, p.getTelephone());
            ps.setString(11, p.getEmail());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idPacient = rs.getInt(1);
                }
            }
        }
        return idPacient;
    }

    public boolean CreateMalaltia(MalaltiaPacient mp) throws SQLException {

        String sql = "INSERT INTO disease (snomed_code, name) VALUES (?, ?)";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mp.getCode());
            ps.setString(2, mp.getName());
            return ps.executeUpdate() > 0;
        }
    }    

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {

        String sql = "INSERT INTO patient_disease (id_patient, snomed_code, status, treatment) "
                + "SELECT id_patient, ?, ?, ? FROM patient WHERE nif = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mp.getCode());
            ps.setString(2, mp.getStatus());
            ps.setString(3, mp.getTreatment());
            ps.setString(4, mp.getDniPacient());
            return ps.executeUpdate() > 0;
        }
    }    

//Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
        String sql = "SELECT id_patient, given_name, family_name, nif, birth_date, gender, "
                + "address, city, postal_code, country, telephone, email "
                + "FROM patient WHERE nif = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Pacient pacient = new Pacient();
                pacient.setIdPatient(rs.getInt("id_patient"));
                pacient.setGivenName(rs.getString("given_name"));
                pacient.setFamilyName(rs.getString("family_name"));
                pacient.setDni(rs.getString("nif"));
                Date birthDate = rs.getDate("birth_date");
                pacient.setBirthDate(birthDate == null ? null : birthDate.toLocalDate());
                pacient.setGender(rs.getString("gender"));
                pacient.setAddress(rs.getString("address"));
                pacient.setCity(rs.getString("city"));
                pacient.setPostalCode(rs.getString("postal_code"));
                pacient.setCountry(rs.getString("country"));
                pacient.setTelephone(rs.getString("telephone"));
                pacient.setEmail(rs.getString("email"));
                return pacient;
            }
        }
    }

//Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseBydniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malaltiespacient = new ArrayList<MalaltiaPacient>();

        String sql = "SELECT d.snomed_code, d.name, pd.status, pd.treatment, p.nif "
                + "FROM patient_disease pd "
                + "JOIN disease d ON d.snomed_code = pd.snomed_code "
                + "JOIN patient p ON p.id_patient = pd.id_patient "
                + "WHERE p.nif = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MalaltiaPacient malaltia = new MalaltiaPacient();
                    malaltia.setCode(rs.getString("snomed_code"));
                    malaltia.setName(rs.getString("name"));
                    malaltia.setStatus(rs.getString("status"));
                    malaltia.setTreatment(rs.getString("treatment"));
                    malaltia.setDniPacient(rs.getString("nif"));
                    malaltiespacient.add(malaltia);
                }
            }
        }

        return malaltiespacient;
    }

//Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients () throws SQLException {
        List<Pacient> pacients = new ArrayList<>();

        String sql = "SELECT id_patient, given_name, family_name, nif, birth_date, gender, "
                + "address, city, postal_code, country, telephone, email FROM patient";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pacient pacient = new Pacient();
                pacient.setIdPatient(rs.getInt("id_patient"));
                pacient.setGivenName(rs.getString("given_name"));
                pacient.setFamilyName(rs.getString("family_name"));
                pacient.setDni(rs.getString("nif"));
                Date birthDate = rs.getDate("birth_date");
                pacient.setBirthDate(birthDate == null ? null : birthDate.toLocalDate());
                pacient.setGender(rs.getString("gender"));
                pacient.setAddress(rs.getString("address"));
                pacient.setCity(rs.getString("city"));
                pacient.setPostalCode(rs.getString("postal_code"));
                pacient.setCountry(rs.getString("country"));
                pacient.setTelephone(rs.getString("telephone"));
                pacient.setEmail(rs.getString("email"));
                pacients.add(pacient);
            }
        }

        return pacients;
    }

//Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus (int idPacient, String snomedCode, String status) throws SQLException {
        String sql = "UPDATE patient_disease SET status = ? WHERE id_patient = ? AND snomed_code = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idPacient);
            ps.setString(3, snomedCode);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {
        
        String sql = "UPDATE patient_disease SET status = ?, treatment = ? "
                + "WHERE id_patient = (SELECT id_patient FROM patient WHERE nif = ?) "
                + "AND snomed_code = ?";

        try (Connection conn = Connexio.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mp.getStatus());
            ps.setString(2, mp.getTreatment());
            ps.setString(3, mp.getDniPacient());
            ps.setString(4, mp.getCode());
            return ps.executeUpdate() > 0;
        }
    }

// funcions i mètodes accesoris i necessaris per saber si s'ha d'insertar o modificar    
    public boolean findMalaltia (String SnomedCode) throws SQLException {
        String sql = "SELECT 1 FROM disease WHERE snomed_code = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, SnomedCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean findMalaltiaPacient(String dniPacient, String SnomedCode, String status) throws SQLException {
        
        String sql = "SELECT 1 FROM patient_disease pd "
                + "JOIN patient p ON p.id_patient = pd.id_patient "
                + "WHERE p.nif = ? AND pd.snomed_code = ? AND pd.status = ?";

        try (Connection conn = Connexio.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dniPacient);
            ps.setString(2, SnomedCode);
            ps.setString(3, status);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
