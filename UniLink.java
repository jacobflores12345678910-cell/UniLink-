import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class UniLink extends JFrame {

    // ===== THEME =====
    static final Color PRIMARY   = new Color(37, 99, 235);
    static final Color PRIMARY_D = new Color(29, 78, 216);
    static final Color SUCCESS   = new Color(22, 163, 74);
    static final Color DANGER    = new Color(220, 38, 38);
    static final Color BG        = new Color(243, 246, 251);
    static final Color CARD      = Color.WHITE;
    static final Color TEXT      = new Color(17, 24, 39);
    static final Color MUTED     = new Color(107, 114, 128);
    static final Color BORDER    = new Color(217, 222, 231);
    static final Color SIDEBAR   = new Color(15, 23, 42);
    static final String FONT     = "SansSerif";

    static Font f(int style, int size) {
        return new Font(FONT, style, size);
    }

    // ===== DATA MODEL =====
    static class Event {
        String name, date, location, category, description;
        int capacity, taken;
        boolean joined;

        Event(String n, String d, String l, String c, int cap, int t, String desc) {
            name = n;
            date = d;
            location = l;
            category = c;
            capacity = cap;
            taken = t;
            description = desc;
        }

        int left() {
            return capacity - taken;
        }
    }

    static class Notif {
        String message;
        Event event;
        Color color;

        Notif(String m, Event e, Color c) {
            message = m;
            event = e;
            color = c;
        }
    }

    private final List<Event> events = new ArrayList<>(Arrays.asList(
            new Event("Community Clean-Up Drive", "Aug 15, 2026 \u2022 7:30 - 10:30 AM", "Barangay Park", "Environmental", 20, 12,
                    "Help clean up our local park. Gloves, bags and refreshments are provided. Wear comfortable clothes."),
            new Event("Food Drive", "Aug 20, 2026 \u2022 9:00 AM - 1:00 PM", "Town Hall", "Social", 30, 18,
                    "Sort and pack food donations for families in need across nearby barangays."),
            new Event("Medical Mission", "Aug 25, 2026 \u2022 8:00 AM - 4:00 PM", "Community Clinic", "Healthcare", 15, 9,
                    "Assist licensed professionals with registration, crowd flow and basic patient support.")
    ));

    private final List<Notif> notifs = new ArrayList<>();
    private Event selected;
    private String currentUser = "Volunteer";

    // ===== UI STATE =====
    private final CardLayout root = new CardLayout();
    private final JPanel rootPanel = new JPanel(root);
    private final CardLayout pages = new CardLayout();
    private final JPanel pagePanel = new JPanel(pages);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final JPanel dashboardHost = host(), resultsHost = host(), detailsHost = host(), notifHost = host();
    private JTextField searchField;
    private JComboBox<String> categoryFilter;

    public UniLink() {
        setTitle("UniLink - Community Outreach Platform");
        setSize(1000, 660);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        notifs.add(new Notif("Today! Community Clean-Up starts in 2 hour/s", events.get(0), DANGER));
        notifs.add(new Notif("Upcoming Event: Medical Mission - August 25, 2026", events.get(2), PRIMARY));
        notifs.add(new Notif("Event Name: Food Drive - 3 days left", events.get(1), new Color(234, 88, 12)));

        rootPanel.add(createLoginPanel(), "Login");
        rootPanel.add(createRegisterPanel(), "Register");
        rootPanel.add(createAppShell(), "App");
        add(rootPanel);

        setVisible(true);
    }

    // ===== REUSABLE COMPONENTS =====
    static class RoundedButton extends JButton {
        private final Color base;
        private boolean hover;

        RoundedButton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(f(Font.BOLD, 13));
            setBorder(new EmptyBorder(10, 22, 10, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color c = !isEnabled() ? new Color(180, 186, 196) : hover ? base.darker() : base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int arc;

        RoundedPanel(LayoutManager lm, Color fill, int arc) {
            super(lm);
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(new Color(0, 0, 0, 14));
            g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, arc, arc);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 3, arc, arc);

            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 4, arc, arc);

            g2.dispose();
        }
    }

    static class Chip extends JLabel {
        private final Color color;

        Chip(String text, Color color) {
            super(text);
            this.color = color;
            setFont(f(Font.BOLD, 11));
            setForeground(color);
            setBorder(new EmptyBorder(3, 10, 3, 10));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());

            g2.dispose();
            super.paintComponent(g);
        }
    }

    class NavButton extends JButton {
        boolean active;

        NavButton(String text, String page) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(new Color(203, 213, 225));
            setFont(f(Font.PLAIN, 14));
            setBorder(new EmptyBorder(11, 18, 11, 18));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> navigate(page));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            super.paintComponent(g);
        }
    }

    static JPanel host() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        return p;
    }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(f(style, size));
        l.setForeground(color);
        l.setOpaque(false);
        l.setDoubleBuffered(true);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }

    static <T extends JTextField> T style(T field) {
        field.setFont(f(Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(9, 12, 9, 12)));
        return field;
    }

    static void styleCombo(JComboBox<?> c) {
        c.setFont(f(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(BORDER, 1, true));
    }

    static JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = label(text, Font.BOLD, 12, MUTED);
        l.setBorder(new EmptyBorder(0, 2, 5, 0));
        l.setAlignmentX(0);
        field.setAlignmentX(0);
        p.add(l);
        p.add(field);
        p.setBorder(new EmptyBorder(0, 0, 12, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    static Color categoryColor(String cat) {
        switch (cat) {
            case "Environmental": return SUCCESS;
            case "Social":        return new Color(234, 88, 12);
            case "Healthcare":    return new Color(219, 39, 119);
            default:              return PRIMARY;
        }
    }

    static JPanel page(String title, String subtitle, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(28, 32, 24, 32));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = label(title, Font.BOLD, 26, TEXT);
        t.setAlignmentX(0);
        JLabel s = label(subtitle, Font.PLAIN, 14, MUTED);
        s.setAlignmentX(0);
        head.add(t);
        head.add(Box.createVerticalStrut(4));
        head.add(s);

        p.add(head, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    static void refresh(JPanel host, JComponent content) {
        host.removeAll();
        host.add(content, BorderLayout.CENTER);
        host.revalidate();
        host.repaint();
    }

    // ===== LOGIN =====
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2));

        JPanel brand = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), new Color(30, 27, 75)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-80, getHeight() - 200, 320, 320);
                g2.fillOval(getWidth() - 180, -100, 300, 300);
                g2.dispose();
            }
        };

        JPanel bx = new JPanel();
        bx.setOpaque(false);
        bx.setLayout(new BoxLayout(bx, BoxLayout.Y_AXIS));

        JLabel logo = label("U", Font.BOLD, 40, PRIMARY);
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel logoBox = new RoundedPanel(new BorderLayout(), Color.WHITE, 28);
        logoBox.setPreferredSize(new Dimension(80, 80));
        logoBox.setMaximumSize(new Dimension(80, 80));
        logoBox.add(logo);
        logoBox.setAlignmentX(0);

        JLabel name = label("UniLink", Font.BOLD, 40, Color.WHITE);
        name.setAlignmentX(0);

        JLabel tag = label("<html>Connecting volunteers with<br>the communities that need them.</html>", Font.PLAIN, 16, new Color(219, 234, 254));
        tag.setAlignmentX(0);

        bx.add(logoBox);
        bx.add(Box.createVerticalStrut(22));
        bx.add(name);
        bx.add(Box.createVerticalStrut(10));
        bx.add(tag);

        brand.add(bx);

        JPanel formSide = new JPanel(new GridBagLayout());
        formSide.setBackground(BG);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(320, 380));

        JLabel hi = label("Welcome back", Font.BOLD, 26, TEXT);
        hi.setAlignmentX(0);

        JLabel sub = label("Log in to continue to UniLink", Font.PLAIN, 14, MUTED);
        sub.setAlignmentX(0);
        sub.setBorder(new EmptyBorder(4, 0, 22, 0));

        JTextField user = style(new JTextField());
        JPasswordField pass = style(new JPasswordField());

        JLabel error = label(" ", Font.PLAIN, 12, DANGER);
        error.setAlignmentX(0);

        RoundedButton login = new RoundedButton("Login", PRIMARY);
        RoundedButton signUp = new RoundedButton("Create an account", new Color(226, 232, 240));
        signUp.setForeground(TEXT);

        for (RoundedButton b : new RoundedButton[]{login, signUp}) {
            b.setAlignmentX(0);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }

        ActionListener doLogin = e -> {
            if (user.getText().trim().isEmpty() || pass.getPassword().length == 0) {
                error.setText("Please enter your username and password.");
                return;
            }
            currentUser = user.getText().trim();
            error.setText(" ");
            pass.setText("");
            buildDynamicPages();
            navigate("Dashboard");
            root.show(rootPanel, "App");
        };

        login.addActionListener(doLogin);
        pass.addActionListener(doLogin);
        signUp.addActionListener(e -> root.show(rootPanel, "Register"));

        form.add(hi);
        form.add(sub);
        form.add(labeled("USERNAME", user));
        form.add(labeled("PASSWORD", pass));
        form.add(error);
        form.add(Box.createVerticalStrut(8));
        form.add(login);
        form.add(Box.createVerticalStrut(10));
        form.add(signUp);

        formSide.add(form);

        panel.add(brand);
        panel.add(formSide);
        return panel;
    }

    // ===== REGISTER =====
    private JPanel createRegisterPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), CARD, 24);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = label("Create your account", Font.BOLD, 24, TEXT);
        title.setAlignmentX(0);

        JLabel sub = label("Join UniLink and start making a difference", Font.PLAIN, 14, MUTED);
        sub.setAlignmentX(0);
        sub.setBorder(new EmptyBorder(4, 0, 20, 0));

        JTextField name = style(new JTextField(22));
        JTextField email = style(new JTextField());
        JTextField phone = style(new JTextField());
        JPasswordField pass = style(new JPasswordField());

        JLabel error = label(" ", Font.PLAIN, 12, DANGER);
        error.setAlignmentX(0);

        RoundedButton reg = new RoundedButton("Register", SUCCESS);
        RoundedButton back = new RoundedButton("Back to Login", new Color(226, 232, 240));
        back.setForeground(TEXT);

        for (RoundedButton b : new RoundedButton[]{reg, back}) {
            b.setAlignmentX(0);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }

        reg.addActionListener(e -> {
            if (name.getText().trim().isEmpty()) {
                error.setText("Full name is required.");
                return;
            }
            if (!email.getText().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                error.setText("Enter a valid email address.");
                return;
            }
            if (!phone.getText().matches("[0-9+\\-\\s]{7,15}")) {
                error.setText("Enter a valid telephone number.");
                return;
            }
            if (pass.getPassword().length < 6) {
                error.setText("Password must be at least 6 characters.");
                return;
            }

            error.setText(" ");
            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
            name.setText("");
            email.setText("");
            phone.setText("");
            pass.setText("");
            root.show(rootPanel, "Login");
        });

        back.addActionListener(e -> root.show(rootPanel, "Login"));

        form.add(title);
        form.add(sub);
        form.add(labeled("FULL NAME", name));
        form.add(labeled("EMAIL ADDRESS", email));
        form.add(labeled("TELEPHONE NO.", phone));
        form.add(labeled("PASSWORD", pass));
        form.add(error);
        form.add(Box.createVerticalStrut(6));
        form.add(reg);
        form.add(Box.createVerticalStrut(10));
        form.add(back);

        card.add(form);
        outer.add(card);
        return outer;
    }

    // ===== APP SHELL =====
    private JPanel createAppShell() {
        JPanel shell = new JPanel(new BorderLayout());

        JPanel side = new JPanel();
        side.setBackground(SIDEBAR);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 14, 20, 14));
        side.setPreferredSize(new Dimension(230, 0));

        JLabel brand = label("UniLink", Font.BOLD, 24, Color.WHITE);
        brand.setBorder(new EmptyBorder(0, 8, 24, 0));
        brand.setAlignmentX(0);

        side.add(brand);

        String[][] items = {
                {"Dashboard", "Dashboard"},
                {"Event Search", "EventSearch"},
                {"Report Urgent Need", "ReportNeed"},
                {"Notifications", "Notifications"}
        };

        for (String[] it : items) {
            NavButton b = new NavButton(it[0], it[1]);
            b.setAlignmentX(0);
            navButtons.put(it[1], b);
            side.add(b);
            side.add(Box.createVerticalStrut(6));
        }

        side.add(Box.createVerticalGlue());

        RoundedButton logout = new RoundedButton("Logout", DANGER);
        logout.setAlignmentX(0);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(e -> root.show(rootPanel, "Login"));
        side.add(logout);

        pagePanel.add(page("Dashboard", "Overview of events and updates", dashboardHost), "Dashboard");
        pagePanel.add(createEventSearchPanel(), "EventSearch");
        pagePanel.add(page("Event Details", "Review the event and sign up to volunteer", detailsHost), "EventDetails");
        pagePanel.add(createReportNeedPanel(), "ReportNeed");
        pagePanel.add(page("Notifications", "Stay on top of upcoming events and reminders", notifHost), "Notifications");

        shell.add(side, BorderLayout.WEST);
        shell.add(pagePanel, BorderLayout.CENTER);
        return shell;
    }

    private void navigate(String page) {
        if (page.equals("Dashboard")) buildDashboard();
        if (page.equals("Notifications")) buildNotifications();
        pages.show(pagePanel, page);

        navButtons.forEach((k, b) -> {
            b.active = k.equals(page) || (page.equals("EventDetails") && k.equals("EventSearch"));
            b.repaint();
        });
    }

    private void buildDynamicPages() {
        buildDashboard();
        buildResults();
        buildNotifications();
    }

    // ===== DASHBOARD =====
    private void buildDashboard() {
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);

        long joined = events.stream().filter(ev -> ev.joined).count();

        JPanel greet = new JPanel();
        greet.setOpaque(false);
        greet.setLayout(new BoxLayout(greet, BoxLayout.Y_AXIS));

        JLabel t = label("Hello, " + currentUser + "!", Font.BOLD, 26, TEXT);
        t.setAlignmentX(0);

        JLabel s = label("Here's what's happening in your community today", Font.PLAIN, 14, MUTED);
        s.setAlignmentX(0);

        greet.add(t);
        greet.add(Box.createVerticalStrut(4));
        greet.add(s);

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);

        stats.add(statCard(String.valueOf(events.size()), "Upcoming events", PRIMARY));
        stats.add(statCard(String.valueOf(joined), "Events joined", SUCCESS));
        stats.add(statCard(String.valueOf(notifs.size()), "Notifications", new Color(234, 88, 12)));

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(greet, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JPanel tiles = new JPanel(new GridLayout(2, 2, 16, 16));
        tiles.setOpaque(false);

        tiles.add(tile("Event Search", "Find events by date, location or category", PRIMARY, "EventSearch"));
        tiles.add(tile("Report Urgent Need", "Alert the community about a pressing need", DANGER, "ReportNeed"));
        tiles.add(tile("Simple Sign Up", "Join an event in a couple of clicks", SUCCESS, "EventSearch"));
        tiles.add(tile("Notifications", "Reminders for events you care about", new Color(234, 88, 12), "Notifications"));

        body.add(top, BorderLayout.NORTH);
        body.add(tiles, BorderLayout.CENTER);

        refresh(dashboardHost, body);
    }

    private JPanel statCard(String value, String caption, Color color) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), CARD, 18);
        c.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel valueLbl = label(value, Font.BOLD, 32, color);
        JLabel captionLbl = label(caption, Font.PLAIN, 13, MUTED);

        c.add(valueLbl, BorderLayout.CENTER);
        c.add(captionLbl, BorderLayout.SOUTH);
        return c;
    }

    private JPanel tile(String title, String desc, Color color, String target) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 6), color, 20);
        c.setBorder(new EmptyBorder(22, 24, 22, 24));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLbl = label(title, Font.BOLD, 20, Color.WHITE);
        JLabel descLbl = label(desc, Font.PLAIN, 13, new Color(255, 255, 255, 220));
        JLabel openLbl = label("Open  \u2192", Font.BOLD, 13, Color.WHITE);

        c.add(titleLbl, BorderLayout.NORTH);
        c.add(descLbl, BorderLayout.CENTER);
        c.add(openLbl, BorderLayout.SOUTH);

        c.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                navigate(target);
            }
        });

        return c;
    }

    // ===== EVENT SEARCH =====
    private JPanel createEventSearchPanel() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);

        searchField = style(new JTextField());
        searchField.setToolTipText("Search by name or location");

        categoryFilter = new JComboBox<>(new String[]{"All Categories", "Environmental", "Social", "Healthcare"});
        styleCombo(categoryFilter);

        RoundedButton go = new RoundedButton("Search", PRIMARY);

        JPanel right = new JPanel(new BorderLayout(10, 0));
        right.setOpaque(false);
        right.add(categoryFilter, BorderLayout.CENTER);
        right.add(go, BorderLayout.EAST);

        bar.add(searchField, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);

        go.addActionListener(e -> buildResults());
        searchField.addActionListener(e -> buildResults());
        categoryFilter.addActionListener(e -> buildResults());

        body.add(bar, BorderLayout.NORTH);
        body.add(resultsHost, BorderLayout.CENTER);

        buildResults();
        return page("Event Search", "Discover volunteer opportunities near you", body);
    }

    private void buildResults() {
        String q = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String cat = categoryFilter == null ? "All Categories" : (String) categoryFilter.getSelectedItem();

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        int count = 0;
        for (Event ev : events) {
            boolean match = (q.isEmpty() || ev.name.toLowerCase().contains(q) || ev.location.toLowerCase().contains(q))
                    && (cat.equals("All Categories") || ev.category.equals(cat));

            if (!match) continue;

            list.add(eventCard(ev));
            list.add(Box.createVerticalStrut(12));
            count++;
        }

        if (count == 0) {
            JLabel none = label("No events match your search.", Font.PLAIN, 14, MUTED);
            none.setBorder(new EmptyBorder(30, 4, 0, 0));
            list.add(none);
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);

        refresh(resultsHost, scroll(wrap));
    }

    private JPanel eventCard(Event ev) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), CARD, 18);
        card.setBorder(new EmptyBorder(18, 20, 20, 20));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        Chip chip = new Chip(ev.category, categoryColor(ev.category));
        chip.setAlignmentX(0);

        JLabel name = label(ev.name, Font.BOLD, 17, TEXT);
        name.setAlignmentX(0);

        JLabel meta = label(ev.date + "   |   " + ev.location, Font.PLAIN, 13, MUTED);
        meta.setAlignmentX(0);

        info.add(chip);
        info.add(Box.createVerticalStrut(5));
        info.add(name);
        info.add(Box.createVerticalStrut(2));
        info.add(meta);

        JLabel slots = label(ev.left() + " spots left", Font.BOLD, 13, ev.left() <= 5 ? DANGER : SUCCESS);

        RoundedButton view = new RoundedButton(ev.joined ? "Joined \u2713" : "View", ev.joined ? SUCCESS : PRIMARY);

        JPanel east = new JPanel(new BorderLayout(0, 6));
        east.setOpaque(false);
        east.add(slots, BorderLayout.NORTH);
        east.add(view, BorderLayout.SOUTH);

        card.add(info, BorderLayout.CENTER);
        card.add(east, BorderLayout.EAST);

        MouseAdapter open = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showDetails(ev);
            }
        };

        card.addMouseListener(open);
        view.addActionListener(e -> showDetails(ev));

        // Let the card size itself to its content so nothing gets clipped
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height + 6));

        return card;
    }

    // ===== EVENT DETAILS =====
    private void showDetails(Event ev) {
        selected = ev;

        RoundedPanel card = new RoundedPanel(new BorderLayout(), CARD, 20);
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        Chip chip = new Chip(ev.category, categoryColor(ev.category));
        chip.setAlignmentX(0);

        JLabel name = label(ev.name, Font.BOLD, 24, TEXT);
        name.setAlignmentX(0);

        c.add(chip);
        c.add(Box.createVerticalStrut(8));
        c.add(name);
        c.add(Box.createVerticalStrut(18));

        String[][] rows = {
                {"Location", ev.location},
                {"Date & Time", ev.date},
                {"About", ev.description}
        };

        for (String[] r : rows) {
            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setOpaque(false);

            JLabel key = label(r[0], Font.BOLD, 13, MUTED);
            key.setPreferredSize(new Dimension(100, 20));
            key.setVerticalAlignment(SwingConstants.TOP);

            if (r[0].equals("About")) {
                JTextArea area = new JTextArea(r[1]);
                area.setFont(f(Font.PLAIN, 14));
                area.setForeground(TEXT);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                area.setEditable(false);
                area.setOpaque(false);
                area.setBorder(null);
                area.setBackground(new Color(0, 0, 0, 0));
                row.add(key, BorderLayout.WEST);
                row.add(area, BorderLayout.CENTER);
            } else {
                JLabel val = label(r[1], Font.PLAIN, 14, TEXT);
                row.add(key, BorderLayout.WEST);
                row.add(val, BorderLayout.CENTER);
            }

            row.setAlignmentX(0);
            row.setBorder(new EmptyBorder(0, 0, 12, 0));
            c.add(row);
        }

        JLabel vol = label("Volunteers: " + ev.taken + " / " + ev.capacity + " (" + ev.left() + " spots left)", Font.BOLD, 13, TEXT);
        vol.setAlignmentX(0);

        JProgressBar bar = new JProgressBar(0, ev.capacity);
        bar.setValue(ev.taken);
        bar.setForeground(categoryColor(ev.category));
        bar.setBackground(new Color(226, 232, 240));
        bar.setBorderPainted(false);
        bar.setAlignmentX(0);
        bar.setPreferredSize(new Dimension(300, 10));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        c.add(Box.createVerticalStrut(6));
        c.add(vol);
        c.add(Box.createVerticalStrut(8));
        c.add(bar);

        card.add(c, BorderLayout.CENTER);

        RoundedButton action = new RoundedButton(ev.joined ? "Cancel Sign Up" : "Sign Up", ev.joined ? DANGER : SUCCESS);
        if (!ev.joined && ev.left() == 0) {
            action.setText("Event Full");
            action.setEnabled(false);
        }

        action.addActionListener(e -> {
            if (ev.joined) {
                ev.joined = false;
                ev.taken--;
                JOptionPane.showMessageDialog(this, "Your sign up has been cancelled.");
            } else {
                ev.joined = true;
                ev.taken++;
                notifs.add(0, new Notif("You're signed up for " + ev.name + " (" + ev.date.split(" \u2022")[0] + ")", ev, SUCCESS));
                JOptionPane.showMessageDialog(this, "Successfully signed up for the event!");
            }
            buildResults();
            showDetails(ev);
        });

        RoundedButton back = new RoundedButton("Back to Search", new Color(226, 232, 240));
        back.setForeground(TEXT);
        back.addActionListener(e -> navigate("EventSearch"));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        btns.add(action);
        btns.add(back);
        btns.setBorder(new EmptyBorder(18, 0, 0, 0));

        card.add(btns, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);

        refresh(detailsHost, wrap);
        navigate("EventDetails");
    }

    // ===== REPORT URGENT NEED =====
    private JPanel createReportNeedPanel() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), CARD, 20);
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField name = style(new JTextField());
        JComboBox<String> cat = new JComboBox<>(new String[]{"Food Drive", "Medical", "Education", "Infrastructure", "Other"});
        JComboBox<String> urgency = new JComboBox<>(new String[]{"Moderate", "High", "Critical"});
        styleCombo(cat);
        styleCombo(urgency);

        JTextField loc = style(new JTextField());

        JTextArea desc = new JTextArea(4, 20);
        desc.setFont(f(Font.PLAIN, 14));
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane descScroll = new JScrollPane(desc);
        descScroll.setBorder(new LineBorder(BORDER, 1, true));

        JLabel error = label(" ", Font.PLAIN, 12, DANGER);
        error.setAlignmentX(0);

        JPanel row1 = new JPanel(new GridLayout(1, 2, 14, 0));
        row1.setOpaque(false);
        row1.add(labeled("CATEGORY", cat));
        row1.add(labeled("URGENCY", urgency));
        row1.setAlignmentX(0);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        form.add(labeled("EVENT / NEED NAME", name));
        form.add(row1);
        form.add(labeled("LOCATION", loc));
        form.add(labeled("DESCRIPTION", descScroll));
        form.add(error);

        RoundedButton submit = new RoundedButton("Submit Report", DANGER);
        RoundedButton back = new RoundedButton("Back to Dashboard", new Color(226, 232, 240));
        back.setForeground(TEXT);

        submit.addActionListener(e -> {
            if (name.getText().trim().isEmpty() || loc.getText().trim().isEmpty() || desc.getText().trim().isEmpty()) {
                error.setText("Please fill in the name, location and description.");
                return;
            }

            error.setText(" ");
            notifs.add(0, new Notif("Your urgent need \"" + name.getText().trim() + "\" was submitted (" + urgency.getSelectedItem() + ")", null, DANGER));
            JOptionPane.showMessageDialog(this, "Urgent need submitted successfully!");
            name.setText("");
            loc.setText("");
            desc.setText("");
            navigate("Dashboard");
        });

        back.addActionListener(e -> navigate("Dashboard"));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        btns.add(submit);
        btns.add(back);

        card.add(form, BorderLayout.CENTER);
        card.add(btns, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);

        return page("Report Urgent Community Need", "Let volunteers know where help is needed most", scroll(wrap));
    }

    // ===== NOTIFICATIONS =====
    private void buildNotifications() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        for (Notif n : notifs) {
            RoundedPanel item = new RoundedPanel(new BorderLayout(14, 0), CARD, 16);
            item.setBorder(new CompoundBorder(new MatteBorder(0, 5, 0, 0, n.color), new EmptyBorder(14, 16, 14, 16)));

            JLabel msg = label(n.message, Font.PLAIN, 14, TEXT);
            item.add(msg, BorderLayout.CENTER);

            if (n.event != null) {
                RoundedButton view = new RoundedButton("View Details", PRIMARY);
                view.setBorder(new EmptyBorder(7, 16, 7, 16));
                view.addActionListener(e -> showDetails(n.event));
                item.add(view, BorderLayout.EAST);
            }

            // Size the notification card to its content so nothing gets clipped
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, item.getPreferredSize().height + 6));

            list.add(item);
            list.add(Box.createVerticalStrut(10));
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);

        refresh(notifHost, scroll(wrap));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            UIManager.put("Label.font", new Font("SansSerif", Font.PLAIN, 13));
            UIManager.put("Button.font", new Font("SansSerif", Font.BOLD, 13));
            UIManager.put("ComboBox.font", new Font("SansSerif", Font.PLAIN, 13));
            UIManager.put("TextField.font", new Font("SansSerif", Font.PLAIN, 13));
            UIManager.put("TextArea.font", new Font("SansSerif", Font.PLAIN, 13));
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(UniLink::new);
    }
}
