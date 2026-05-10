package hospital.dao;

import hospital.db.DatabaseManeger;
import hospital.model.staff;
import java.sql.*;
import java.util.*;

public class staffdao {
    private final Connection conn;
    public staffdao() { conn = DatabaseManeger.getInstance().getConnection(); }

    public boolean addStaff(staff s) {
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(
                    "INSERT INTO persons (name,age,gender,phone,email,address,person_type) VALUES (?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1,s.getName()); ps1.setInt(2,s.getAge()); ps1.setString(3,s.getGender());
            ps1.setString(4,s.getPhone()); ps1.setString(5,s.getEmail()); ps1.setString(6,s.getAddress());
            ps1.setString(7,"Staff"); ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (!rs.next()) { conn.rollback(); return false; }
            int id = rs.getInt(1);
            PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO staff (staff_id,role,department,salary,shift) VALUES (?,?,?,?,?)");
            ps2.setInt(1,id); ps2.setString(2,s.getRole()); ps2.setString(3,s.getDepartment());
            ps2.setDouble(4,s.getSalary()); ps2.setString(5,s.getShift()); ps2.executeUpdate();
            conn.commit(); conn.setAutoCommit(true); return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace(); return false;
        }
    }

    public boolean updateStaff(staff s) {
        try {
            PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE persons SET name=?,age=?,gender=?,phone=?,email=?,address=? WHERE id=?");
            ps1.setString(1,s.getName()); ps1.setInt(2,s.getAge()); ps1.setString(3,s.getGender());
            ps1.setString(4,s.getPhone()); ps1.setString(5,s.getEmail()); ps1.setString(6,s.getAddress());
            ps1.setInt(7,s.getId()); ps1.executeUpdate();
            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE staff SET role=?,department=?,salary=?,shift=? WHERE staff_id=?");
            ps2.setString(1,s.getRole()); ps2.setString(2,s.getDepartment());
            ps2.setDouble(3,s.getSalary()); ps2.setString(4,s.getShift()); ps2.setInt(5,s.getId());
            ps2.executeUpdate(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteStaff(int id) {
        try { PreparedStatement ps = conn.prepareStatement("DELETE FROM persons WHERE id=?");
            ps.setInt(1,id); return ps.executeUpdate()>0; } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<staff> getAllStaff() {
        List<staff> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT p.*,s.* FROM persons p JOIN staff s ON p.id=s.staff_id ORDER BY p.name");
            while (rs.next()) list.add(new staff(rs.getInt("id"),rs.getString("name"),rs.getInt("age"),
                    rs.getString("gender"),rs.getString("phone"),rs.getString("email"),rs.getString("address"),
                    rs.getString("role"),rs.getString("department"),rs.getDouble("salary"),rs.getString("shift")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<staff> searchStaff(String kw) {
        List<staff> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.*,s.* FROM persons p JOIN staff s ON p.id=s.staff_id " +
                            "WHERE p.name LIKE ? OR s.role LIKE ? OR s.department LIKE ?");
            String k="%"+kw+"%"; ps.setString(1,k); ps.setString(2,k); ps.setString(3,k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new staff(rs.getInt("id"),rs.getString("name"),rs.getInt("age"),
                    rs.getString("gender"),rs.getString("phone"),rs.getString("email"),rs.getString("address"),
                    rs.getString("role"),rs.getString("department"),rs.getDouble("salary"),rs.getString("shift")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getTotalStaff() {
        try { ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM staff");
            if(rs.next()) return rs.getInt(1); } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}