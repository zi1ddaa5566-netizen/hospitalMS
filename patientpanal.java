package hospital.gui;

import hospital.dao.patientdao;
import hospital.model.patient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class patientpanal extends JPanel implements Refreshable {
    private final patientdao dao = new patientdao();
    private JTable table; private DefaultTableModel model; private JTextField searchField;

    public patientpanal(hospitalapp app) {
        setLayout(new BorderLayout()); setBackground(hospitalapp.COL_BG); build(); refresh();
    }

    private void build() {
        add(UIHELPER.pageHeader("👤","Patients","Manage patient registrations and records"),BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0,12));
        body.setBackground(hospitalapp.COL_BG);
        body.setBorder(BorderFactory.createEmptyBorder(0,28,24,28));

        JPanel toolbar = new JPanel(new BorderLayout(12,0));
        toolbar.setBackground(hospitalapp.COL_BG);
        searchField = UIHELPER.makeSearchField("🔍  Search by name, phone, blood type...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e){search();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){search();}
            public void insertUpdate(javax.swing.event.DocumentEvent e){search();}
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btns.setBackground(hospitalapp.COL_BG);
        JButton addBtn=UIHELPER.primaryBtn("➕ Add Patient");
        JButton editBtn=UIHELPER.warnBtn("✏ Edit");
        JButton deleteBtn=UIHELPER.dangerBtn("🗑 Delete");
        JButton refreshBtn=UIHELPER.makeButton("↻ Refresh",new Color(0x6B7280),Color.WHITE);

        addBtn.addActionListener(e->showDialog(null));
        editBtn.addActionListener(e->{
            int row=table.getSelectedRow(); if(row<0){UIHELPER.showError(this,"Select a patient.");return;}
            patient p=dao.getPatientById((int)model.getValueAt(row,0));
            if(p!=null) showDialog(p);
        });
        deleteBtn.addActionListener(e->{
            int row=table.getSelectedRow(); if(row<0){UIHELPER.showError(this,"Select a patient.");return;}
            int id=(int)model.getValueAt(row,0); String name=(String)model.getValueAt(row,1);
            if(UIHELPER.confirm(this,"Delete patient '"+name+"'?")==JOptionPane.YES_OPTION)
                if(dao.deletePatient(id)){UIHELPER.showSuccess(this,"Deleted.");refresh();}
                else UIHELPER.showError(this,"Failed.");
        });
        refreshBtn.addActionListener(e->refresh());
        btns.add(addBtn); btns.add(editBtn); btns.add(deleteBtn); btns.add(refreshBtn);
        toolbar.add(searchField,BorderLayout.CENTER); toolbar.add(btns,BorderLayout.EAST);
        body.add(toolbar,BorderLayout.NORTH);

        String[] cols={"ID","Name","Age","Gender","Blood","Phone","Room","Admission","Status"};
        table=UIHELPER.makeTable(cols); model=(DefaultTableModel)table.getModel();
        int[] widths={50,160,50,70,60,110,60,100,100};
        for(int i=0;i<widths.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        add(body,BorderLayout.CENTER);
    }

    private void search(){
        String t=searchField.getText().trim();
        if(t.isEmpty()||t.startsWith("🔍")){refresh();return;}
        populateTable(dao.searchPatients(t));
    }

    @Override public void refresh(){ populateTable(dao.getAllPatients()); }

    private void populateTable(List<patient> list){
        model.setRowCount(0);
        for(patient p:list) model.addRow(new Object[]{p.getId(),p.getName(),p.getAge(),
                p.getGender(),p.getBloodType(),p.getPhone(),p.getRoomNumber(),p.getAdmissionDate(),p.getStatus()});
    }

    private void showDialog(patient ex){
        boolean isEdit=ex!=null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),isEdit?"Edit Patient":"Register Patient",true);
        dlg.setSize(560,620); dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(hospitalapp.COL_WHITE); p.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));

        JTextField fName=UIHELPER.makeFormField(), fAge=UIHELPER.makeFormField(),
                fPhone=UIHELPER.makeFormField(), fEmail=UIHELPER.makeFormField(),
                fAddr=UIHELPER.makeFormField(), fEmergency=UIHELPER.makeFormField(),
                fRoom=UIHELPER.makeFormField(), fAdmit=UIHELPER.makeFormField();
        JComboBox<String> fGender=UIHELPER.makeCombo("Male","Female","croissant");
        JComboBox<String> fBlood=UIHELPER.makeCombo("A+","A-","B+","B-","AB+","AB-","O+","O-","Unknown");
        JComboBox<String> fStatus=UIHELPER.makeCombo("Admitted","Under Treatment","Critical","Discharged");
        JTextArea fHistory=new JTextArea(3,20); fHistory.setFont(hospitalapp.FONT_BODY); fHistory.setLineWrap(true);
        fAdmit.setText(LocalDate.now().toString());

        if(isEdit){
            fName.setText(ex.getName()); fAge.setText(String.valueOf(ex.getAge()));
            fGender.setSelectedItem(ex.getGender()); fPhone.setText(ex.getPhone());
            fEmail.setText(ex.getEmail()); fAddr.setText(ex.getAddress());
            fBlood.setSelectedItem(ex.getBloodType()); fEmergency.setText(ex.getEmergencyContact());
            fHistory.setText(ex.getMedicalHistory()); fRoom.setText(String.valueOf(ex.getRoomNumber()));
            fAdmit.setText(ex.getAdmissionDate()); fStatus.setSelectedItem(ex.getStatus());
        }

        p.add(UIHELPER.formRow("Full Name *",fName));    p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Age *",fAge));           p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Gender",fGender));       p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Phone",fPhone));         p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Email",fEmail));         p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Address",fAddr));        p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Blood Type",fBlood));    p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Emergency Contact",fEmergency)); p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Medical History",new JScrollPane(fHistory))); p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Room Number",fRoom));    p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Admission Date",fAdmit)); p.add(Box.createVerticalStrut(10));
        p.add(UIHELPER.formRow("Status",fStatus));       p.add(Box.createVerticalStrut(20));

        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); br.setBackground(hospitalapp.COL_WHITE);
        JButton cancel=UIHELPER.makeButton("Cancel",new Color(0xE5E7EB), hospitalapp.COL_TEXT);
        JButton save=UIHELPER.primaryBtn(isEdit?"💾 Save Changes":"✅ Register");
        cancel.addActionListener(e->dlg.dispose());
        save.addActionListener(e->{
            String name=fName.getText().trim(),ageStr=fAge.getText().trim();
            if(name.isEmpty()||ageStr.isEmpty()){UIHELPER.showError(dlg,"Name and Age are required.");return;}
            int age; try{age=Integer.parseInt(ageStr);}catch(NumberFormatException ex2){UIHELPER.showError(dlg,"Age must be a number.");return;}
            int room; try{room=Integer.parseInt(fRoom.getText().trim());}catch(NumberFormatException ex2){room=0;}
            patient pat=new patient(name,age,(String)fGender.getSelectedItem(),fPhone.getText().trim(),
                    fEmail.getText().trim(),fAddr.getText().trim(),(String)fBlood.getSelectedItem(),
                    fEmergency.getText().trim(),fHistory.getText().trim(),fAdmit.getText().trim(),room,(String)fStatus.getSelectedItem());
            boolean ok; if(isEdit){pat.setId(ex.getId());ok=dao.updatePatient(pat);}else ok=dao.addPatient(pat);
            if(ok){UIHELPER.showSuccess(dlg,isEdit?"Patient updated!":"Patient registered!");dlg.dispose();refresh();}
            else UIHELPER.showError(dlg,"Operation failed.");
        });
        br.add(cancel); br.add(save); p.add(br);
        dlg.add(new JScrollPane(p)); dlg.setVisible(true);
    }
}
