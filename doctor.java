package hospital.model;

public class doctor extends person {
    private String specialization;
    private String licenseNumber;
    private String department;
    private double salary;
    private boolean available;

    public doctor() { super(); }

    public doctor(String name, int age, String gender, String phone, String email,
                  String address, String specialization, String licenseNumber,
                  String department, double salary, boolean available) {
        super(name, age, gender, phone, email, address);
        this.specialization = specialization; this.licenseNumber = licenseNumber;
        this.department = department; this.salary = salary; this.available = available;
    }

    public doctor(int id, String name, int age, String gender, String phone, String email,
                  String address, String specialization, String licenseNumber,
                  String department, double salary, boolean available) {
        super(id, name, age, gender, phone, email, address);
        this.specialization = specialization; this.licenseNumber = licenseNumber;
        this.department = department; this.salary = salary; this.available = available;
    }

    @Override public String getPersonType() { return "Doctor"; }

    @Override
    public String getDisplayInfo() {
        return String.format("Dr. %s | %s | Dept: %s | License: %s | %s",
                name, specialization, department, licenseNumber, available ? "Available" : "Busy");
    }

    public String getDoctorTitle() { return "Dr. " + name + " (" + specialization + ")"; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String s) { this.specialization = s; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String l) { this.licenseNumber = l; }
    public String getDepartment() { return department; }
    public void setDepartment(String d) { this.department = d; }
    public double getSalary() { return salary; }
    public void setSalary(double s) { this.salary = s; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean a) { this.available = a; }
}
