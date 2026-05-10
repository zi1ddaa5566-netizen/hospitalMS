package hospital.gui;

import hospital.dao.*;
import hospital.db.DatabaseManeger;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class DashboardPanal extends JPanel implements Refreshable {
    private final patientdao     patientDAO = new patientdao();
    private final doctordao      doctorDAO  = new doctordao();
    private final staffdao       staffDAO   = new staffdao();
    private final appointmentdao apptDAO    = new appointmentdao();
    private JPanel statsGrid;

    public DashboardPanal(hospitalapp app) {
        setLayout(new BorderLayout()); setBackground(hospitalapp.COL_BG); build(); refresh();
    }

    private void build() {
        add(UIHELPER.pageHeader("🏠","Dashboard","Welcome to A.K.H Management System — "+LocalDate.now()), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(16,16));
        body.setBackground(hospitalapp.COL_BG);
        body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        statsGrid = new JPanel(new GridLayout(2,4,16,16));
        statsGrid.setBackground(hospitalapp.COL_BG);
        body.add(statsGrid,BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1,2,16,0));
        bottom.setBackground(hospitalapp.COL_BG);
        bottom.add(buildTodayAppts());
        bottom.add(buildQuickActions(app));
        body.add(bottom,BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }

    // store app ref for quick actions
    private hospitalapp app;
    public DashboardPanal(hospitalapp app, boolean dummy) { this.app = app; }

    private JPanel buildTodayAppts() {
        JPanel card = UIHELPER.makeCard("📅  Today's Appointments");
        String[] cols = {"Patient","Doctor","Time","Reason","Status"};
        JTable table = UIHELPER.makeTable(cols);
        try {
            ResultSet rs = DatabaseManeger.getInstance().getConnection().createStatement().executeQuery(
                    "SELECT a.*,pp.name as pname,pd.name as dname FROM appointments a " +
                            "JOIN persons pp ON a.patient_id=pp.id JOIN persons pd ON a.doctor_id=pd.id " +
                            "WHERE a.appointment_date=date('now') LIMIT 10");
            DefaultTableModel m = (DefaultTableModel)table.getModel();
            while(rs.next()) m.addRow(new Object[]{rs.getString("pname"),rs.getString("dname"),
                    rs.getString("appointment_time"),rs.getString("reason"),rs.getString("status")});
        } catch (SQLException e) { e.printStackTrace(); }
        card.add(new JScrollPane(table),BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickActions(hospitalapp app) {
        JPanel card = UIHELPER.makeCard("⚡  Quick Actions");
        JPanel btns = new JPanel(new GridLayout(4,1,0,12));
        btns.setBackground(hospitalapp.COL_CARD);
        JButton[] b = {
                UIHELPER.primaryBtn("➕  Register New Patient"),
                UIHELPER.successBtn("➕  Add New Doctor"),
                UIHELPER.warnBtn("📅  Schedule Appointment"),
                UIHELPER.makeButton("💳  Create Bill",new Color(0x7C3AED),Color.WHITE)
        };
        String[] cards = {"patients","doctors","appointments","billing"};
        for (int i=0;i<4;i++) {
            final String c = cards[i]; b[i].setPreferredSize(new Dimension(0,44));
            b[i].addActionListener(e->app.navigate(c)); btns.add(b[i]);
        }
        card.add(btns,BorderLayout.CENTER); return card;
    }

    @Override
    public void refresh() {
        statsGrid.removeAll();
        statsGrid.add(UIHELPER.makeStatCard("👤","Total Patients",  String.valueOf(patientDAO.getTotalPatients()),   hospitalapp.COL_ACCENT));
        statsGrid.add(UIHELPER.makeStatCard("🛏","Admitted",         String.valueOf(patientDAO.getAdmittedPatients()), hospitalapp.COL_DANGER));
        statsGrid.add(UIHELPER.makeStatCard("🩺","Doctors",          String.valueOf(doctorDAO.getTotalDoctors()),     hospitalapp.COL_ACCENT2));
        statsGrid.add(UIHELPER.makeStatCard("👨‍⚕️","Staff",         String.valueOf(staffDAO.getTotalStaff()),        new Color(0x8B5CF6)));
        statsGrid.add(UIHELPER.makeStatCard("📅","Today's Appts",   String.valueOf(apptDAO.getTodayAppointments()),  hospitalapp.COL_WARN));
        statsGrid.add(UIHELPER.makeStatCard("🏠","Available Rooms",  String.valueOf(getAvailRooms()),                hospitalapp.COL_ACCENT2));
        statsGrid.add(UIHELPER.makeStatCard("💰","Revenue",          String.format("$%.0f",getRevenue()),            new Color(0x059669)));
        statsGrid.add(UIHELPER.makeStatCard("📄","Pending Bills",    String.valueOf(getPendingBills()),              hospitalapp.COL_DANGER));
        statsGrid.revalidate(); statsGrid.repaint();
    }

    private int getAvailRooms() {
        try { ResultSet rs = DatabaseManeger.getInstance().getConnection().createStatement()
                .executeQuery("SELECT COUNT(*) FROM rooms WHERE occupied<capacity");
            if(rs.next()) return rs.getInt(1); } catch(SQLException e){e.printStackTrace();}
        return 0;
    }
    private double getRevenue() {
        try { ResultSet rs = DatabaseManeger.getInstance().getConnection().createStatement()
                .executeQuery("SELECT COALESCE(SUM(paid_amount),0) FROM billing");
            if(rs.next()) return rs.getDouble(1); } catch(SQLException e){e.printStackTrace();}
        return 0;
    }
    private int getPendingBills() {
        try { ResultSet rs = DatabaseManeger.getInstance().getConnection().createStatement()
                .executeQuery("SELECT COUNT(*) FROM billing WHERE payment_status='Pending'");
            if(rs.next()) return rs.getInt(1); } catch(SQLException e){e.printStackTrace();}
        return 0;
    }
}
