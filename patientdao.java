package hospital.dao;

import hospital.db.DatabaseManeger;
import hospital.model.patient;
import java.sql.*;
import java.util.*;

public class patientdao {
    private final Connection conn;
    public patientdao() { this.conn = DatabaseManeger.getInstance().getConnection(); }

    public boolean addPatient(patient p) {
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(
                    "INSERT INTO persons (name,age,gender,phone,email,address,person_type) VALUES (?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1,p.getName()); ps1.setInt(2,p.getAge()); ps1.setString(3,p.getGender());
            ps1.setString(4,p.getPhone()); ps1.setString(5,p.getEmail()); ps1.setString(6,p.getAddress());
            ps1.setString(7,"Patient"); ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (!rs.next()) { conn.rollback(); return false; }
            int id = rs.getInt(1);
            PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO patients (patient_id,blood_type,emergency_contact,medical_history," +
                            "admission_date,discharge_date,room_number,status) VALUES (?,?,?,?,?,?,?,?)");
            ps2.setInt(1,id); ps2.setString(2,p.getBloodType()); ps2.setString(3,p.getEmergencyContact());
            ps2.setString(4,p.getMedicalHistory()); ps2.setString(5,p.getAdmissionDate());
            ps2.setString(6,p.getDischargeDate()); ps2.setInt(7,p.getRoomNumber()); ps2.setString(8,p.getStatus());
            ps2.executeUpdate();
            conn.commit(); conn.setAutoCommit(true); return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace(); return false;
        }
    }

    public boolean updatePatient(patient p) {
        try {
            PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE persons SET name=?,age=?,gender=?,phone=?,email=?,address=? WHERE id=?");
            ps1.setString(1,p.getName()); ps1.setInt(2,p.getAge()); ps1.setString(3,p.getGender());
            ps1.setString(4,p.getPhone()); ps1.setString(5,p.getEmail()); ps1.setString(6,p.getAddress());
            ps1.setInt(7,p.getId()); ps1.executeUpdate();
            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE patients SET blood_type=?,emergency_contact=?,medical_history=?," +
                            "admission_date=?,discharge_date=?,room_number=?,status=? WHERE patient_id=?");
            ps2.setString(1,p.getBloodType()); ps2.setString(2,p.getEmergencyContact());
            ps2.setString(3,p.getMedicalHistory()); ps2.setString(4,p.getAdmissionDate());
            ps2.setString(5,p.getDischargeDate()); ps2.setInt(6,p.getRoomNumber());
            ps2.setString(7,p.getStatus()); ps2.setInt(8,p.getId()); ps2.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deletePatient(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM persons WHERE id=?");
            ps.setInt(1,id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public patient getPatientById(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*,pt.* FROM persons p JOIN patients pt ON p.id=pt.patient_id WHERE p.id=?");
            ps.setInt(1,id); ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<patient> getAllPatients() {
        List<patient> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT p.*,pt.* FROM persons p JOIN patients pt ON p.id=pt.patient_id ORDER BY p.name");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<patient> searchPatients(String kw) {
        List<patient> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*,pt.* FROM persons p JOIN patients pt ON p.id=pt.patient_id " +
                            "WHERE p.name LIKE ? OR p.phone LIKE ? OR pt.blood_type LIKE ? ORDER BY p.name");
            String k = "%"+kw+"%";
            ps.setString(1,k); ps.setString(2,k); ps.setString(3,k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getTotalPatients() {
        try { ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM patients");
            if (rs.next()) return rs.getInt(1); } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getAdmittedPatients() {
        try { ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM patients WHERE status='Admitted'");
            if (rs.next()) return rs.getInt(1); } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private patient map(ResultSet rs) throws SQLException {
        return new patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                rs.getString("gender"), rs.getString("phone"), rs.getString("email"),
                rs.getString("address"), rs.getString("blood_type"), rs.getString("emergency_contact"),
                rs.getString("medical_history"), rs.getString("admission_date"),
                rs.getString("discharge_date"), rs.getInt("room_number"), rs.getString("status"));
    }
}
