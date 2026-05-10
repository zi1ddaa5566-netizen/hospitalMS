package hospital.model;

public class patient extends person {
    private String bloodType;
    private String emergencyContact;
    private String medicalHistory;
    private String admissionDate;
    private String dischargeDate;
    private int roomNumber;
    private String status;

    public patient() { super(); }

    public patient(String name, int age, String gender, String phone, String email,
                   String address, String bloodType, String emergencyContact,
                   String medicalHistory, String admissionDate, int roomNumber, String status) {
        super(name, age, gender, phone, email, address);
        this.bloodType = bloodType; this.emergencyContact = emergencyContact;
        this.medicalHistory = medicalHistory; this.admissionDate = admissionDate;
        this.roomNumber = roomNumber; this.status = status;
    }

    public patient(int id, String name, int age, String gender, String phone, String email,
                   String address, String bloodType, String emergencyContact,
                   String medicalHistory, String admissionDate, String dischargeDate,
                   int roomNumber, String status) {
        super(id, name, age, gender, phone, email, address);
        this.bloodType = bloodType; this.emergencyContact = emergencyContact;
        this.medicalHistory = medicalHistory; this.admissionDate = admissionDate;
        this.dischargeDate = dischargeDate; this.roomNumber = roomNumber; this.status = status;
    }

    @Override public String getPersonType() { return "Patient"; }

    @Override
    public String getDisplayInfo() {
        return String.format("Patient: %s | Blood: %s | Room: %d | Status: %s | Admitted: %s",
                name, bloodType, roomNumber, status, admissionDate);
    }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
    public String getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(String admissionDate) { this.admissionDate = admissionDate; }
    public String getDischargeDate() { return dischargeDate; }
    public void setDischargeDate(String dischargeDate) { this.dischargeDate = dischargeDate; }
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}