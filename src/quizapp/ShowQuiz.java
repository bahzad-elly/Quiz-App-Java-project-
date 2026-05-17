package quizapp;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.*;

public class ShowQuiz extends JFrame {

    private JLabel lblQuestion;
    private JRadioButton r1, r2, r3, r4;
    private ButtonGroup bg;
    private JButton btnNext;
    private JLabel lblTimer;
    private Timer timer;

    private ArrayList<Question> questionsList;
    private int currentIndex = 0;
    private int score = 0;
    private int timeLeft;

    public ShowQuiz() {
        setTitle("تاقیکردنەوە");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        questionsList = new ArrayList<>();
        loadQuestions();

        if (questionsList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "هیچ پرسیارێک بوونی نییە");
            new Dashboardpage().setVisible(true);
            return;
        }

        myInitComponents();
        showQuestion(currentIndex);
    }

    private void myInitComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header with Timer
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("تاقیکردنەوە", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        lblTimer = new JLabel("کات: 0");
        lblTimer.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTimer.setForeground(Color.RED);
        
        topPanel.add(lblTitle, BorderLayout.CENTER);
        topPanel.add(lblTimer, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center Panel for Question and Options
        JPanel centerPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        centerPanel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        
        lblQuestion = new JLabel("", SwingConstants.RIGHT);
        lblQuestion.setFont(new Font("Segoe UI", Font.BOLD, 18));
        centerPanel.add(lblQuestion);

        r1 = new JRadioButton();
        r2 = new JRadioButton();
        r3 = new JRadioButton();
        r4 = new JRadioButton();
        
        Font optFont = new Font("Segoe UI", Font.PLAIN, 16);
        r1.setFont(optFont); r1.setHorizontalAlignment(SwingConstants.RIGHT);
        r2.setFont(optFont); r2.setHorizontalAlignment(SwingConstants.RIGHT);
        r3.setFont(optFont); r3.setHorizontalAlignment(SwingConstants.RIGHT);
        r4.setFont(optFont); r4.setHorizontalAlignment(SwingConstants.RIGHT);

        bg = new ButtonGroup();
        bg.add(r1); bg.add(r2); bg.add(r3); bg.add(r4);

        centerPanel.add(r1);
        centerPanel.add(r2);
        centerPanel.add(r3);
        centerPanel.add(r4);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom panel for Next button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnNext = new JButton("دواتر");
        btnNext.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnNext.setBackground(new Color(52, 152, 219));
        btnNext.setForeground(Color.WHITE);
        btnNext.addActionListener(e -> nextQuestion());
        
        JButton btnQuit = new JButton("چوونەدەرەوە لە تاقیکردنەوە");
        btnQuit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnQuit.setBackground(new Color(231, 76, 60));
        btnQuit.setForeground(Color.WHITE);
        btnQuit.addActionListener(e -> {
            stopTimer();
            new Dashboardpage().setVisible(true);
            this.dispose();
        });

        bottomPanel.add(btnNext);
        bottomPanel.add(btnQuit);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void loadQuestions() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM quizzes")) {

            while (rs.next()) {
                Question q = new Question();
                q.id = rs.getInt("id");
                q.question = rs.getString("question");
                q.opt1 = rs.getString("option1");
                q.opt2 = rs.getString("option2");
                q.opt3 = rs.getString("option3");
                q.opt4 = rs.getString("option4");
                q.correct = rs.getString("correct_answer");
                q.timeLimit = rs.getInt("time_limit");
                questionsList.add(q);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showQuestion(int index) {
        bg.clearSelection();
        Question q = questionsList.get(index);
        lblQuestion.setText((index + 1) + "- " + q.question);
        r1.setText(q.opt1);
        r2.setText(q.opt2);
        r3.setText(q.opt3);
        r4.setText(q.opt4);

        if (index == questionsList.size() - 1) {
            btnNext.setText("کۆتایی هێنان");
        }

        startTimer(q.timeLimit);
    }

    private void startTimer(int seconds) {
        stopTimer();
        timeLeft = seconds;
        lblTimer.setText("کات: " + timeLeft);

        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                lblTimer.setText("کات: " + timeLeft);
                if (timeLeft <= 0) {
                    stopTimer();
                    nextQuestion();
                }
            }
        });
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    private void nextQuestion() {
        stopTimer();
        Question q = questionsList.get(currentIndex);
        
        // Check answer
        String selected = "";
        if (r1.isSelected()) selected = r1.getText();
        else if (r2.isSelected()) selected = r2.getText();
        else if (r3.isSelected()) selected = r3.getText();
        else if (r4.isSelected()) selected = r4.getText();

        if (selected.equals(q.correct)) {
            score++;
        }

        currentIndex++;
        if (currentIndex < questionsList.size()) {
            showQuestion(currentIndex);
        } else {
            // Finish quiz
            ResutlQuiz.totalScore = score;
            ResutlQuiz.totalQuestions = questionsList.size();
            new ResutlQuiz().setVisible(true);
            this.dispose();
        }
    }

    class Question {
        int id;
        String question, opt1, opt2, opt3, opt4, correct;
        int timeLimit;
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ShowQuiz().setVisible(true);
            }
        });
    }
}
