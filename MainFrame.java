import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/** The main window. It only talks to GameManager. */
class MainFrame extends JFrame {
    private final GameManager gm;

    // header
    private final JLabel budgetLbl = new JLabel();
    private final JLabel squadLbl = new JLabel();
    private final JLabel gwLbl = new JLabel();
    private final JLabel scoreLbl = new JLabel();
    private final JLabel statusLbl = new JLabel(" ");

    // players tab
    private JTextField searchField;
    private JComboBox<String> posFilter;
    private JComboBox<String> sortBox;
    private DefaultTableModel playersModel;
    private JTable playersTable;

    // my team tab
    private PitchPanel pitch;
    private DefaultTableModel squadModel;
    private JTable squadTable;
    private JComboBox<String> formationBox;
    private boolean updatingFormation = false;

    // pending tab
    private DefaultTableModel pendingModel;

    // leaderboard tab
    private DefaultTableModel topPointsModel;
    private DefaultTableModel topValueModel;
    private JLabel totalLbl;

    // compare tab
    private JComboBox<Player> cmpA;
    private JComboBox<Player> cmpB;
    private ComparePanel comparePanel;
    private boolean updatingCompare = false;

    // log tab
    private DefaultTableModel logModel;

    /** Builds the whole window. */
    MainFrame(GameManager gm) {
        super("Fantasy Football Manager");
        this.gm = gm;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("  Players  ", buildPlayersTab());
        tabs.addTab("  My Team  ", buildTeamTab());
        tabs.addTab("  Pending  ", buildPendingTab());
        tabs.addTab("  Leaderboard  ", buildLeaderboardTab());
        tabs.addTab("  Compare  ", buildCompareTab());
        tabs.addTab("  Change Log  ", buildLogTab());
        add(tabs, BorderLayout.CENTER);

        statusLbl.setBorder(new EmptyBorder(8, 16, 8, 16));
        statusLbl.setForeground(Theme.MUTED);
        add(statusLbl, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { gm.save(); }
        });

        refreshAll();
    }

    // ------------------------------------------------------------ building tabs

    /** Top bar: title, budget, squad count, gameweek and Undo. */
    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.PANEL);
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("FANTASY FOOTBALL MANAGER");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT);
        bar.add(title, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 0));
        stats.setOpaque(false);
        for (JLabel l : new JLabel[]{budgetLbl, squadLbl, gwLbl, scoreLbl}) {
            l.setFont(Theme.BOLD);
            stats.add(l);
        }
        bar.add(stats, BorderLayout.CENTER);

        JButton undo = Theme.button("Undo", Theme.WARN);
        undo.addActionListener(e -> run(gm.undo()));
        bar.add(undo, BorderLayout.EAST);
        return bar;
    }

    /** Players tab: search, filter, sort, table, buttons. */
    private JPanel buildPlayersTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        searchField = new JTextField(16);
        Theme.field(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshPlayers(); }
            public void removeUpdate(DocumentEvent e) { refreshPlayers(); }
            public void changedUpdate(DocumentEvent e) { refreshPlayers(); }
        });
        posFilter = new JComboBox<>(new String[]{"ALL", "GK", "DEF", "MID", "FWD"});
        posFilter.addActionListener(e -> refreshPlayers());
        sortBox = new JComboBox<>(new String[]{
                "Points: high to low (Merge Sort)",
                "Price: low to high (Insertion Sort)",
                "Price: high to low (Merge Sort)",
                "Value: points per M (Merge Sort)",
                "Name: A to Z (Insertion Sort)"});
        sortBox.addActionListener(e -> refreshPlayers());
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(new JLabel("Position:"));
        top.add(posFilter);
        top.add(new JLabel("Sort:"));
        top.add(sortBox);
        p.add(top, BorderLayout.NORTH);

        playersModel = Theme.model("ID", "Name", "Club", "Pos", "Points", "Price (M)", "Value", "Status");
        playersTable = Theme.table(playersModel);
        playersTable.getColumnModel().getColumn(0).setMaxWidth(50);
        p.add(Theme.scroll(playersTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        JButton add = Theme.button("Add Player", Theme.ACCENT);
        JButton edit = Theme.button("Edit", Theme.BLUE);
        JButton del = Theme.button("Delete", Theme.DANGER);
        JButton req = Theme.button("Request Buy (Queue)", Theme.PURPLE);
        JButton buy = Theme.button("Buy Now", Theme.ACCENT);
        add.addActionListener(e -> showPlayerDialog(null));
        edit.addActionListener(e -> {
            int id = selectedId(playersTable);
            if (id < 0) { warn("Select a player first."); return; }
            showPlayerDialog(gm.allPlayers.findById(id));
        });
        del.addActionListener(e -> {
            int id = selectedId(playersTable);
            if (id < 0) { warn("Select a player first."); return; }
            Player pl = gm.allPlayers.findById(id);
            int ok = JOptionPane.showConfirmDialog(this, "Delete " + pl.name + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) run(gm.deletePlayer(id));
        });
        req.addActionListener(e -> {
            int id = selectedId(playersTable);
            if (id < 0) { warn("Select a player first."); return; }
            run(gm.requestBuy(id));
        });
        buy.addActionListener(e -> {
            int id = selectedId(playersTable);
            if (id < 0) { warn("Select a player first."); return; }
            run(gm.buyNow(id));
        });
        btns.add(add);
        btns.add(edit);
        btns.add(del);
        btns.add(req);
        btns.add(buy);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    /** My Team tab: pitch on the left, squad table + controls on the right. */
    private JPanel buildTeamTab() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        pitch = new PitchPanel(gm);
        p.add(pitch, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        formationBox = new JComboBox<>(GameManager.FORMATIONS);
        formationBox.addActionListener(e -> {
            if (updatingFormation) return;
            run(gm.setFormation((String) formationBox.getSelectedItem()));
        });
        top.add(new JLabel("Formation:"));
        top.add(formationBox);
        right.add(top, BorderLayout.NORTH);

        squadModel = Theme.model("ID", "Name", "Pos", "Club", "Points", "Price", "Role", "GW");
        squadTable = Theme.table(squadModel);
        squadTable.getColumnModel().getColumn(0).setMaxWidth(40);
        squadTable.getColumnModel().getColumn(2).setMaxWidth(55);
        squadTable.getColumnModel().getColumn(6).setMaxWidth(55);
        squadTable.getColumnModel().getColumn(7).setMaxWidth(45);
        right.add(Theme.scroll(squadTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        JButton sell = Theme.button("Sell", Theme.DANGER);
        JButton cap = Theme.button("Captain (x2)", Theme.WARN);
        JButton vice = Theme.button("Vice", Theme.BLUE);
        JButton play = Theme.button("Play Gameweek", Theme.ACCENT);
        sell.addActionListener(e -> {
            int id = selectedId(squadTable);
            if (id < 0) { warn("Select a player from your squad first."); return; }
            run(gm.sell(id));
        });
        cap.addActionListener(e -> {
            int id = selectedId(squadTable);
            if (id < 0) { warn("Select a player from your squad first."); return; }
            run(gm.setCaptain(id));
        });
        vice.addActionListener(e -> {
            int id = selectedId(squadTable);
            if (id < 0) { warn("Select a player from your squad first."); return; }
            run(gm.setVice(id));
        });
        play.addActionListener(e -> run(gm.playGameweek()));
        btns.add(sell);
        btns.add(cap);
        btns.add(vice);
        btns.add(play);
        right.add(btns, BorderLayout.SOUTH);

        p.add(right, BorderLayout.CENTER);
        return p;
    }

    /** Pending tab: the FIFO queue of buy requests. */
    private JPanel buildPendingTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel("Buy requests wait here (first in, first out). Approve buys the first one if the rules allow it.");
        info.setForeground(Theme.MUTED);
        p.add(info, BorderLayout.NORTH);

        pendingModel = Theme.model("#", "ID", "Name", "Club", "Pos", "Points", "Price (M)");
        JTable t = Theme.table(pendingModel);
        p.add(Theme.scroll(t), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        JButton approve = Theme.button("Approve Next", Theme.ACCENT);
        JButton reject = Theme.button("Reject Next", Theme.DANGER);
        approve.addActionListener(e -> run(gm.approveNext()));
        reject.addActionListener(e -> run(gm.rejectNext()));
        btns.add(approve);
        btns.add(reject);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    /** Leaderboard tab: top players by points and by value. */
    private JPanel buildLeaderboardTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setOpaque(false);

        topPointsModel = Theme.model("Rank", "Name", "Club", "Pos", "Points");
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        JLabel l1 = new JLabel("Top 10 by points");
        l1.setFont(Theme.BOLD);
        l1.setForeground(Theme.ACCENT);
        left.add(l1, BorderLayout.NORTH);
        JTable t1 = Theme.table(topPointsModel);
        t1.getColumnModel().getColumn(0).setMaxWidth(55);
        left.add(Theme.scroll(t1), BorderLayout.CENTER);

        topValueModel = Theme.model("Rank", "Name", "Price", "Points", "Value");
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        JLabel l2 = new JLabel("Best value for money (points per M)");
        l2.setFont(Theme.BOLD);
        l2.setForeground(Theme.ACCENT);
        right.add(l2, BorderLayout.NORTH);
        JTable t2 = Theme.table(topValueModel);
        t2.getColumnModel().getColumn(0).setMaxWidth(55);
        right.add(Theme.scroll(t2), BorderLayout.CENTER);

        tables.add(left);
        tables.add(right);
        p.add(tables, BorderLayout.CENTER);

        totalLbl = new JLabel(" ");
        totalLbl.setFont(Theme.BOLD);
        totalLbl.setForeground(Theme.WARN);
        p.add(totalLbl, BorderLayout.SOUTH);
        return p;
    }

    /** Compare tab: two combo boxes and the bar chart. */
    private JPanel buildCompareTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        cmpA = new JComboBox<>();
        cmpB = new JComboBox<>();
        cmpA.setPreferredSize(new Dimension(230, 30));
        cmpB.setPreferredSize(new Dimension(230, 30));
        cmpA.addActionListener(e -> updateCompare());
        cmpB.addActionListener(e -> updateCompare());
        top.add(cmpA);
        top.add(new JLabel("VS"));
        top.add(cmpB);
        p.add(top, BorderLayout.NORTH);

        comparePanel = new ComparePanel();
        p.add(comparePanel, BorderLayout.CENTER);
        return p;
    }

    /** Change Log tab: shows the stack (newest first). */
    private JPanel buildLogTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel("Every change is pushed on a Stack. Undo removes the top one.");
        info.setForeground(Theme.MUTED);
        p.add(info, BorderLayout.NORTH);

        logModel = Theme.model("#", "Action");
        JTable t = Theme.table(logModel);
        t.getColumnModel().getColumn(0).setMaxWidth(60);
        p.add(Theme.scroll(t), BorderLayout.CENTER);

        JButton undo = Theme.button("Undo last action", Theme.WARN);
        undo.addActionListener(e -> run(gm.undo()));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.setOpaque(false);
        btns.add(undo);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------ dialogs and helpers

    /** Shows the Add / Edit player form. existing == null means "add". */
    private void showPlayerDialog(Player existing) {
        JTextField name = new JTextField(existing == null ? "" : existing.name);
        JTextField club = new JTextField(existing == null ? "" : existing.team);
        JTextField points = new JTextField(existing == null ? "0" : String.valueOf(existing.points));
        JTextField price = new JTextField(existing == null ? "" : GameManager.f1(existing.price));
        JComboBox<String> pos = new JComboBox<>(new String[]{"GK", "DEF", "MID", "FWD"});
        if (existing != null) pos.setSelectedItem(existing.position);
        Theme.field(name);
        Theme.field(club);
        Theme.field(points);
        Theme.field(price);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Club:"));
        form.add(club);
        form.add(new JLabel("Position:"));
        form.add(pos);
        form.add(new JLabel("Points:"));
        form.add(points);
        form.add(new JLabel("Price (M):"));
        form.add(price);

        int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Player" : "Edit Player",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int pts = Integer.parseInt(points.getText().trim());
            double pr = Double.parseDouble(price.getText().trim());
            String position = (String) pos.getSelectedItem();
            if (existing == null) run(gm.addPlayer(name.getText(), club.getText(), position, pts, pr));
            else run(gm.editPlayer(existing.id, name.getText(), club.getText(), position, pts, pr));
        } catch (NumberFormatException ex) {
            run("Points must be a whole number and price must be a number (example: 7.5).");
        }
    }

    /** Reads the ID (first column) of the selected row, or -1 if nothing is selected. */
    private int selectedId(JTable t) {
        int row = t.getSelectedRow();
        if (row < 0) return -1;
        return Integer.parseInt(String.valueOf(t.getValueAt(row, 0)));
    }

    /** Shows a warning popup. */
    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    /** Handles the result of a GameManager action: error popup or save + status message. */
    private void run(String error) {
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot do that", JOptionPane.WARNING_MESSAGE);
            statusLbl.setText(" ");
        } else {
            gm.save();
            statusLbl.setText(gm.lastInfo);
        }
        refreshAll();
    }

    // ------------------------------------------------------------ refreshing the screen

    /** Updates every part of the screen from the data. */
    private void refreshAll() {
        refreshHeader();
        refreshPlayers();
        refreshSquad();
        refreshPending();
        refreshLeaderboard();
        refreshCompareCombos();
        refreshLog();
        pitch.repaint();
    }

    /** Updates budget, squad count, gameweek and score. */
    private void refreshHeader() {
        double left = gm.remaining();
        budgetLbl.setText("Budget left: " + GameManager.f1(left) + "M");
        budgetLbl.setForeground(left < 10 ? Theme.WARN : Theme.ACCENT);
        squadLbl.setText("Squad: " + gm.team.size() + "/" + GameManager.SQUAD_SIZE);
        squadLbl.setForeground(gm.team.size() == GameManager.SQUAD_SIZE ? Theme.ACCENT : Theme.TEXT);
        gwLbl.setText("Gameweek: " + gm.gameweek);
        gwLbl.setForeground(Theme.TEXT);
        scoreLbl.setText("Last GW: " + gm.lastGwScore + "  |  Total: " + gm.totalScore);
        scoreLbl.setForeground(Theme.BLUE);
    }

    /** Fills the players table (search + filter + sort). */
    private void refreshPlayers() {
        if (playersModel == null) return;
        int selectedId = selectedId(playersTable);

        Player[] found = gm.searchPlayers(searchField.getText());

        String pf = (String) posFilter.getSelectedItem();
        Player[] arr = found;
        if (!pf.equals("ALL")) {
            int count = 0;
            for (int i = 0; i < found.length; i++) if (found[i].position.equals(pf)) count++;
            arr = new Player[count];
            int k = 0;
            for (int i = 0; i < found.length; i++) if (found[i].position.equals(pf)) arr[k++] = found[i];
        }

        int mode = sortBox.getSelectedIndex();
        if (mode == 0) Sorter.mergeSort(arr, Sorter.POINTS, true);
        else if (mode == 1) Sorter.insertionSort(arr, Sorter.PRICE, false);
        else if (mode == 2) Sorter.mergeSort(arr, Sorter.PRICE, true);
        else if (mode == 3) Sorter.mergeSort(arr, Sorter.VALUE, true);
        else Sorter.insertionSort(arr, Sorter.NAME, false);

        playersModel.setRowCount(0);
        int reselect = -1;
        for (int i = 0; i < arr.length; i++) {
            Player p = arr[i];
            String status = gm.inTeam(p.id) ? "In team" : (gm.pending.contains(p.id) ? "Pending" : "-");
            playersModel.addRow(new Object[]{p.id, p.name, p.team, p.position, p.points,
                    GameManager.f1(p.price), GameManager.f1(p.getValue()), status});
            if (p.id == selectedId) reselect = i;
        }
        if (reselect >= 0) playersTable.setRowSelectionInterval(reselect, reselect);
    }

    /** Fills the squad table and the formation box. */
    private void refreshSquad() {
        squadModel.setRowCount(0);
        Player[] mine = gm.team.toArray();
        for (int i = 0; i < mine.length; i++) {
            Player p = mine[i];
            String role = p.id == gm.captainId ? "C" : (p.id == gm.viceId ? "VC" : "");
            squadModel.addRow(new Object[]{p.id, p.name, p.position, p.team, p.points,
                    GameManager.f1(p.price), role, p.gwPoints});
        }
        updatingFormation = true;
        formationBox.setSelectedItem(gm.formation);
        updatingFormation = false;
    }

    /** Fills the pending queue table. */
    private void refreshPending() {
        pendingModel.setRowCount(0);
        Player[] waiting = gm.pending.toArray();
        for (int i = 0; i < waiting.length; i++) {
            Player p = waiting[i];
            pendingModel.addRow(new Object[]{i + 1, p.id, p.name, p.team, p.position, p.points,
                    GameManager.f1(p.price)});
        }
    }

    /** Fills the two leaderboard tables. */
    private void refreshLeaderboard() {
        Player[] byPoints = gm.allPlayers.toArray();
        Sorter.mergeSort(byPoints, Sorter.POINTS, true);
        topPointsModel.setRowCount(0);
        for (int i = 0; i < Math.min(10, byPoints.length); i++) {
            Player p = byPoints[i];
            topPointsModel.addRow(new Object[]{i + 1, p.name, p.team, p.position, p.points});
        }

        Player[] byValue = gm.allPlayers.toArray();
        Sorter.mergeSort(byValue, Sorter.VALUE, true);
        topValueModel.setRowCount(0);
        for (int i = 0; i < Math.min(10, byValue.length); i++) {
            Player p = byValue[i];
            topValueModel.addRow(new Object[]{i + 1, p.name, GameManager.f1(p.price), p.points,
                    GameManager.f1(p.getValue())});
        }
        totalLbl.setText("My team total score: " + gm.totalScore + " points (after " + gm.gameweek + " gameweeks)");
    }

    /** Refills the two compare combo boxes and keeps the old selection. */
    private void refreshCompareCombos() {
        Player oldA = (Player) cmpA.getSelectedItem();
        Player oldB = (Player) cmpB.getSelectedItem();
        Player[] all = gm.allPlayers.toArray();
        Sorter.insertionSort(all, Sorter.NAME, false);

        updatingCompare = true;
        cmpA.removeAllItems();
        cmpB.removeAllItems();
        for (int i = 0; i < all.length; i++) {
            cmpA.addItem(all[i]);
            cmpB.addItem(all[i]);
        }
        if (oldA != null && gm.allPlayers.findById(oldA.id) != null) cmpA.setSelectedItem(oldA);
        else if (all.length > 0) cmpA.setSelectedIndex(0);
        if (oldB != null && gm.allPlayers.findById(oldB.id) != null) cmpB.setSelectedItem(oldB);
        else if (all.length > 1) cmpB.setSelectedIndex(1);
        updatingCompare = false;
        updateCompare();
    }

    /** Sends the two selected players to the compare chart. */
    private void updateCompare() {
        if (updatingCompare || comparePanel == null) return;
        comparePanel.setPlayers((Player) cmpA.getSelectedItem(), (Player) cmpB.getSelectedItem());
    }

    /** Fills the change log table (newest first). */
    private void refreshLog() {
        logModel.setRowCount(0);
        Action[] actions = gm.history.toArray();
        for (int i = 0; i < actions.length; i++) {
            logModel.addRow(new Object[]{actions.length - i, actions[i].text});
        }
    }
}
