import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * NexusApp - Messenger clone using Java Swing.
 * Features: Modern rounded UI, Animated 3D Cube Loader, Version check & Auto-update from GitHub.
 */
public class NexusApp extends JFrame {

    // --- Configuration ---
    private static final String GITHUB_RAW_URL = "https://raw.githubusercontent.com/YOUR_USER/YOUR_REPO/main/NexusApp.java";
    private static final String CURRENT_FILE_NAME = "NexusApp.java";

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoadingOverlay loadingOverlay;

    // Discord Palette
    public static final Color BG_DARKER = new Color(30, 31, 34);
    public static final Color BG_DARK = new Color(43, 45, 49);
    public static final Color BG_MEDIUM = new Color(49, 51, 56);
    public static final Color BG_LIGHT = new Color(56, 58, 64);
    public static final Color ACCENT = new Color(88, 101, 242);
    public static final Color TEXT_MAIN = new Color(219, 222, 225);
    public static final Color TEXT_MUTED = new Color(148, 155, 164);

    public NexusApp() {
        setTitle("Nexus | Messenger & Auto-Updater");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Создаем слои
        loadingOverlay = new LoadingOverlay();
        mainPanel.add(loadingOverlay, "LOADING");
        mainPanel.add(createAuthPanel(), "AUTH");
        mainPanel.add(createMessengerPanel(), "MESSENGER");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOADING");

        // Запуск проверки обновлений в отдельном потоке, чтобы не блокировать анимацию
        new Thread(this::checkForUpdates).start();
    }

    private void checkForUpdates() {
        System.out.println("Checking for updates...");
        try {
            // Имитация задержки для демонстрации красивой анимации куба
            Thread.sleep(3000); 

            String localContent = readFile(CURRENT_FILE_NAME);
            URL url = new URL(GITHUB_RAW_URL);
            StringBuilder remoteBuilder = new StringBuilder();
            
            try (Scanner scanner = new Scanner(url.openStream(), StandardCharsets.UTF_8.name())) {
                while (scanner.hasNextLine()) {
                    remoteBuilder.append(scanner.nextLine()).append("\n");
                }
            }
            String remoteContent = remoteBuilder.toString().trim();

            if (!localContent.trim().equals(remoteContent) && !remoteContent.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    int response = JOptionPane.showConfirmDialog(this, 
                        "Найдена новая версия! Обновить и перезапустить?", "Доступно обновление", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if (response == JOptionPane.YES_OPTION) {
                        try {
                            saveFile(CURRENT_FILE_NAME, remoteContent);
                            JOptionPane.showMessageDialog(this, "Приложение обновлено. Пожалуйста, перезапустите его.");
                            System.exit(0);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    showApp();
                });
            } else {
                showApp();
            }
        } catch (Exception e) {
            System.err.println("Ошибка проверки обновлений: " + e.getMessage());
            showApp();
        }
    }

    private void showApp() {
        SwingUtilities.invokeLater(() -> {
            loadingOverlay.stopAnimation();
            cardLayout.show(mainPanel, "AUTH");
        });
    }

    private String readFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) return "";
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(file, StandardCharsets.UTF_8.name())) {
            while (sc.hasNextLine()) sb.append(sc.nextLine()).append("\n");
        }
        return sb.toString();
    }

    private void saveFile(String path, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, StandardCharsets.UTF_8))) {
            writer.write(content);
        }
    }

    // --- ANIMATED 3D CUBE LOADING OVERLAY ---

    class LoadingOverlay extends JPanel {
        private double angleX = 0;
        private double angleY = 0;
        private double angleZ = 0;
        private Timer timer;

        LoadingOverlay() {
            setBackground(BG_DARKER);
            timer = new Timer(16, e -> {
                angleX += 0.02;
                angleY += 0.03;
                angleZ += 0.01;
                repaint();
            });
            timer.start();
        }

        void stopAnimation() {
            timer.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int size = 100;
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            // Вершины куба
            double[][] nodes = {
                {-1, -1, -1}, {-1, -1, 1}, {-1, 1, -1}, {-1, 1, 1},
                {1, -1, -1}, {1, -1, 1}, {1, 1, -1}, {1, 1, 1}
            };

            // Ребра куба
            int[][] edges = {
                {0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, 
                {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}
            };

            g2.setColor(ACCENT);
            g2.setStroke(new BasicStroke(2));

            // Проекция и отрисовка
            int[][] projected = new int[8][2];
            for (int i = 0; i < 8; i++) {
                double x = nodes[i][0], y = nodes[i][1], z = nodes[i][2];

                // Вращение по X
                double tempY = y * Math.cos(angleX) - z * Math.sin(angleX);
                double tempZ = y * Math.sin(angleX) + z * Math.cos(angleX);
                y = tempY; z = tempZ;

                // Вращение по Y
                double tempX = x * Math.cos(angleY) + z * Math.sin(angleY);
                tempZ = -x * Math.sin(angleY) + z * Math.cos(angleY);
                x = tempX; z = tempZ;

                // Проекция (простая изометрия)
                projected[i][0] = (int) (centerX + x * size);
                projected[i][1] = (int) (centerY + y * size);
            }

            for (int[] edge : edges) {
                g2.drawLine(projected[edge[0]][0], projected[edge[0]][1], 
                            projected[edge[1]][0], projected[edge[1]][1]);
            }

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            String txt = "Проверка файлов...";
            g2.drawString(txt, centerX - g2.getFontMetrics().stringWidth(txt) / 2, centerY + size + 40);
        }
    }

    // --- UI COMPONENTS ---

    private JPanel createAuthPanel() {
        JPanel authPanel = new JPanel(new GridBagLayout());
        authPanel.setBackground(ACCENT);

        JPanel card = new RoundedPanel(20, BG_MEDIUM);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setPreferredSize(new Dimension(400, 480));

        JLabel title = new JLabel("Создать аккаунт");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(20));
        card.add(createInputGroup("ЭЛЕКТРОННАЯ ПОЧТА", false));
        card.add(Box.createVerticalStrut(15));
        card.add(createInputGroup("ИМЯ ПОЛЬЗОВАТЕЛЯ", false));
        card.add(Box.createVerticalStrut(15));
        card.add(createInputGroup("ПАРОЛЬ", true));
        card.add(Box.createVerticalStrut(25));

        JButton registerBtn = new JButton("Продолжить");
        styleButton(registerBtn);
        registerBtn.addActionListener(e -> cardLayout.show(mainPanel, "MESSENGER"));
        card.add(registerBtn);

        authPanel.add(card);
        return authPanel;
    }

    private JPanel createInputGroup(String labelStr, boolean isPassword) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(BG_MEDIUM);
        panel.setMaximumSize(new Dimension(340, 60));

        JLabel label = new JLabel(labelStr);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));

        JTextField field = isPassword ? new JPasswordField() : new JTextField();
        field.setBackground(BG_DARKER);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, BG_DARKER), 
            new EmptyBorder(8, 10, 8, 10)
        ));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMessengerPanel() {
        JPanel messenger = new JPanel(new BorderLayout());

        JPanel serverBar = new JPanel();
        serverBar.setBackground(BG_DARKER);
        serverBar.setPreferredSize(new Dimension(72, 0));
        serverBar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));
        serverBar.add(createCircularIcon("DM", ACCENT));
        serverBar.add(createCircularIcon("N", BG_LIGHT));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_DARK);
        sidebar.setPreferredSize(new Dimension(240, 0));
        
        JLabel header = new JLabel("Nexus Community");
        header.setBorder(new EmptyBorder(15, 15, 15, 15));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        sidebar.add(header, BorderLayout.NORTH);

        JPanel chatArea = new JPanel(new BorderLayout());
        chatArea.setBackground(BG_MEDIUM);

        JPanel messagesContainer = new JPanel();
        messagesContainer.setLayout(new BoxLayout(messagesContainer, BoxLayout.Y_AXIS));
        messagesContainer.setBackground(BG_MEDIUM);
        JScrollPane scroll = new JScrollPane(messagesContainer);
        scroll.setBorder(null);

        JPanel inputWrapper = new JPanel(new BorderLayout());
        inputWrapper.setBackground(BG_MEDIUM);
        inputWrapper.setBorder(new EmptyBorder(10, 20, 20, 20));

        JTextField inputField = new JTextField();
        inputField.setBackground(BG_LIGHT);
        inputField.setForeground(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BG_LIGHT), 
            new EmptyBorder(12, 15, 12, 15)
        ));
        inputField.addActionListener(e -> {
            if(!inputField.getText().isEmpty()){
                addMessage(messagesContainer, "Вы", inputField.getText());
                inputField.setText("");
                messagesContainer.revalidate();
            }
        });

        inputWrapper.add(inputField, BorderLayout.CENTER);
        chatArea.add(scroll, BorderLayout.CENTER);
        chatArea.add(inputWrapper, BorderLayout.SOUTH);

        messenger.add(serverBar, BorderLayout.WEST);
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(sidebar, BorderLayout.WEST);
        rightSide.add(chatArea, BorderLayout.CENTER);
        messenger.add(rightSide, BorderLayout.CENTER);

        return messenger;
    }

    private void addMessage(JPanel panel, String user, String text) {
        JPanel msg = new JPanel(new BorderLayout(10, 0));
        msg.setBackground(BG_MEDIUM);
        msg.setBorder(new EmptyBorder(10, 20, 5, 20));
        msg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel info = new JLabel(user + " - Сегодня в 14:40");
        info.setForeground(TEXT_MUTED);
        info.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel body = new JLabel(text);
        body.setForeground(TEXT_MAIN);

        msg.add(info, BorderLayout.NORTH);
        msg.add(body, BorderLayout.CENTER);
        panel.add(msg);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(new EmptyBorder(12, 0, 12, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(340, 45));
    }

    private JPanel createCircularIcon(String text, Color bg) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, 48, 48, 15, 15);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (48-fm.stringWidth(text))/2, (48-fm.getHeight())/2 + fm.getAscent());
            }
        };
        p.setPreferredSize(new Dimension(48, 48));
        p.setBackground(BG_DARKER);
        return p;
    }

    // --- CUSTOM CLASSES ---

    class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g);
        }
    }

    class RoundedBorder extends javax.swing.border.AbstractBorder {
        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NexusApp().setVisible(true));
    }
}
