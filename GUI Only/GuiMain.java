package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;

public class GuiMain {

    //theme
   
    static final Color BG = new Color(0x0B, 0x1E, 0x0B);
    static final Color PANEL = new Color(0x14, 0x26, 0x14);
    static final Color PANEL2 = new Color(0x1E, 0x33, 0x1E);
    static final Color LIME = new Color(0x76, 0xFF, 0x03);
    static final Color TEXT = new Color(0xE8, 0xF5, 0xE9);
    static final Color MUTED = new Color(0x8A, 0x9A, 0x8B);
    static final Color RED = new Color(0xE5, 0x39, 0x35);
    static final Color CYAN = new Color(0x4D, 0xD0, 0xE1);
    static final Color GOLD = new Color(0xFF, 0xC1, 0x07);
    static final Color WALL = new Color(0x2E, 0x4A, 0x2E);
    static final Color WALL_TOP = new Color(0x4A, 0x6E, 0x4A);
    static final Color ROCK = new Color(0x9E, 0x9E, 0x9E);
    static final Color BOARD_A = new Color(0x1B, 0x2E, 0x1B);
    static final Color BOARD_B = new Color(0x22, 0x3D, 0x22);
    static final Color APPLE = new Color(0xE5, 0x39, 0x35);
    static final Color HEAD = new Color(0x76, 0xFF, 0x03);
    static final Color TAIL = new Color(0x33, 0x69, 0x1E);

    static Font pixelFont(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(pixelFont(size));
        l.setForeground(color);
        return l;
    }

    static JButton pixelButton(String text) {
        return pixelButton(text, LIME);
    }

    static JButton pixelButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(pixelFont(13));
        b.setBackground(PANEL2);
        b.setForeground(fg);
        b.setBorder(BorderFactory.createLineBorder(fg, 2));
        b.setFocusPainted(false);
        return b;
    }

    static void styleFrame(JFrame frame, String subtitle) {
        frame.setTitle("SNAKE GAME - " + subtitle);
        frame.getContentPane().setBackground(BG);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    JFrame currentFrame;
    Progress currentProgress;
    private User currentUser;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiMain().showWelcome());
    }

    private JFrame screen(String subtitle) {
        JFrame f = new JFrame();
        styleFrame(f, subtitle);
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        f.add(root);
        f.getRootPane().putClientProperty("root", root);
        return f;
    }

    private static JPanel rootOf(JFrame f) {
        return (JPanel) f.getRootPane().getClientProperty("root");
    }

    private static GridBagConstraints row(int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = y;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 5, 5, 5);
        return c;
    }

    private void showFrame(JFrame f) {
        if (currentFrame != null) currentFrame.dispose();
        currentFrame = f;
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        f.toFront();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(currentFrame, msg, "SNAKE GAME",
                JOptionPane.ERROR_MESSAGE);
    }

    void showWelcome() {
        JFrame f = screen("WELCOME");
        JPanel root = rootOf(f);
        JLabel title = label("SNAKE GAME", 26, LIME);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = label("EAT APPLES - DODGE ROCKS - CLEAR 5 LEVELS", 11, MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        JButton loginBtn = pixelButton("Login");
        JButton signupBtn = pixelButton("Sign Up", CYAN);
        JButton guestBtn = pixelButton("Play as Guest", GOLD);
        JButton quitBtn = pixelButton("Quit", RED);
        loginBtn.addActionListener(e -> doLogin());
        signupBtn.addActionListener(e -> doSignUp());
        guestBtn.addActionListener(e -> {
            currentUser = new GuestUser();
            try {
                currentProgress = Progress.load(currentUser);
            } catch (IOException ex) {
                currentProgress = new Progress();
            }
            showMainMenu();
        });
        quitBtn.addActionListener(e -> System.exit(0));
        root.add(title, row(0));
        root.add(sub, row(1));
        root.add(loginBtn, row(2));
        root.add(signupBtn, row(3));
        root.add(guestBtn, row(4));
        root.add(quitBtn, row(5));
        showFrame(f);
    }

    private void doLogin() {
        FormDialog d = new FormDialog(currentFrame, "LOGIN",
                new String[]{"Username", "Password"}, new boolean[]{false, true});
        boolean[] forgot = {false};
        JButton forgotBtn = new JButton("Forgot password?");
        forgotBtn.setFont(pixelFont(11));
        forgotBtn.setForeground(CYAN);
        forgotBtn.setBackground(PANEL);
        forgotBtn.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        forgotBtn.setFocusPainted(false);
        forgotBtn.addActionListener(e -> { forgot[0] = true; d.dispose(); });
        d.addExtra(forgotBtn);
        if (!d.showDialog()) {
            if (forgot[0]) doForgotPassword();
            return;
        }
        String name = d.values[0].trim();
        String pass = d.values[1];
        try {
            currentUser = User.find(name, pass);
            currentProgress = Progress.load(currentUser);
            showMainMenu();
        } catch (GameException ex) {
            error(ex.getMessage());
        } catch (IOException ex) {
            error("Could not read users file: " + ex.getMessage());
        }
    }

    private void doSignUp() {
        FormDialog d = new FormDialog(currentFrame, "SIGN UP",
                new String[]{"Username", "Email", "Password", "Confirm password"},
                new boolean[]{false, false, true, true});
        if (!d.showDialog()) return;
        String name = d.values[0].trim();
        String email = d.values[1].trim();
        String pass = d.values[2];
        String confirm = d.values[3];
        if (name.isEmpty() || name.contains(",")) {
            error("Username cannot be empty or contain a comma.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            error("Enter a valid email address.");
            return;
        }
        String bad = User.checkPassword(pass);
        if (bad != null) {
            error(bad);
            return;
        }
        if (!pass.equals(confirm)) {
            error("Passwords do not match.");
            return;
        }
        try {
            if (User.usernameExists(name)) {
                error("That username is already taken.");
                return;
            }
            if (User.emailExists(email)) {
                error("An account with that email already exists.");
                return;
            }
        } catch (IOException ex) {
            error("Could not read users file: " + ex.getMessage());
            return;
        }
        if (!verifyOtp()) return;
        try {
            User u = new User(name, pass, email);
            u.save();
            currentUser = u;
            currentProgress = Progress.load(u);
            showMainMenu();
        } catch (IOException ex) {
            error("Could not save account: " + ex.getMessage());
        }
    }

    private void doForgotPassword() {
        FormDialog d = new FormDialog(currentFrame, "FORGOT PASSWORD",
                new String[]{"Email"}, new boolean[]{false});
        d.setHint("We will send a code to this email.");
        if (!d.showDialog()) return;
        String email = d.values[0].trim();
        User u;
        try {
            u = User.findByEmail(email);
        } catch (GameException ex) {
            error(ex.getMessage());
            return;
        } catch (IOException ex) {
            error("Could not read users file: " + ex.getMessage());
            return;
        }
        if (!verifyOtp()) return;
        FormDialog p = new FormDialog(currentFrame, "NEW PASSWORD",
                new String[]{"New password", "Confirm password"},
                new boolean[]{true, true});
        if (!p.showDialog()) return;
        String bad = User.checkPassword(p.values[0]);
        if (bad != null) {
            error(bad);
            return;
        }
        if (!p.values[0].equals(p.values[1])) {
            error("Passwords do not match.");
            return;
        }
        try {
            u.updatePassword(p.values[0]);
            JOptionPane.showMessageDialog(currentFrame,
                    "Password changed. Please log in again.", "SNAKE GAME",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            error("Could not update password: " + ex.getMessage());
        }
    }

    private boolean verifyOtp() {
        String otp = String.format("%06d", new Random().nextInt(1000000));
        OtpToast toast = new OtpToast(otp);
        toast.showToast();
        int[] left = {120};
        Timer countdown = new Timer(1000, e -> {
            left[0]--;
            if (left[0] <= 0) {
                ((Timer) e.getSource()).stop();
                toast.hideToast();
            } else {
                toast.setCountdown(left[0]);
            }
        });
        countdown.start();
        FormDialog d = new FormDialog(currentFrame, "ENTER OTP",
                new String[]{"OTP code"}, new boolean[]{false});
        d.setHint("Check the code at the bottom-right of your screen.");
        boolean ok = d.showDialog();
        countdown.stop();
        toast.hideToast();
        if (!ok) return false;
        if (!d.values[0].trim().equals(otp)) {
            error("Wrong code. Please try again.");
            return false;
        }
        return true;
    }

    void showMainMenu() {
        JFrame f = screen("MAIN MENU");
        JPanel root = rootOf(f);
        JLabel title = label("WELCOME, " + currentUser.getName().toUpperCase(), 16, LIME);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        int stars = currentProgress == null ? 0 : currentProgress.totalStars();
        int best = 0;
        try {
            best = new ScoreFile().bestFor(currentUser);
        } catch (IOException ignored) {
        }
        JLabel stats = label("TOTAL STARS: " + stars + "/15    BEST SCORE: " + best, 12, TEXT);
        stats.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel guest = label(currentUser instanceof GuestUser
                ? "(GUEST SCORES AND PROGRESS ARE NOT SAVED.)" : " ", 11, MUTED);
        guest.setHorizontalAlignment(SwingConstants.CENTER);
        JButton playBtn = pixelButton("Play");
        JButton boardBtn = pixelButton("Leaderboard", CYAN);
        JButton historyBtn = pixelButton("History", CYAN);
       JButton logoutBtn = pixelButton(currentUser instanceof GuestUser ? "Back to Main Menu" : "Logout", GOLD);
        JButton quitBtn = pixelButton("Quit", RED);
        playBtn.addActionListener(e -> showLevelSelect());
        boardBtn.addActionListener(e -> showLeaderboard());
        historyBtn.addActionListener(e -> showHistory());
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            currentProgress = null;
            showWelcome();
        });
        quitBtn.addActionListener(e -> System.exit(0));
        root.add(title, row(0));
        root.add(stats, row(1));
        root.add(guest, row(2));
        root.add(playBtn, row(3));
        root.add(boardBtn, row(4));
        root.add(historyBtn, row(5));
        root.add(logoutBtn, row(6));
        root.add(quitBtn, row(7));
        showFrame(f);
    }

    private void showLevelSelect() {
        JFrame f = screen("SELECT LEVEL");
        JPanel root = rootOf(f);
        JLabel title = label("SELECT LEVEL", 16, LIME);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(title, row(0));
        int y = 1;
        for (int n = 1; n <= Level.COUNT; n++) {
            Level level = Level.of(n);
            boolean unlocked = currentProgress != null && currentProgress.isUnlocked(n);
            int s = currentProgress == null ? 0 : currentProgress.getStars(n);
            String text = "LEVEL " + n + " - " + level.describe().toUpperCase()
                    + "   " + StarRating.showGui(s)
                    + (unlocked ? "" : "   (LOCKED)");
            JButton b = pixelButton(text, unlocked ? LIME : MUTED);
            b.setEnabled(unlocked);
            final int num = n;
            b.addActionListener(e -> showGame(Level.of(num)));
            root.add(b, row(y++));
        }
        JButton backBtn = pixelButton("Back", CYAN);
        backBtn.addActionListener(e -> showMainMenu());
        root.add(backBtn, row(y));
        showFrame(f);
    }

    private void showLeaderboard() {
        JFrame f = screen("LEADERBOARD");
        JPanel root = rootOf(f);
        JLabel title = label("LEADERBOARD - TOP 10", 14, LIME);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(title, row(0));
        int y = 1;
        try {
            List<java.util.Map.Entry<String, Integer>> top = new ScoreFile().top(10);
            if (top.isEmpty()) {
                JLabel none = label("NO SCORES YET - BE THE FIRST!", 12, MUTED);
                none.setHorizontalAlignment(SwingConstants.CENTER);
                root.add(none, row(y++));
            }
            for (int i = 0; i < top.size(); i++) {
                JLabel l = label((i + 1) + ". " + top.get(i).getKey()
                        + " - " + top.get(i).getValue(), 12, TEXT);
                root.add(l, row(y++));
            }
        } catch (IOException ex) {
            error("Could not read scores: " + ex.getMessage());
        }
        JButton backBtn = pixelButton("Back", CYAN);
        backBtn.addActionListener(e -> showMainMenu());
        root.add(backBtn, row(y));
        showFrame(f);
    }

    private void showHistory() {
        JFrame f = screen("HISTORY");
        JPanel root = rootOf(f);
        JLabel title = label("YOUR RECENT GAMES", 14, LIME);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(title, row(0));
        int y = 1;
        try {
            List<String[]> rows = new HistoryFile().recent(currentUser, 10);
            if (rows.isEmpty()) {
                JLabel none = label("NO GAMES YET.", 12, MUTED);
                none.setHorizontalAlignment(SwingConstants.CENTER);
                root.add(none, row(y++));
            }
            for (String[] d : rows) {
                JLabel l = label(d[1] + "  LEVEL " + d[2] + "  " + d[3]
                        + "  SCORE " + d[4] + "  MOVES " + d[5]
                        + "  STARS " + d[6], 11, TEXT);
                root.add(l, row(y++));
            }
        } catch (IOException ex) {
            error("Could not read history: " + ex.getMessage());
        }
        JButton backBtn = pixelButton("Back", CYAN);
        backBtn.addActionListener(e -> showMainMenu());
        root.add(backBtn, row(y));
        showFrame(f);
    }

    void showGame(Level level) {
        if (currentProgress == null) currentProgress = new Progress();
        new GameWindow(currentUser, level, currentProgress, this).open();
    }

    void backToMenu() {
        if (currentUser != null) {
            try {
                currentProgress = Progress.load(currentUser);
            } catch (IOException ignored) {
            }
        }
        showMainMenu();
    }

    class FormDialog extends JDialog {
        private boolean ok = false;
        private String[] values;
        private JTextField[] fields;
        private JLabel hintLabel;
        private JPanel formPanel;

        FormDialog(JFrame parent, String title, String[] labels, boolean[] secret) {
            super(parent, title, true);
            getContentPane().setBackground(BG);
            values = new String[labels.length];
            fields = new JTextField[labels.length];
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(PANEL);
            root.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LIME, 3),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(4, 4, 4, 4);

            JLabel t = label(title, 16, LIME);
            t.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 0; c.gridwidth = 2; root.add(t, c);
            c.gridwidth = 1;
            for (int i = 0; i < labels.length; i++) {
                c.gridy = 1 + i * 2;
                root.add(label(labels[i].toUpperCase(), 12, TEXT), c);
                c.gridy = 2 + i * 2;
                JTextField f = secret[i] ? new JPasswordField(20) : new JTextField(20);
                f.setFont(pixelFont(13));
                f.setBackground(PANEL2);
                f.setForeground(TEXT);
                f.setCaretColor(TEXT);
                f.setBorder(BorderFactory.createLineBorder(MUTED, 2));
                fields[i] = f;
                root.add(f, c);
            }
            int row = 1 + labels.length * 2;
            hintLabel = label("", 11, MUTED);
            c.gridy = row++; c.gridwidth = 2; root.add(hintLabel, c);
            JPanel btns = new JPanel();
            btns.setBackground(PANEL);
            JButton okBtn = pixelButton("OK");
            JButton cancelBtn = pixelButton("Cancel", RED);
            okBtn.addActionListener(e -> {
                for (int i = 0; i < fields.length; i++) {
                    if (fields[i] instanceof JPasswordField) {
                        values[i] = new String(((JPasswordField) fields[i]).getPassword());
                    } else {
                        values[i] = fields[i].getText();
                    }
                }
                ok = true;
                dispose();
            });
            cancelBtn.addActionListener(e -> dispose());
            btns.add(okBtn); btns.add(cancelBtn);
            c.gridy = row++; root.add(btns, c);
            formPanel = root;
            add(root);
            pack();
            setLocationRelativeTo(parent);
            getRootPane().setDefaultButton(okBtn);
        }

        void setHint(String hint) {
            hintLabel.setText(hint);
            pack();
        }

        void addExtra(JComponent comp) {

            getContentPane().removeAll();
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setBackground(PANEL);
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = 0; wrap.add(formPanel, c);
            c.gridy = 1; wrap.add(comp, c);
            getContentPane().add(wrap);
            pack();
        }

        boolean showDialog() {
            setVisible(true);
            return ok;
        }
    }

    class OtpToast {
        private final javax.swing.JWindow window;
        private final JLabel codeLabel;
        private final JLabel countdownLabel;

        OtpToast(String code) {
            window = new javax.swing.JWindow();
            window.setAlwaysOnTop(true);
            JPanel p = new JPanel(new GridBagLayout());
            p.setBackground(PANEL);
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LIME, 3),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.insets = new Insets(2, 2, 2, 2);
            JLabel t = label("SNAKE GAME  -  YOUR CODE", 11, MUTED);
            c.gridy = 0; p.add(t, c);
            codeLabel = label(code, 28, LIME);
            codeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 1; p.add(codeLabel, c);
            countdownLabel = label("USE WITHIN 2 MINUTES", 11, TEXT);
            countdownLabel.setHorizontalAlignment(SwingConstants.CENTER);
            c.gridy = 2; p.add(countdownLabel, c);
            window.add(p);
            window.pack();

            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            window.setLocation(screen.width - window.getWidth() - 20,
                    screen.height - window.getHeight() - 20);
        }

        void showToast() { window.setVisible(true); }
        void hideToast() { window.setVisible(false); window.dispose(); }

        void setCountdown(long secondsLeft) {
            countdownLabel.setText("USE WITHIN 2 MINUTES  (" + secondsLeft + "s)");
        }
    }
}
