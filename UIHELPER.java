package hospital.gui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class UIHELPER {

    public static JPanel makeCard(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(hospitalapp.COL_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2E8F0),1,true),
                BorderFactory.createEmptyBorder(16,16,16,16)));
        if (title!=null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(hospitalapp.FONT_HEADING); lbl.setForeground(hospitalapp.COL_TEXT);
            lbl.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    public static JPanel makeStatCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10,6));
        card.setBackground(hospitalapp.COL_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2E8F0),1,true),
                BorderFactory.createEmptyBorder(18,20,18,20)));
        JPanel left = new JPanel(new BorderLayout()); left.setBackground(hospitalapp.COL_CARD);
        JLabel iconLbl = new JLabel(icon); iconLbl.setFont(new Font("SansSerif",Font.PLAIN,28));
        left.add(iconLbl);
        JPanel right = new JPanel(new BorderLayout(0,4)); right.setBackground(hospitalapp.COL_CARD);
        JLabel valLbl = new JLabel(value); valLbl.setFont(hospitalapp.FONT_MONO); valLbl.setForeground(accent);
        JLabel lblLbl = new JLabel(label); lblLbl.setFont(hospitalapp.FONT_BODY); lblLbl.setForeground(hospitalapp.COL_MUTED);
        right.add(valLbl,BorderLayout.NORTH); right.add(lblLbl,BorderLayout.SOUTH);
        card.add(left,BorderLayout.WEST); card.add(right,BorderLayout.CENTER);
        return card;
    }

    public static JTable makeTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(hospitalapp.FONT_BODY); table.setRowHeight(32);
        table.setGridColor(new Color(0xE2E8F0)); table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false); table.setBackground(hospitalapp.COL_WHITE);
        table.setForeground(hospitalapp.COL_TEXT);
        table.setSelectionBackground(new Color(0xDBEAFE)); table.setSelectionForeground(hospitalapp.COL_TEXT);
        table.setIntercellSpacing(new Dimension(0,0));
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0xF1F5F9)); header.setForeground(hospitalapp.COL_MUTED);
        header.setFont(new Font("SansSerif",Font.BOLD,12));
        header.setPreferredSize(new Dimension(0,36)); header.setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c) {
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                if (!sel) setBackground(r%2==0 ? hospitalapp.COL_WHITE : new Color(0xF8FAFC));
                setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                return this;
            }
        });
        return table;
    }

    public static JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(hospitalapp.FONT_BODY); btn.setBackground(bg); btn.setForeground(fg);
        btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        btn.addMouseListener(new MouseAdapter() {
            Color orig = bg;
            public void mouseEntered(MouseEvent e) { btn.setBackground(orig.darker()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(orig); }
        });
        return btn;
    }

    public static JButton primaryBtn(String t) { return makeButton(t, hospitalapp.COL_ACCENT, Color.WHITE); }
    public static JButton successBtn(String t) { return makeButton(t, hospitalapp.COL_ACCENT2, Color.WHITE); }
    public static JButton dangerBtn(String t)  { return makeButton(t, hospitalapp.COL_DANGER, Color.WHITE); }
    public static JButton warnBtn(String t)    { return makeButton(t, hospitalapp.COL_WARN, Color.WHITE); }

    public static JPanel pageHeader(String icon, String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(hospitalapp.COL_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24,28,16,28));
        JLabel lbl = new JLabel(icon+"  "+title);
        lbl.setFont(hospitalapp.FONT_TITLE); lbl.setForeground(hospitalapp.COL_TEXT);
        JLabel sub = new JLabel(subtitle);
        sub.setFont(hospitalapp.FONT_BODY); sub.setForeground(hospitalapp.COL_MUTED);
        JPanel tp = new JPanel(new BorderLayout(0,4)); tp.setBackground(hospitalapp.COL_BG);
        tp.add(lbl,BorderLayout.NORTH); tp.add(sub,BorderLayout.SOUTH);
        panel.add(tp,BorderLayout.WEST); return panel;
    }

    public static JTextField makeSearchField(String hint) {
        JTextField tf = new JTextField(hint,20);
        tf.setFont(hospitalapp.FONT_BODY); tf.setForeground(hospitalapp.COL_MUTED);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCBD5E1),1,true),
                BorderFactory.createEmptyBorder(6,12,6,12)));
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { if(tf.getText().equals(hint)){tf.setText("");tf.setForeground(hospitalapp.COL_TEXT);} }
            public void focusLost(FocusEvent e)   { if(tf.getText().isEmpty()){tf.setText(hint);tf.setForeground(hospitalapp.COL_MUTED);} }
        });
        return tf;
    }

    public static JPanel formRow(String label, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(10,0));
        row.setBackground(hospitalapp.COL_WHITE);
        JLabel lbl = new JLabel(label); lbl.setFont(hospitalapp.FONT_BODY);
        lbl.setForeground(hospitalapp.COL_TEXT); lbl.setPreferredSize(new Dimension(140,30));
        row.add(lbl,BorderLayout.WEST); row.add(component,BorderLayout.CENTER);
        return row;
    }

    public static JTextField makeFormField() {
        JTextField tf = new JTextField();
        tf.setFont(hospitalapp.FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCBD5E1),1),
                BorderFactory.createEmptyBorder(5,8,5,8)));
        return tf;
    }

    public static JComboBox<String> makeCombo(String... options) {
        JComboBox<String> cb = new JComboBox<>(options);
        cb.setFont(hospitalapp.FONT_BODY); cb.setBackground(hospitalapp.COL_WHITE);
        return cb;
    }

    public static void showSuccess(Component p, String msg) {
        JOptionPane.showMessageDialog(p,msg,"Success",JOptionPane.INFORMATION_MESSAGE);
    }
    public static void showError(Component p, String msg) {
        JOptionPane.showMessageDialog(p,msg,"Error",JOptionPane.ERROR_MESSAGE);
    }
    public static int confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p,msg,"Confirm",JOptionPane.YES_NO_OPTION);
    }
}
