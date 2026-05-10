package hospital.gui;

import hospital.dao.*;
import hospital.db.DatabaseManeger;
import hospital.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;



class DoctorPanel extends JPanel implements Refreshable {
    private final  doctordao dao=new doctordao();
    private JTable table; private DefaultTableModel model; private JTextField search;

    DoctorPanel(hospitalapp app) { setLayout(new BorderLayout()); setBackground(hospitalapp.COL_BG); build(); refresh(); }

    private void build() {
        add(UIHELPER.pageHeader("🩺","Doctors","Manage doctors and their specializations"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12)); body.setBackground(hospitalapp.COL_BG);
        body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel toolbar=new JPanel(new BorderLayout(12,0)); toolbar.setBackground(hospitalapp.COL_BG);
        search=UIHELPER.makeSearchField("🔍  Search by name, specialization, department...");
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void changedUpdate(javax.swing.event.DocumentEvent e){doSearch();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){doSearch();}
            public void insertUpdate(javax.swing.event.DocumentEvent e){doSearch();}
        });
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); btns.setBackground(hospitalapp.COL_BG);
        JButton add=UIHELPER.primaryBtn("➕ Add Doctor"),edit=UIHELPER.warnBtn("✏ Edit"),del=UIHELPER.dangerBtn("🗑 Delete");
        add.addActionListener(e->showDialog(null));
        edit.addActionListener(e->{int r=table.getSelectedRow();if(r<0) {UIHELPER.showError(this,"Select a doctor.");return;}doctor d=dao.getDoctorById((int)model.getValueAt(r,0));if(d!=null)showDialog(d);});
        del.addActionListener(e->{int r=table.getSelectedRow();if(r<0){UIHELPER.showError(this,"Select a doctor.");return;}String n=(String)model.getValueAt(r,1);if(UIHELPER.confirm(this,"Delete Dr."+n+"?")==JOptionPane.YES_OPTION){if(dao.deleteDoctor((int)model.getValueAt(r,0))){UIHELPER.showSuccess(this,"Deleted.");refresh();}else UIHELPER.showError(this,"Failed.");}});
        btns.add(add);btns.add(edit);btns.add(del);
        toolbar.add(search,BorderLayout.CENTER);toolbar.add(btns,BorderLayout.EAST);
        body.add(toolbar,BorderLayout.NORTH);
        String[] cols={"ID","Name","Specialization","Department","License","Phone","Salary","Available"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }

    private void doSearch(){String t=search.getText().trim();if(t.isEmpty()||t.startsWith("🔍")){refresh();return;}populateTable(dao.searchDoctors(t));}
    public void refresh(){populateTable(dao.getAllDoctors());}
    private void populateTable(List<doctor> docs){model.setRowCount(0);for(doctor d:docs)model.addRow(new Object[]{d.getId(),d.getName(),d.getSpecialization(),d.getDepartment(),d.getLicenseNumber(),d.getPhone(),String.format("$%.2f",d.getSalary()),d.isAvailable()?"✅ Yes":"❌ No"});}

    private void showDialog(doctor ex){
        boolean isEdit=ex!=null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),isEdit?"Edit Doctor":"Add Doctor",true);
        dlg.setSize(520,540);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(hospitalapp.COL_WHITE);p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JTextField fName=UIHELPER.makeFormField(),fAge=UIHELPER.makeFormField(),fPhone=UIHELPER.makeFormField(),fEmail=UIHELPER.makeFormField(),fAddr=UIHELPER.makeFormField(),fSpec=UIHELPER.makeFormField(),fLic=UIHELPER.makeFormField(),fDept=UIHELPER.makeFormField(),fSal=UIHELPER.makeFormField();
        JComboBox<String> fGender=UIHELPER.makeCombo("Male","Female","croissant");
        JCheckBox fAvail=new JCheckBox("Available",true);fAvail.setBackground(hospitalapp.COL_WHITE);
        if(isEdit){fName.setText(ex.getName());fAge.setText(String.valueOf(ex.getAge()));fGender.setSelectedItem(ex.getGender());fPhone.setText(ex.getPhone());fEmail.setText(ex.getEmail());fAddr.setText(ex.getAddress());fSpec.setText(ex.getSpecialization());fLic.setText(ex.getLicenseNumber());fDept.setText(ex.getDepartment());fSal.setText(String.valueOf(ex.getSalary()));fAvail.setSelected(ex.isAvailable());}
        p.add(UIHELPER.formRow("Full Name *",fName));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Age",fAge));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Gender",fGender));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Phone",fPhone));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Email",fEmail));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Address",fAddr));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Specialization *",fSpec));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("License No. *",fLic));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Department",fDept));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Salary",fSal));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Status",fAvail));p.add(Box.createVerticalStrut(20));
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT),save=UIHELPER.primaryBtn(isEdit?"💾 Save":"✅ Add Doctor");
        cancel.addActionListener(e->dlg.dispose());
        save.addActionListener(e->{
            String name=fName.getText().trim(),spec=fSpec.getText().trim(),lic=fLic.getText().trim();
            if(name.isEmpty()||spec.isEmpty()||lic.isEmpty()){UIHELPER.showError(dlg,"Name, Specialization, License required.");return;}
            int age;try{age=Integer.parseInt(fAge.getText().trim());}catch(Exception ex2){age=0;}
            double sal;try{sal=Double.parseDouble(fSal.getText().trim());}catch(Exception ex2){sal=0;}
            doctor d=new doctor(name,age,(String)fGender.getSelectedItem(),fPhone.getText().trim(),fEmail.getText().trim(),fAddr.getText().trim(),spec,lic,fDept.getText().trim(),sal,fAvail.isSelected());
            boolean ok;if(isEdit){d.setId(ex.getId());ok=dao.updateDoctor(d);}else ok=dao.addDoctor(d);
            if(ok){UIHELPER.showSuccess(dlg,isEdit?"Updated!":"Added!");dlg.dispose();refresh();}else UIHELPER.showError(dlg,"Failed.");
        });
        br.add(cancel);br.add(save);p.add(br);
        dlg.add(new JScrollPane(p));dlg.setVisible(true);
    }
}

// ══════════════════════════════════════════════════
//  StaffPanel
// ══════════════════════════════════════════════════
class StaffPanel extends JPanel implements Refreshable {
    private final staffdao dao=new staffdao();
    private JTable table; private DefaultTableModel model;

    StaffPanel(hospitalapp app){setLayout(new BorderLayout());setBackground(hospitalapp.COL_BG);build();refresh();}
    private void build(){
        add(UIHELPER.pageHeader("👨‍⚕️","Staff","Manage hospital staff and roles"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setBackground(hospitalapp.COL_BG);body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setBackground(hospitalapp.COL_BG);
        JButton add=UIHELPER.primaryBtn("➕ Add Staff"),edit=UIHELPER.warnBtn("✏ Edit"),del=UIHELPER.dangerBtn("🗑 Delete");
        add.addActionListener(e->showDialog(null));
        edit.addActionListener(e->{int r=table.getSelectedRow();if(r<0){UIHELPER.showError(this,"Select staff.");return;}staff s=getById((int)model.getValueAt(r,0));if(s!=null)showDialog(s);});
        del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;if(UIHELPER.confirm(this,"Delete?")==JOptionPane.YES_OPTION){if(dao.deleteStaff((int)model.getValueAt(r,0))){UIHELPER.showSuccess(this,"Deleted.");refresh();}else UIHELPER.showError(this,"Failed.");}});
        btns.add(add);btns.add(edit);btns.add(del);
        body.add(btns,BorderLayout.NORTH);
        String[] cols={"ID","Name","Role","Department","Shift","Phone","Salary"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }
    public void refresh(){model.setRowCount(0);for(staff s:dao.getAllStaff())model.addRow(new Object[]{s.getId(),s.getName(),s.getRole(),s.getDepartment(),s.getShift(),s.getPhone(),String.format("$%.2f",s.getSalary())});}
    private staff getById(int id){for(staff s:dao.getAllStaff())if(s.getId()==id)return s;return null;}
    private void showDialog(staff ex){
        boolean isEdit=ex!=null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),isEdit?"Edit Staff":"Add Staff",true);
        dlg.setSize(500,480);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(hospitalapp.COL_WHITE);p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JTextField fName=UIHELPER.makeFormField(),fAge=UIHELPER.makeFormField(),fPhone=UIHELPER.makeFormField(),fEmail=UIHELPER.makeFormField(),fAddr=UIHELPER.makeFormField(),fDept=UIHELPER.makeFormField(),fSal=UIHELPER.makeFormField();
        JComboBox<String> fGender=UIHELPER.makeCombo("Male","Female","croissant");
        JComboBox<String> fRole=UIHELPER.makeCombo("Nurse","Technician","Receptionist","Janitor","Security","Admin","Lab Technician","Pharmacist");
        JComboBox<String> fShift=UIHELPER.makeCombo("Morning","Evening","Night");
        if(isEdit){fName.setText(ex.getName());fAge.setText(String.valueOf(ex.getAge()));fGender.setSelectedItem(ex.getGender());fPhone.setText(ex.getPhone());fEmail.setText(ex.getEmail());fAddr.setText(ex.getAddress());fRole.setSelectedItem(ex.getRole());fDept.setText(ex.getDepartment());fSal.setText(String.valueOf(ex.getSalary()));fShift.setSelectedItem(ex.getShift());}
        p.add(UIHELPER.formRow("Full Name *",fName));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Age",fAge));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Gender",fGender));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Phone",fPhone));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Email",fEmail));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Address",fAddr));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Role *",fRole));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Department",fDept));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Shift",fShift));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Salary",fSal));p.add(Box.createVerticalStrut(20));
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT),save=UIHELPER.primaryBtn(isEdit?"💾 Save":"✅ Add");
        cancel.addActionListener(ev->dlg.dispose());
        save.addActionListener(ev->{
            String name=fName.getText().trim();if(name.isEmpty()){UIHELPER.showError(dlg,"Name required.");return;}
            int age;try{age=Integer.parseInt(fAge.getText().trim());}catch(Exception e){age=0;}
            double sal;try{sal=Double.parseDouble(fSal.getText().trim());}catch(Exception e){sal=0;}
            staff s=new staff(name,age,(String)fGender.getSelectedItem(),fPhone.getText().trim(),fEmail.getText().trim(),fAddr.getText().trim(),(String)fRole.getSelectedItem(),fDept.getText().trim(),sal,(String)fShift.getSelectedItem());
            boolean ok;if(isEdit){s.setId(ex.getId());ok=dao.updateStaff(s);}else ok=dao.addStaff(s);
            if(ok){UIHELPER.showSuccess(dlg,isEdit?"Updated!":"Added!");dlg.dispose();refresh();}else UIHELPER.showError(dlg,"Failed.");
        });
        br.add(cancel);br.add(save);p.add(br);
        dlg.add(new JScrollPane(p));dlg.setVisible(true);
    }
}

// ══════════════════════════════════════════════════
//  AppointmentPanel
// ══════════════════════════════════════════════════
class AppointmentPanel extends JPanel implements Refreshable {
    private final appointmentdao dao=new appointmentdao();
    private final patientdao pDao=new patientdao();
    private final doctordao dDao=new doctordao();
    private JTable table; private DefaultTableModel model;

    AppointmentPanel(hospitalapp app){setLayout(new BorderLayout());setBackground(hospitalapp.COL_BG);build();refresh();}
    private void build(){
        add(UIHELPER.pageHeader("📅","Appointments","Schedule and manage patient appointments"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setBackground(hospitalapp.COL_BG);body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setBackground(hospitalapp.COL_BG);
        JButton add=UIHELPER.primaryBtn("📅 Schedule"),complete=UIHELPER.successBtn("✅ Complete"),cancel2=UIHELPER.warnBtn("❌ Cancel Appt"),del=UIHELPER.dangerBtn("🗑 Delete");
        add.addActionListener(e->showScheduleDialog());
        complete.addActionListener(e->changeStatus("Completed"));
        cancel2.addActionListener(e->changeStatus("Cancelled"));
        del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;if(UIHELPER.confirm(this,"Delete appointment?")==JOptionPane.YES_OPTION){dao.deleteAppointment((int)model.getValueAt(r,0));refresh();}});
        btns.add(add);btns.add(complete);btns.add(cancel2);btns.add(del);
        body.add(btns,BorderLayout.NORTH);
        String[] cols={"ID","Patient","Doctor","Date","Time","Reason","Status","Notes"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }
    public void refresh(){model.setRowCount(0);for(Object[] row:dao.getAllAppointments())model.addRow(new Object[]{row[0],row[1],row[2],row[3],row[4],row[5],row[6],row[7]});}
    private void changeStatus(String s){int r=table.getSelectedRow();if(r<0){UIHELPER.showError(this,"Select an appointment.");return;}dao.updateStatus((int)model.getValueAt(r,0),s);refresh();}
    private void showScheduleDialog(){
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Schedule Appointment",true);
        dlg.setSize(480,380);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(hospitalapp.COL_WHITE);p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        List<patient> patients=pDao.getAllPatients();List<doctor> doctors=dDao.getAllDoctors();
        String[] pN=patients.stream().map(pt->pt.getId()+": "+pt.getName()).toArray(String[]::new);
        String[] dN=doctors.stream().map(d->d.getId()+": Dr."+d.getName()+" ("+d.getSpecialization()+")").toArray(String[]::new);
        JComboBox<String> fP=UIHELPER.makeCombo(pN),fD=UIHELPER.makeCombo(dN);
        JTextField fDate=UIHELPER.makeFormField(),fTime=UIHELPER.makeFormField(),fReason=UIHELPER.makeFormField(),fNotes=UIHELPER.makeFormField();
        fDate.setText(LocalDate.now().toString());fTime.setText("10:00");
        p.add(UIHELPER.formRow("Patient *",fP));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Doctor *",fD));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Date (YYYY-MM-DD)",fDate));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Time (HH:mm)",fTime));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Reason",fReason));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Notes",fNotes));p.add(Box.createVerticalStrut(20));
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT),save=UIHELPER.primaryBtn("📅 Schedule");
        cancel.addActionListener(ev->dlg.dispose());
        save.addActionListener(ev->{
            if(patients.isEmpty()||doctors.isEmpty()){UIHELPER.showError(dlg,"No patients or doctors available.");return;}
            int pId=patients.get(fP.getSelectedIndex()).getId(),dId=doctors.get(fD.getSelectedIndex()).getId();
            if(dao.addAppointment(pId,dId,fDate.getText().trim(),fTime.getText().trim(),fReason.getText().trim(),fNotes.getText().trim())){UIHELPER.showSuccess(dlg,"Scheduled!");dlg.dispose();refresh();}else UIHELPER.showError(dlg,"Failed.");
        });
        br.add(cancel);br.add(save);p.add(br);
        dlg.add(new JScrollPane(p));dlg.setVisible(true);
    }
}

// ══════════════════════════════════════════════════
//  MedicalRecordPanel
// ══════════════════════════════════════════════════
class MedicalRecordPanel extends JPanel implements Refreshable {
    private JTable table; private DefaultTableModel model;
    private final patientdao pDao=new patientdao(); private final doctordao dDao=new doctordao();

    MedicalRecordPanel(hospitalapp app){setLayout(new BorderLayout());setBackground(hospitalapp.COL_BG);build();refresh();}
    private void build(){
        add(UIHELPER.pageHeader("📋","Medical Records","Patient diagnoses and treatment records"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setBackground(hospitalapp.COL_BG);body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setBackground(hospitalapp.COL_BG);
        JButton add=UIHELPER.primaryBtn("➕ Add Record"),del=UIHELPER.dangerBtn("🗑 Delete");
        add.addActionListener(e->showAddDialog());
        del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;if(UIHELPER.confirm(this,"Delete record?")==JOptionPane.YES_OPTION){deleteById((int)model.getValueAt(r,0));refresh();}});
        btns.add(add);btns.add(del);
        body.add(btns,BorderLayout.NORTH);
        String[] cols={"ID","Patient","Doctor","Date","Diagnosis","Prescription","Treatment"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }
    public void refresh(){
        model.setRowCount(0);
        try{ResultSet rs=DatabaseManeger.getInstance().getConnection().createStatement().executeQuery(
                "SELECT mr.*,pp.name as pn,pd.name as dn FROM medical_records mr JOIN persons pp ON mr.patient_id=pp.id JOIN persons pd ON mr.doctor_id=pd.id ORDER BY mr.visit_date DESC");
            while(rs.next())model.addRow(new Object[]{rs.getInt("record_id"),rs.getString("pn"),rs.getString("dn"),rs.getString("visit_date"),rs.getString("diagnosis"),rs.getString("prescription"),rs.getString("treatment")});
        }catch(SQLException e){e.printStackTrace();}
    }
    private void deleteById(int id){try{PreparedStatement ps=DatabaseManeger.getInstance().getConnection().prepareStatement("DELETE FROM medical_records WHERE record_id=?");ps.setInt(1,id);ps.executeUpdate();}catch(SQLException e){e.printStackTrace();}}
    private void showAddDialog(){
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Add Medical Record",true);
        dlg.setSize(520,480);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(hospitalapp.COL_WHITE);p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        List<patient> patients=pDao.getAllPatients();List<doctor> doctors=dDao.getAllDoctors();
        String[] pN=patients.stream().map(pt->pt.getId()+": "+pt.getName()).toArray(String[]::new);
        String[] dN=doctors.stream().map(d->d.getId()+": Dr."+d.getName()).toArray(String[]::new);
        JComboBox<String> fP=UIHELPER.makeCombo(pN),fD=UIHELPER.makeCombo(dN);
        JTextField fDate=UIHELPER.makeFormField();fDate.setText(LocalDate.now().toString());
        JTextArea fDiag=new JTextArea(3,20),fPres=new JTextArea(3,20),fTreat=new JTextArea(2,20),fNotes=new JTextArea(2,20);
        for(JTextArea ta:new JTextArea[]{fDiag,fPres,fTreat,fNotes}){ta.setFont(hospitalapp.FONT_BODY);ta.setLineWrap(true);}
        p.add(UIHELPER.formRow("Patient *",fP));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Doctor *",fD));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Visit Date",fDate));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Diagnosis",new JScrollPane(fDiag)));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Prescription",new JScrollPane(fPres)));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Treatment",new JScrollPane(fTreat)));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Notes",new JScrollPane(fNotes)));p.add(Box.createVerticalStrut(20));
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT),save=UIHELPER.primaryBtn("💾 Save Record");
        cancel.addActionListener(ev->dlg.dispose());
        save.addActionListener(ev->{
            if(patients.isEmpty()||doctors.isEmpty()){UIHELPER.showError(dlg,"No patients or doctors.");return;}
            int pId=patients.get(fP.getSelectedIndex()).getId(),dId=doctors.get(fD.getSelectedIndex()).getId();
            try{PreparedStatement ps=DatabaseManeger.getInstance().getConnection().prepareStatement(
                    "INSERT INTO medical_records (patient_id,doctor_id,visit_date,diagnosis,prescription,treatment,notes) VALUES (?,?,?,?,?,?,?)");
                ps.setInt(1,pId);ps.setInt(2,dId);ps.setString(3,fDate.getText().trim());
                ps.setString(4,fDiag.getText().trim());ps.setString(5,fPres.getText().trim());
                ps.setString(6,fTreat.getText().trim());ps.setString(7,fNotes.getText().trim());
                if(ps.executeUpdate()>0){UIHELPER.showSuccess(dlg,"Record saved!");dlg.dispose();refresh();}
                else UIHELPER.showError(dlg,"Failed.");
            }catch(SQLException e){UIHELPER.showError(dlg,"Error: "+e.getMessage());}
        });
        br.add(cancel);br.add(save);p.add(br);
        dlg.add(new JScrollPane(p));dlg.setVisible(true);
    }
}

// ══════════════════════════════════════════════════
//  BillingPanel
// ══════════════════════════════════════════════════
class BillingPanel extends JPanel implements Refreshable {
    private JTable table; private DefaultTableModel model;
    private final patientdao pDao=new patientdao();

    BillingPanel(hospitalapp app){setLayout(new BorderLayout());setBackground(hospitalapp.COL_BG);build();refresh();}
    private void build(){
        add(UIHELPER.pageHeader("💳","Billing","Manage patient bills and payments"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setBackground(hospitalapp.COL_BG);body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setBackground(hospitalapp.COL_BG);
        JButton create=UIHELPER.primaryBtn("➕ Create Bill"),pay=UIHELPER.successBtn("💰 Record Payment");
        create.addActionListener(e->showCreateDialog());
        pay.addActionListener(e->{int r=table.getSelectedRow();if(r<0){UIHELPER.showError(this,"Select a bill.");return;}showPayDialog((int)model.getValueAt(r,0),(double)model.getValueAt(r,7));});
        btns.add(create);btns.add(pay);
        body.add(btns,BorderLayout.NORTH);
        String[] cols={"ID","Patient","Date","Room","Doctor","Medicine","Other","Total","Paid","Status","Method"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }
    public void refresh(){
        model.setRowCount(0);
        try{ResultSet rs=DatabaseManeger.getInstance().getConnection().createStatement().executeQuery(
                "SELECT b.*,p.name as pn FROM billing b JOIN persons p ON b.patient_id=p.id ORDER BY b.issue_date DESC");
            while(rs.next())model.addRow(new Object[]{rs.getInt("bill_id"),rs.getString("pn"),rs.getString("issue_date"),
                    String.format("$%.2f",rs.getDouble("room_charges")),String.format("$%.2f",rs.getDouble("doctor_charges")),
                    String.format("$%.2f",rs.getDouble("medicine_charges")),String.format("$%.2f",rs.getDouble("other_charges")),
                    rs.getDouble("total_amount"),rs.getDouble("paid_amount"),rs.getString("payment_status"),rs.getString("payment_method")});
        }catch(SQLException e){e.printStackTrace();}
    }
    private void showCreateDialog(){
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Create Bill",true);
        dlg.setSize(460,380);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(hospitalapp.COL_WHITE);p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        List<patient> patients=pDao.getAllPatients();
        String[] pN=patients.stream().map(pt->pt.getId()+": "+pt.getName()).toArray(String[]::new);
        JComboBox<String> fP=UIHELPER.makeCombo(pN);
        JTextField fRoom=UIHELPER.makeFormField(),fDoc=UIHELPER.makeFormField(),fMed=UIHELPER.makeFormField(),fOther=UIHELPER.makeFormField();
        fRoom.setText("0.0");fDoc.setText("0.0");fMed.setText("0.0");fOther.setText("0.0");
        JComboBox<String> fMethod=UIHELPER.makeCombo("Cash","Credit Card","Insurance","Bank Transfer");
        p.add(UIHELPER.formRow("Patient *",fP));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Room Charges ($)",fRoom));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Doctor Charges ($)",fDoc));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Medicine Charges ($)",fMed));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Other Charges ($)",fOther));p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Payment Method",fMethod));p.add(Box.createVerticalStrut(20));
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT),save=UIHELPER.primaryBtn("🧾 Create Bill");
        cancel.addActionListener(ev->dlg.dispose());
        save.addActionListener(ev->{
            if(patients.isEmpty()){UIHELPER.showError(dlg,"No patients found.");return;}
            int pId=patients.get(fP.getSelectedIndex()).getId();
            try{double r=Double.parseDouble(fRoom.getText().trim()),d=Double.parseDouble(fDoc.getText().trim()),m=Double.parseDouble(fMed.getText().trim()),o=Double.parseDouble(fOther.getText().trim());
                double total=r+d+m+o;
                PreparedStatement ps=DatabaseManeger.getInstance().getConnection().prepareStatement(
                        "INSERT INTO billing (patient_id,issue_date,room_charges,doctor_charges,medicine_charges,other_charges,total_amount,paid_amount,payment_status,payment_method) VALUES (?,?,?,?,?,?,?,0,'Pending',?)");
                ps.setInt(1,pId);ps.setString(2,LocalDate.now().toString());ps.setDouble(3,r);ps.setDouble(4,d);ps.setDouble(5,m);ps.setDouble(6,o);ps.setDouble(7,total);ps.setString(8,(String)fMethod.getSelectedItem());
                if(ps.executeUpdate()>0){UIHELPER.showSuccess(dlg,"Bill created! Total: $"+String.format("%.2f",total));dlg.dispose();refresh();}else UIHELPER.showError(dlg,"Failed.");
            }catch(Exception e){UIHELPER.showError(dlg,"Enter valid numbers.");}
        });
        br.add(cancel);br.add(save);p.add(br);
        dlg.add(new JScrollPane(p));dlg.setVisible(true);
    }
    private void showPayDialog(int billId,double total){
        String input=JOptionPane.showInputDialog(this,String.format("Enter payment amount (Total: $%.2f):",total),"Record Payment",JOptionPane.QUESTION_MESSAGE);
        if(input==null)return;
        try{double paid=Double.parseDouble(input.trim());
            String status=paid>=total?"Paid":paid>0?"Partial":"Pending";
            PreparedStatement ps=DatabaseManeger.getInstance().getConnection().prepareStatement("UPDATE billing SET paid_amount=?,payment_status=? WHERE bill_id=?");
            ps.setDouble(1,paid);ps.setString(2,status);ps.setInt(3,billId);
            if(ps.executeUpdate()>0){UIHELPER.showSuccess(this,"Payment recorded! Status: "+status);refresh();}
        }catch(Exception e){UIHELPER.showError(this,"Invalid amount.");}
    }
}

// ══════════════════════════════════════════════════
//  RoomPanel
// ══════════════════════════════════════════════════
class RoomPanel extends JPanel implements Refreshable {
    private JTable table; private DefaultTableModel model;

    RoomPanel(hospitalapp app){setLayout(new BorderLayout());setBackground(hospitalapp.COL_BG);build();refresh();}
    private void build(){
        add(UIHELPER.pageHeader("🛏","Rooms","Hospital room availability and occupancy"),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setBackground(hospitalapp.COL_BG);body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));btns.setBackground(hospitalapp.COL_BG);
        JButton refresh2=UIHELPER.primaryBtn("↻ Refresh");refresh2.addActionListener(e->refresh());btns.add(refresh2);
        body.add(btns,BorderLayout.NORTH);
        String[] cols={"Room No","Type","Floor","Capacity","Occupied","Available Beds","Daily Rate","Status"};
        table=UIHELPER.makeTable(cols);model=(DefaultTableModel)table.getModel();
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }
    public void refresh(){
        model.setRowCount(0);
        try{ResultSet rs=DatabaseManeger.getInstance().getConnection().createStatement().executeQuery("SELECT * FROM rooms ORDER BY room_number");
            while(rs.next()){int cap=rs.getInt("capacity"),occ=rs.getInt("occupied");
                model.addRow(new Object[]{rs.getInt("room_number"),rs.getString("room_type"),rs.getInt("floor"),cap,occ,cap-occ,String.format("$%.2f",rs.getDouble("daily_rate")),occ<cap?"✅ Available":"🔴 Full"});}
        }catch(SQLException e){e.printStackTrace();}
    }
}