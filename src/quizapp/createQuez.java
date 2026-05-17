/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package quizapp;

/**
 *
 * @author MR.Robo
 */
public class createQuez extends javax.swing.JFrame {

    /**
     * Creates new form createQuez
     */
    public createQuez() {
        initComponents();
        myInitComponents();
    }

    private javax.swing.JTextField txtQuestion, txtOpt1, txtOpt2, txtOpt3, txtOpt4, txtTime;
    private javax.swing.JComboBox<String> cbCorrect;

    private void myInitComponents() {
        setTitle("زیادکردنی پرسیار");
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        javax.swing.JPanel mainPanel = new javax.swing.JPanel(new java.awt.BorderLayout());
        
        // Header
        javax.swing.JLabel lblTitle = new javax.swing.JLabel("زیادکردنی پرسیاری نوێ", javax.swing.SwingConstants.CENTER);
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        lblTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(lblTitle, java.awt.BorderLayout.NORTH);
        
        // Form Panel
        javax.swing.JPanel formPanel = new javax.swing.JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.insets = new java.awt.Insets(10, 10, 10, 10);
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        
        // Labels and Fields (RTL Order for Kurdish)
        String[] labels = {
            "دەقی پرسیار:", "هەڵبژاردەی ١:", "هەڵبژاردەی ٢:", "هەڵبژاردەی ٣:", "هەڵبژاردەی ٤:", "وەڵامی ڕاست:", "کاتی پرسیار (بە چرکە):"
        };
        
        txtQuestion = new javax.swing.JTextField(30);
        txtOpt1 = new javax.swing.JTextField(30);
        txtOpt2 = new javax.swing.JTextField(30);
        txtOpt3 = new javax.swing.JTextField(30);
        txtOpt4 = new javax.swing.JTextField(30);
        txtTime = new javax.swing.JTextField(30);
        
        cbCorrect = new javax.swing.JComboBox<>(new String[]{"هەڵبژاردەی ١", "هەڵبژاردەی ٢", "هەڵبژاردەی ٣", "هەڵبژاردەی ٤"});
        
        java.awt.Component[] fields = {txtQuestion, txtOpt1, txtOpt2, txtOpt3, txtOpt4, cbCorrect, txtTime};
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 1; gbc.gridy = i;
            gbc.anchor = java.awt.GridBagConstraints.EAST;
            javax.swing.JLabel lbl = new javax.swing.JLabel(labels[i]);
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
            formPanel.add(lbl, gbc);
            
            gbc.gridx = 0; gbc.gridy = i;
            gbc.anchor = java.awt.GridBagConstraints.WEST;
            if(fields[i] instanceof javax.swing.JTextField) {
                ((javax.swing.JTextField)fields[i]).setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
            }
            formPanel.add(fields[i], gbc);
        }
        
        mainPanel.add(formPanel, java.awt.BorderLayout.CENTER);
        
        // Buttons Panel
        javax.swing.JPanel btnPanel = new javax.swing.JPanel();
        javax.swing.JButton btnSave = new javax.swing.JButton("پاشەکەوتکردن");
        btnSave.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnSave.setBackground(new java.awt.Color(46, 204, 113));
        btnSave.setForeground(java.awt.Color.WHITE);
        btnSave.addActionListener(e -> saveQuestion());
        
        javax.swing.JButton btnBack = new javax.swing.JButton("گەڕانەوە");
        btnBack.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnBack.setBackground(new java.awt.Color(231, 76, 60));
        btnBack.setForeground(java.awt.Color.WHITE);
        btnBack.addActionListener(e -> {
            new Dashboardpage().setVisible(true);
            this.dispose();
        });
        
        btnPanel.add(btnSave);
        btnPanel.add(btnBack);
        mainPanel.add(btnPanel, java.awt.BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private void saveQuestion() {
        String q = txtQuestion.getText();
        String o1 = txtOpt1.getText();
        String o2 = txtOpt2.getText();
        String o3 = txtOpt3.getText();
        String o4 = txtOpt4.getText();
        String timeStr = txtTime.getText();
        
        if (q.isEmpty() || o1.isEmpty() || o2.isEmpty() || o3.isEmpty() || o4.isEmpty() || timeStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "تکایە هەموو خانەکان پڕبکەرەوە", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int timeLimit;
        try {
            timeLimit = Integer.parseInt(timeStr);
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "تکایە کات بە ژمارە بنووسە", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Determine correct answer text based on selection
        int correctIndex = cbCorrect.getSelectedIndex();
        String correctAnswer = "";
        switch(correctIndex) {
            case 0: correctAnswer = o1; break;
            case 1: correctAnswer = o2; break;
            case 2: correctAnswer = o3; break;
            case 3: correctAnswer = o4; break;
        }
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pst = conn.prepareStatement("INSERT INTO quizzes (question, option1, option2, option3, option4, correct_answer, time_limit) VALUES (?,?,?,?,?,?,?)")) {
             
             pst.setString(1, q);
             pst.setString(2, o1);
             pst.setString(3, o2);
             pst.setString(4, o3);
             pst.setString(5, o4);
             pst.setString(6, correctAnswer);
             pst.setInt(7, timeLimit);
             
             pst.executeUpdate();
             javax.swing.JOptionPane.showMessageDialog(this, "پرسیارەکە بە سەرکەوتووی زیادکرا");
             
             // clear fields
             txtQuestion.setText("");
             txtOpt1.setText("");
             txtOpt2.setText("");
             txtOpt3.setText("");
             txtOpt4.setText("");
             txtTime.setText("");
             cbCorrect.setSelectedIndex(0);
             
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "هەڵە لە پاشەکەوتکردن", "هەڵە", javax.swing.JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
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
            java.util.logging.Logger.getLogger(createQuez.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(createQuez.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(createQuez.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(createQuez.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new createQuez().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
