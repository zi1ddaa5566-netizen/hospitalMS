package hospital.db;

import java.sql.*;

public class DatabaseManeger {
    private static final String DB_URL = "jdbc:sqlite:hospital.db";
    private static DatabaseManeger instance;
    private Connection connection;

    private DatabaseManeger() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON;");
            createTables();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database: " + e.getMessage());
        }
    }

    public static DatabaseManeger getInstance() {
        if (instance == null) instance = new DatabaseManeger();
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS persons (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL, age INTEGER NOT NULL, gender TEXT NOT NULL,
                phone TEXT, email TEXT, address TEXT, person_type TEXT NOT NULL
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                patient_id INTEGER PRIMARY KEY,
                blood_type TEXT, emergency_contact TEXT, medical_history TEXT,
                admission_date TEXT, discharge_date TEXT, room_number INTEGER,
                status TEXT DEFAULT 'Admitted',
                FOREIGN KEY (patient_id) REFERENCES persons(id) ON DELETE CASCADE
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS doctors (
                doctor_id INTEGER PRIMARY KEY,
                specialization TEXT NOT NULL, license_number TEXT UNIQUE NOT NULL,
                department TEXT, salary REAL, available INTEGER DEFAULT 1,
                FOREIGN KEY (doctor_id) REFERENCES persons(id) ON DELETE CASCADE
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS staff (
                staff_id INTEGER PRIMARY KEY,
                role TEXT NOT NULL, department TEXT, salary REAL, shift TEXT,
                FOREIGN KEY (staff_id) REFERENCES persons(id) ON DELETE CASCADE
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS rooms (
                room_number INTEGER PRIMARY KEY, room_type TEXT NOT NULL,
                capacity INTEGER DEFAULT 1, occupied INTEGER DEFAULT 0,
                daily_rate REAL, floor INTEGER
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS appointments (
                appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL, doctor_id INTEGER NOT NULL,
                appointment_date TEXT NOT NULL, appointment_time TEXT NOT NULL,
                reason TEXT, status TEXT DEFAULT 'Scheduled', notes TEXT,
                FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
                FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS medical_records (
                record_id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL, doctor_id INTEGER NOT NULL,
                visit_date TEXT NOT NULL, diagnosis TEXT, prescription TEXT,
                treatment TEXT, notes TEXT,
                FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
                FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS billing (
                bill_id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL, issue_date TEXT NOT NULL,
                room_charges REAL DEFAULT 0, doctor_charges REAL DEFAULT 0,
                medicine_charges REAL DEFAULT 0, other_charges REAL DEFAULT 0,
                total_amount REAL, paid_amount REAL DEFAULT 0,
                payment_status TEXT DEFAULT 'Pending', payment_method TEXT,
                FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
            )""");

        stmt.close();
        seedRooms();
    }

    private void seedRooms() throws SQLException {
        ResultSet rs = connection.createStatement().executeQuery("SELECT COUNT(*) as cnt FROM rooms");
        if (rs.getInt("cnt") == 0) {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO rooms (room_number,room_type,capacity,daily_rate,floor) VALUES (?,?,?,?,?)");
            Object[][] rooms = {
                    {101,"General",4,50.0,1},{102,"General",4,50.0,1},{103,"General",4,50.0,1},
                    {201,"Semi-Private",2,100.0,2},{202,"Semi-Private",2,100.0,2},{203,"Semi-Private",2,100.0,2},
                    {301,"Private",1,200.0,3},{302,"Private",1,200.0,3},{303,"Private",1,200.0,3},
                    {401,"ICU",1,500.0,4},{402,"ICU",1,500.0,4},{501,"Operating",1,1000.0,5}
            };
            for (Object[] r : rooms) {
                ps.setInt(1,(int)r[0]); ps.setString(2,(String)r[1]);
                ps.setInt(3,(int)r[2]); ps.setDouble(4,(double)r[3]); ps.setInt(5,(int)r[4]);
                ps.executeUpdate();
            }
            ps.close();
        }
    }

    public void close() {
        try { if (connection != null) connection.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
}
