package cnlab;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;

public class AJavaProject {

    static final String URL = "jdbc:mysql://localhost:3306/ajavaproject";
    static final String USER = "root";
    static final String PASS = "Swamy@113";

    JFrame frame;
    public AJavaProject() {
        frame = new JFrame("AJavaProject");
        frame.setSize(1250, 720);
        frame.setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(88, 65, 201));
        header.setPreferredSize(new Dimension(1250, 80));

        JLabel title = new JLabel("  AJavaProject - Document Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel time = new JLabel("   Welcome User   ");
        time.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(time, BorderLayout.EAST);

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(6,1,5,5));
        sidebar.setBackground(new Color(28, 35, 63));
        sidebar.setPreferredSize(new Dimension(230,720));

        sidebar.add(createMenuButton("Dashboard"));
        sidebar.add(createMenuButton("Upload Document"));
        sidebar.add(createMenuButton("View Documents"));
        sidebar.add(createMenuButton("Update Document"));
        sidebar.add(createMenuButton("Delete Document"));
        sidebar.add(createMenuButton("Exit"));

        // ===== MAIN CONTENT =====
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(240, 242, 250));

        // Welcome Card (reduced gap)
        JPanel welcome = new JPanel(new BorderLayout());
        welcome.setBackground(Color.WHITE);
        welcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        welcome.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));

        JLabel wTitle = new JLabel("Welcome");
        wTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel wSub = new JLabel("Manage your documents easily and securely");

        JPanel wText = new JPanel(new GridLayout(2,1));
        wText.setBackground(Color.WHITE);
        wText.add(wTitle);
        wText.add(wSub);

        welcome.add(wText, BorderLayout.WEST);

        // Cards panel (bigger cards, less gap)
        JPanel cards = new JPanel(new GridLayout(1,5,15,15));
        cards.setBackground(new Color(240,242,250));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        cards.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));

        cards.add(createCard("Upload", new Color(46,204,113), e -> openUpload()));
        cards.add(createCard("View", new Color(52,152,219), e -> openView()));
        cards.add(createCard("Update", new Color(243,156,18), e -> openUpdate()));
        cards.add(createCard("Delete", new Color(231,76,60), e -> openDelete()));
        cards.add(createCard("Exit", new Color(155,89,182), e -> System.exit(0)));

        mainPanel.add(welcome);
        mainPanel.add(Box.createVerticalStrut(10)); // reduced gap ~60%
        mainPanel.add(cards);

        frame.add(header, BorderLayout.NORTH);
        frame.add(sidebar, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(45,50,90));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(200,50));
        return btn;
    }

    JPanel createCard(String title, Color color, ActionListener action) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
        panel.setPreferredSize(new Dimension(200,280)); // increased size

        JLabel label = new JLabel(title, JLabel.CENTER);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton btn = new JButton(title + " Now");
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(200,45)); // wider button
        btn.addActionListener(action);

        panel.add(label, BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    void openUpload() {
        JFileChooser fc = new JFileChooser();
        if(fc.showOpenDialog(null)==JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                
                Connection con = getConnection();
                String q = "INSERT INTO documents(F_Name, F_Path) VALUES(?,?)";
                PreparedStatement ps = con.prepareStatement(q);
                
                ps.setString(1, file.getName());
                ps.setString(2, file.getAbsolutePath());
                
                ps.executeUpdate();
                
                System.out.println("Inserted successfully");
                JOptionPane.showMessageDialog(frame, "Uploaded");
                con.close();
            } catch(Exception ex) { ex.printStackTrace(); }
        }
    }

    void openView() {
        JFrame f = new JFrame("View");
        f.setSize(600,300);
        
        f.setLayout(new BorderLayout());
        f.setLocationRelativeTo(null);
        
        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(52,152,219));
        
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(88,65,201));
        table.getTableHeader().setForeground(Color.WHITE);

        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Path");

        try {
            Connection con = getConnection();
            System.out.println("Connected DB: " + con.getCatalog());
            
            ResultSet rs = con.createStatement().executeQuery("SELECT id, F_Name, F_Path FROM documents");

            int count = 1;
            while(rs.next()) {
                model.addRow(new Object[]{
                    count++,   // 👈 change here
                    rs.getString("F_Name"),
                    rs.getString("F_Path")
                });
            }
            System.out.println("Total rows fetched: " + count);
            con.close();
        } catch(Exception e) { e.printStackTrace(); }

        JScrollPane sp = new JScrollPane(table);
        f.add(sp, BorderLayout.CENTER);
        f.setVisible(true);
        
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                String path = model.getValueAt(row, 2).toString();
                try {
                    Desktop.getDesktop().open(new File(path));
                } catch(Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    void openUpdate() {
        try {
            String id = JOptionPane.showInputDialog("Enter ID");

            if(id == null || id.trim().isEmpty()) return;

            Connection con = getConnection();
            String q = "SELECT F_Path FROM documents WHERE id=?";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setInt(1, Integer.parseInt(id));

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                String path = rs.getString("F_Path");
                File file = new File(path);

             
                if(!file.exists()) {
                    JOptionPane.showMessageDialog(frame, "File not found!");
                    return;
                }

              
                Desktop.getDesktop().open(file);

                JOptionPane.showMessageDialog(frame, 
                    "File opened. Edit and save it in your system.");

            } else {
                JOptionPane.showMessageDialog(frame, "Invalid ID!");
            }

            con.close();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    
    void openDelete() {
        String id = JOptionPane.showInputDialog("Enter ID");
        try {
            Connection con = getConnection();
            String q = "DELETE FROM documents WHERE id=?";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Deleted");
            con.close();
        } catch(Exception ex) { ex.printStackTrace(); }
    }

    public static void main(String[] args) {
        new AJavaProject();
    }
}
