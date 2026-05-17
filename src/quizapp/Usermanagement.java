/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package quizapp;

/**
 *
 * @author MR.Robo
 */
public class Usermanagement extends javax.swing.JFrame {

    /**
     * Creates new form Usermanagement
     */
    public Usermanagement() {
        initComponents();
        myInitComponents();
    }

    private javax.swing.JTextField txtUsername;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTable table;
    private javax.swing.table.DefaultTableModel model;

    private void myInitComponents() {
        setTitle("بەڕێوەبردنی بەکارهێنەران");
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        javax.swing.JPanel mainPanel = new javax.swing.JPanel(new java.awt.BorderLayout(10, 10));
        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        javax.swing.JLabel lblTitle = new javax.swing.JLabel("بەڕێوەبردنی بەکارهێنەران", javax.swing.SwingConstants.CENTER);
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        mainPanel.add(lblTitle, java.awt.BorderLayout.NORTH);
        
        // Top Panel for adding user
        javax.swing.JPanel topPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 10));
        topPanel.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        
        javax.swing.JLabel lblUser = new javax.swing.JLabel("یوزەرنەیم:");
        lblUser.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtUsername = new javax.swing.JTextField(15);
        
        javax.swing.JLabel lblPass = new javax.swing.JLabel("وشەی نهێنی:");
        lblPass.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtPassword = new javax.swing.JPasswordField(15);
        
        javax.swing.JButton btnAdd = new javax.swing.JButton("زیادکردن");
        btnAdd.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnAdd.setBackground(new java.awt.Color(46, 204, 113));
        btnAdd.setForeground(java.awt.Color.WHITE);
        btnAdd.addActionListener(e -> addUser());
        
        topPanel.add(lblUser);
        topPanel.add(txtUsername);
        topPanel.add(lblPass);
        topPanel.add(txtPassword);
        topPanel.add(btnAdd);
        
        // Table
        String[] columns = {"وشەی نهێنی", "یوزەرنەیم", "ID"};
        model = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new javax.swing.JTable(model);
        table.setRowHeight(30);
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        table.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        table.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        
        javax.swing.JPanel centerPanel = new javax.swing.JPanel(new java.awt.BorderLayout());
        centerPanel.add(topPanel, java.awt.BorderLayout.NORTH);
        centerPanel.add(new javax.swing.JScrollPane(table), java.awt.BorderLayout.CENTER);
        
        mainPanel.add(centerPanel, java.awt.BorderLayout.CENTER);
        
        // Buttons
        javax.swing.JPanel btnPanel = new javax.swing.JPanel();
        
        javax.swing.JButton btnDelete = new javax.swing.JButton("سڕینەوە");
        btnDelete.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnDelete.setBackground(new java.awt.Color(231, 76, 60));
        btnDelete.setForeground(java.awt.Color.WHITE);
        btnDelete.addActionListener(e -> deleteSelected());
        
        javax.swing.JButton btnBack = new javax.swing.JButton("گەڕانەوە");
        btnBack.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnBack.setBackground(new java.awt.Color(52, 152, 219));
        btnBack.setForeground(java.awt.Color.WHITE);
        btnBack.addActionListener(e -> {
            new Dashboardpage().setVisible(true);
            this.dispose();
        });
        
        btnPanel.add(btnDelete);
        btnPanel.add(btnBack);
        mainPanel.add(btnPanel, java.awt.BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        
        loadData();
    }
    
    private void loadData() {
        model.setRowCount(0);
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
             
             while(rs.next()) {
                 model.addRow(new Object[]{
                     rs.getString("password"),
                     rs.getString("username"),
                     rs.getInt("id")
                 });
             }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "هەڵە لە هێنانی زانیاریەکان", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void addUser() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());
        
        if (user.isEmpty() || pass.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "تکایە هەموو خانەکان پڕبکەرەوە", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pst = conn.prepareStatement("INSERT INTO users (username, password) VALUES (?,?)")) {
             
             pst.setString(1, user);
             pst.setString(2, pass);
             pst.executeUpdate();
             javax.swing.JOptionPane.showMessageDialog(this, "بەکارهێنەر بە سەرکەوتووی زیادکرا");
             
             txtUsername.setText("");
             txtPassword.setText("");
             loadData();
             
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "هەڵە لە زیادکردنی بەکارهێنەر", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "تکایە سەرەتا بەکارهێنەرێک هەڵبژێرە", "ئاگاداری", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) model.getValueAt(row, 2); // ID column is index 2
        
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "دڵنیای لە سڕینەوەی ئەم بەکارهێنەرە؟", "دڵنیابوونەوە", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
                 
                 pst.setInt(1, id);
                 pst.executeUpdate();
                 javax.swing.JOptionPane.showMessageDialog(this, "بە سەرکەوتووی سڕایەوە");
                 loadData();
                 
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "هەڵە لە سڕینەوە", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Usermanagement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Usermanagement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Usermanagement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Usermanagement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Usermanagement().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
