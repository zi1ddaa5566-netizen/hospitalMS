package hospital.gui;

import hospital.db.DatabaseManeger;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class hospitalapp extends JFrame {

    static final Color COL_BG       = new Color(0xF0F4F8);
    static final Color COL_SIDEBAR  = new Color(0x1A2B4A);
    static final Color COL_ACCENT   = new Color(0x2563EB);
    static final Color COL_ACCENT2  = new Color(0x10B981);
    static final Color COL_DANGER   = new Color(0xEF4444);
    static final Color COL_WARN     = new Color(0xF59E0B);
    static final Color COL_WHITE    = Color.WHITE;
    static final Color COL_TEXT     = new Color(0x1E293B);
    static final Color COL_MUTED    = new Color(0x64748B);
    static final Color COL_CARD     = new Color(0xFFFFFF);
    static final Color COL_HOVER    = new Color(0x2D4A7A);
    static final Color COL_SELECTED = new Color(0x3B82F6);
    static final Font  FONT_TITLE   = new Font("SansSerif",Font.BOLD,22);
    static final Font  FONT_HEADING = new Font("SansSerif",Font.BOLD,15);
    static final Font  FONT_BODY    = new Font("SansSerif",Font.PLAIN,13);
    static final Font  FONT_SMALL   = new Font("SansSerif",Font.PLAIN,11);
    static final Font  FONT_MONO    = new Font("Monospaced",Font.BOLD,26);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel   = new JPanel(cardLayout);

    public hospitalapp() {
        setTitle("🏥  Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280,780);
        setMinimumSize(new Dimension(1100,680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        contentPanel.setBackground(COL_BG);
        add(contentPanel, BorderLayout.CENTER);

        contentPanel.add(new DashboardPanal(this),    "dashboard");
        contentPanel.add(new patientpanal(this),      "patients");
        contentPanel.add(new DoctorPanel(this),       "doctors");
        contentPanel.add(new StaffPanel(this),        "staff");
        contentPanel.add(new AppointmentPanel(this),  "appointments");
        contentPanel.add(new MedicalRecordPanel(this),"records");
        contentPanel.add(new BillingPanel(this),      "billing");
        contentPanel.add(new RoomPanel(this),         "rooms");

        cardLayout.show(contentPanel,"dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setBackground(COL_SIDEBAR);
        sb.setPreferredSize(new Dimension(210,0));
        sb.setLayout(new BoxLayout(sb,BoxLayout.Y_AXIS));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logo.setBackground(COL_SIDEBAR);
        logo.setBorder(BorderFactory.createEmptyBorder(24,10,20,10));
        logo.add(new JLabel("🏥") {{ setFont(new Font("SansSerif",Font.PLAIN,30)); }});
        logo.add(new JLabel("<html><b style='font-size:13px;color:white'>HOSPITAL</b><br><span style='font-size:10px;color:#94A3B8'>Management System</span></html>"));
        sb.add(logo);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x2D4A7A));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        sb.add(sep);
        sb.add(Box.createVerticalStrut(12));

        String[][] nav = {
                {"🏠","Dashboard",   "dashboard"},
                {"👤","Patients",    "patients"},
                {"🩺","Doctors",     "doctors"},
                {"👨‍⚕️","Staff",   "staff"},
                {"📅","Appointments","appointments"},
                {"📋","Med. Records","records"},
                {"💳","Billing",     "billing"},
                {"🛏","Rooms",       "rooms"},
        };
        ButtonGroup bg = new ButtonGroup();
        for (String[] item : nav) {
            JToggleButton btn = navBtn(item[0],item[1],item[2]);
            bg.add(btn); sb.add(btn);
        }
        sb.add(Box.createVerticalGlue());
        JLabel ver = new JLabel("v1.0  |  SQLite",SwingConstants.CENTER);
        ver.setFont(FONT_SMALL); ver.setForeground(new Color(0x64748B));
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        ver.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));
        sb.add(ver);
        return sb;
    }

    private JToggleButton navBtn(String icon, String label, String card) {
        JToggleButton btn = new JToggleButton(icon+"  "+label);
        btn.setFont(FONT_BODY); btn.setForeground(new Color(0xCBD5E1));
        btn.setBackground(COL_SIDEBAR); btn.setBorderPainted(false);
        btn.setFocusPainted(false); btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        btn.setBorder(BorderFactory.createEmptyBorder(8,20,8,10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if(!btn.isSelected()) btn.setBackground(COL_HOVER); }
            public void mouseExited(MouseEvent e)  { if(!btn.isSelected()) btn.setBackground(COL_SIDEBAR); }
        });
        btn.addActionListener(e -> { btn.setBackground(COL_SELECTED); btn.setForeground(COL_WHITE); cardLayout.show(contentPanel,card); });
        btn.addItemListener(e -> {
            if(btn.isSelected()) { btn.setBackground(COL_SELECTED); btn.setForeground(COL_WHITE); }
            else { btn.setBackground(COL_SIDEBAR); btn.setForeground(new Color(0xCBD5E1)); }
        });
        return btn;
    }

    public void navigate(String card) { cardLayout.show(contentPanel,card); }

    public static void main(String[] args) {
        DatabaseManeger.getInstance();
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new hospitalapp().setVisible(true));
    }
}

interface Refreshable { void refresh(); }
