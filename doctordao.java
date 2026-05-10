package hospital.dao;

import hospital.db.DatabaseManeger;
import hospital.model.doctor;
import java.sql.*;
import java.util.*;

public class doctordao {
    private final Connection conn;
    public doctordao() { this.conn = DatabaseManeger.getInstance().getConnection(); }

    public boolean addDoctor(doctor d) {
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(
                    "INSERT INTO persons (name,age,gender,phone,email,address,person_type) VALUES (?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1,d.getName()); ps1.setInt(2,d.getAge()); ps1.setString(3,d.getGender());
            ps1.setString(4,d.getPhone()); ps1.setString(5,d.getEmail()); ps1.setString(6,d.getAddress());
            ps1.setString(7,"Doctor"); ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (!rs.next()) { conn.rollback(); return false; }
            int id = rs.getInt(1);
            PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO doctors (doctor_id,specialization,license_number,department,salary,available) VALUES (?,?,?,?,?,?)");
            ps2.setInt(1,id); ps2.setString(2,d.getSpecialization()); ps2.setString(3,d.getLicenseNumber());
            ps2.setString(4,d.getDepartment()); ps2.setDouble(5,d.getSalary()); ps2.setInt(6,d.isAvailable()?1:0);
            ps2.executeUpdate();
            conn.commit(); conn.setAutoCommit(true); return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace(); return false;
        }
    }

    public boolean updateDoctor(doctor d) {
        try {
            PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE persons SET name=?,age=?,gender=?,phone=?,email=?,address=? WHERE id=?");
            ps1.setString(1,d.getName()); ps1.setInt(2,d.getAge()); ps1.setString(3,d.getGender());
            ps1.setString(4,d.getPhone()); ps1.setString(5,d.getEmail()); ps1.setString(6,d.getAddress());
            ps1.setInt(7,d.getId()); ps1.executeUpdate();
            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE doctors SET specialization=?,license_number=?,department=?,salary=?,available=? WHERE doctor_id=?");
            ps2.setString(1,d.getSpecialization()); ps2.setString(2,d.getLicenseNumber());
            ps2.setString(3,d.getDepartment()); ps2.setDouble(4,d.getSalary());
            ps2.setInt(5,d.isAvailable()?1:0); ps2.setInt(6,d.getId()); ps2.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteDoctor(int id) {
        try { PreparedStatement ps = conn.prepareStatement("DELETE FROM persons WHERE id=?");
            ps.setInt(1,id); return ps.executeUpdate()>0; } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public doctor getDoctorById(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*,d.* FROM persons p JOIN doctors d ON p.id=d.doctor_id WHERE p.id=?");
            ps.setInt(1,id); ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<doctor> getAllDoctors() {
        List<doctor> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT p.*,d.* FROM persons p JOIN doctors d ON p.id=d.doctor_id ORDER BY p.name");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<doctor> searchDoctors(String kw) {
        List<doctor> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*,d.* FROM persons p JOIN doctors d ON p.id=d.doctor_id " +
                            "WHERE p.name LIKE ? OR d.specialization LIKE ? OR d.department LIKE ? ORDER BY p.name");
            String k="%"+kw+"%"; ps.setString(1,k); ps.setString(2,k); ps.setString(3,k);
            ResultSet rs = ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getTotalDoctors() {
        try { ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM doctors");
            if(rs.next()) return rs.getInt(1); } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private doctor map(ResultSet rs) throws SQLException {
        return new doctor(rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                rs.getString("gender"), rs.getString("phone"), rs.getString("email"),
                rs.getString("address"), rs.getString("specialization"), rs.getString("license_number"),
                rs.getString("department"), rs.getDouble("salary"), rs.getInt("available")==1);
    }
}
