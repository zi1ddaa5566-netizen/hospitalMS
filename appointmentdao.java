package hospital.dao;

import hospital.db.DatabaseManeger;
import java.sql.*;
import java.util.*;

public class appointmentdao {
    private final Connection conn;
    public appointmentdao() { conn = DatabaseManeger.getInstance().getConnection(); }

    public boolean addAppointment(int patientId, int doctorId, String date, String time, String reason, String notes) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO appointments (patient_id,doctor_id,appointment_date,appointment_time,reason,status,notes) VALUES (?,?,?,?,?,?,?)");
            ps.setInt(1,patientId); ps.setInt(2,doctorId); ps.setString(3,date);
            ps.setString(4,time); ps.setString(5,reason); ps.setString(6,"Scheduled"); ps.setString(7,notes);
            return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStatus(int id, String status) {
        try { PreparedStatement ps = conn.prepareStatement("UPDATE appointments SET status=? WHERE appointment_id=?");
            ps.setString(1,status); ps.setInt(2,id); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteAppointment(int id) {
        try { PreparedStatement ps = conn.prepareStatement("DELETE FROM appointments WHERE appointment_id=?");
            ps.setInt(1,id); return ps.executeUpdate()>0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Object[]> getAllAppointments() {
        List<Object[]> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT a.*,pp.name as pname,pd.name as dname FROM appointments a " +
                            "JOIN persons pp ON a.patient_id=pp.id JOIN persons pd ON a.doctor_id=pd.id " +
                            "ORDER BY a.appointment_date DESC,a.appointment_time");
            while (rs.next()) list.add(new Object[]{rs.getInt("appointment_id"),rs.getString("pname"),
                    rs.getString("dname"),rs.getString("appointment_date"),rs.getString("appointment_time"),
                    rs.getString("reason"),rs.getString("status"),rs.getString("notes"),
                    rs.getInt("patient_id"),rs.getInt("doctor_id")});
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getTodayAppointments() {
        try { ResultSet rs = conn.createStatement().executeQuery(
                "SELECT COUNT(*) FROM appointments WHERE appointment_date=date('now')");
            if(rs.next()) return rs.getInt(1); } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
