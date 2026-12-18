import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

/** Holds all the data structures and the rules of the game. */
class GameManager {
    static final double BUDGET = 100.0;
    static final int SQUAD_SIZE = 11;
    static final int MAX_PER_CLUB = 3;
    static final String FILE = "fantasy_data.txt";
    static final String[] FORMATIONS = {"4-3-3", "4-4-2", "3-5-2", "3-4-3", "5-3-2", "4-5-1"};

    PlayerLinkedList allPlayers = new PlayerLinkedList();   // every player in the game
    PlayerLinkedList team = new PlayerLinkedList();         // my 11 players
    PendingQueue pending = new PendingQueue();              // buy requests waiting for approval
    ActionStack history = new ActionStack();                // change log for Undo

    int nextId = 1;
    int gameweek = 0;
    int lastGwScore = 0;
    int totalScore = 0;
    String formation = "4-3-3";
    int captainId = -1;
    int viceId = -1;
    String lastInfo = "";   // message for the status bar after a successful action

    private final Random rnd = new Random();

    /** Formats a number with one decimal (always with a dot). */
    static String f1(double v) {
        return String.format(Locale.US, "%.1f", v);
    }

    // ---------------------------------------------------------------- helpers

    /** Money spent on the current team. */
    double spent() { return team.totalPrice(); }

    /** Money left from the 100M budget. */
    double remaining() { return BUDGET - spent(); }

    /** How many players of a position the formation allows. */
    int slots(String pos) {
        if (pos.equals("GK")) return 1;
        String[] parts = formation.split("-");
        if (pos.equals("DEF")) return Integer.parseInt(parts[0]);
        if (pos.equals("MID")) return Integer.parseInt(parts[1]);
        return Integer.parseInt(parts[2]);
    }

    /** Is this player inside my team? */
    boolean inTeam(int id) { return team.findById(id) != null; }

    /** Checks all buy rules. Returns an error message or null if the player can be bought. */
    private String checkBuy(Player p) {
        if (team.findById(p.id) != null) return p.name + " is already in your team.";
        if (team.size() >= SQUAD_SIZE) return "Your squad is already full (11 players).";
        if (spent() + p.price > BUDGET + 0.0001)
            return "Not enough budget. You have " + f1(remaining()) + "M left but " + p.name + " costs " + f1(p.price) + "M.";
        if (team.countTeam(p.team) >= MAX_PER_CLUB)
            return "Maximum " + MAX_PER_CLUB + " players from the same club (" + p.team + ").";
        if (team.countPosition(p.position) >= slots(p.position))
            return "No free " + p.position + " slot in formation " + formation + ".";
        return null;
    }

    /** Validates player data (used for add and edit). ignoreId = the player being edited. */
    private String validate(String name, String teamName, String pos, int points, double price, int ignoreId) {
        if (name.isEmpty()) return "Name cannot be empty.";
        if (teamName.isEmpty()) return "Club cannot be empty.";
        if (!(pos.equals("GK") || pos.equals("DEF") || pos.equals("MID") || pos.equals("FWD")))
            return "Position must be GK, DEF, MID or FWD.";
        if (points < 0) return "Points cannot be negative.";
        if (price <= 0) return "Price must be greater than 0.";
        Player same = allPlayers.findByName(name);
        if (same != null && same.id != ignoreId) return "A player named " + name + " already exists.";
        return null;
    }

    /** Removes ';' so the save file format never breaks. */
    private String clean(String s) {
        return s.replace(";", ",").replace("\n", " ").trim();
    }

    /** If this player was captain / vice, clears the role. */
    private void clearRoles(int id) {
        if (captainId == id) captainId = -1;
        if (viceId == id) viceId = -1;
    }

    /** Buys the player (no checks) and records it in the change log. */
    private void doBuy(Player p) {
        team.add(p);
        pending.removeById(p.id);
        history.push(new Action("BUY", p, "Bought " + p.name + " (" + f1(p.price) + "M)"));
        lastInfo = "Bought " + p.name + ". Budget left: " + f1(remaining()) + "M";
    }

    // ---------------------------------------------------------------- players (Mazen)

    /** Adds a new player to the game. */
    String addPlayer(String name, String teamName, String pos, int points, double price) {
        name = clean(name);
        teamName = clean(teamName);
        String err = validate(name, teamName, pos, points, price, -1);
        if (err != null) return err;
        Player p = new Player(nextId++, name, teamName, pos, points, price);
        allPlayers.add(p);
        history.push(new Action("ADD_PLAYER", p, "Added player " + p.name));
        lastInfo = "Added " + p.name;
        return null;
    }

    /** Edits an existing player (not allowed while he is in my team). */
    String editPlayer(int id, String name, String teamName, String pos, int points, double price) {
        Player p = allPlayers.findById(id);
        if (p == null) return "Player not found.";
        if (inTeam(id)) return "Sell " + p.name + " first, then edit him.";
        name = clean(name);
        teamName = clean(teamName);
        String err = validate(name, teamName, pos, points, price, id);
        if (err != null) return err;
        p.name = name;
        p.team = teamName;
        p.position = pos;
        p.points = points;
        p.price = price;
        lastInfo = "Updated " + p.name;
        return null;
    }

    /** Deletes a player from the game. */
    String deletePlayer(int id) {
        Player p = allPlayers.findById(id);
        if (p == null) return "Player not found.";
        if (inTeam(id)) return "Sell " + p.name + " first, then delete him.";
        pending.removeById(id);
        allPlayers.removeById(id);
        history.push(new Action("DELETE_PLAYER", p, "Deleted player " + p.name));
        lastInfo = "Deleted " + p.name;
        return null;
    }

    /** Searches by name, club or position text (linear search). */
    Player[] searchPlayers(String query) {
        Player[] all = allPlayers.toArray();
        String q = query.trim().toLowerCase();
        if (q.isEmpty()) return all;
        Player[] tmp = new Player[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Player p = all[i];
            if (p.name.toLowerCase().contains(q) || p.team.toLowerCase().contains(q)
                    || p.position.toLowerCase().equals(q)) {
                tmp[count++] = p;
            }
        }
        Player[] result = new Player[count];
        for (int i = 0; i < count; i++) result[i] = tmp[i];
        return result;
    }

    // ---------------------------------------------------------------- team + queue (Mohamed)

    /** Adds a player to the pending queue (waits for approval). */
    String requestBuy(int id) {
        Player p = allPlayers.findById(id);
        if (p == null) return "Player not found.";
        if (inTeam(id)) return p.name + " is already in your team.";
        if (pending.contains(id)) return p.name + " is already in the pending queue.";
        pending.enqueue(p);
        lastInfo = p.name + " added to the pending queue (position " + pending.size() + ")";
        return null;
    }

    /** Buys a player immediately. */
    String buyNow(int id) {
        Player p = allPlayers.findById(id);
        if (p == null) return "Player not found.";
        String err = checkBuy(p);
        if (err != null) return err;
        doBuy(p);
        return null;
    }

    /** Approves the first request in the queue (FIFO). */
    String approveNext() {
        Player p = pending.dequeue();
        if (p == null) return "The pending queue is empty.";
        String err = checkBuy(p);
        if (err != null) return "Request for " + p.name + " was rejected: " + err;
        doBuy(p);
        return null;
    }

    /** Rejects (removes) the first request in the queue. */
    String rejectNext() {
        Player p = pending.dequeue();
        if (p == null) return "The pending queue is empty.";
        lastInfo = "Rejected request for " + p.name;
        return null;
    }

    /** Sells a player from my team. */
    String sell(int id) {
        Player p = team.findById(id);
        if (p == null) return "That player is not in your team.";
        team.removeById(id);
        clearRoles(id);
        history.push(new Action("SELL", p, "Sold " + p.name + " (" + f1(p.price) + "M)"));
        lastInfo = "Sold " + p.name + ". Budget left: " + f1(remaining()) + "M";
        return null;
    }

    /** Sets the captain (his gameweek points count double). */
    String setCaptain(int id) {
        Player p = team.findById(id);
        if (p == null) return "Only players in your team can be captain.";
        captainId = id;
        if (viceId == id) viceId = -1;
        lastInfo = p.name + " is now the captain";
        return null;
    }

    /** Sets the vice captain (replaces the captain if he scores 0). */
    String setVice(int id) {
        Player p = team.findById(id);
        if (p == null) return "Only players in your team can be vice captain.";
        if (captainId == id) return "The captain cannot also be the vice captain.";
        viceId = id;
        lastInfo = p.name + " is now the vice captain";
        return null;
    }

    /** Changes the formation if my current team fits in it. */
    String setFormation(String f) {
        String old = formation;
        formation = f;
        String[] positions = {"GK", "DEF", "MID", "FWD"};
        for (int i = 0; i < positions.length; i++) {
            if (team.countPosition(positions[i]) > slots(positions[i])) {
                formation = old;
                return "Your team has too many " + positions[i] + " for " + f + ". Sell one first.";
            }
        }
        lastInfo = "Formation changed to " + f;
        return null;
    }

    /** Undoes the last action using the Stack. */
    String undo() {
        Action a = history.pop();
        if (a == null) return "Nothing to undo.";
        if (a.type.equals("BUY")) {
            team.removeById(a.player.id);
            clearRoles(a.player.id);
        } else if (a.type.equals("SELL")) {
            String err = checkBuy(a.player);
            if (err != null) {
                history.push(a);
                return "Cannot undo: " + err;
            }
            team.add(a.player);
        } else if (a.type.equals("ADD_PLAYER")) {
            team.removeById(a.player.id);
            clearRoles(a.player.id);
            pending.removeById(a.player.id);
            allPlayers.removeById(a.player.id);
        } else if (a.type.equals("DELETE_PLAYER")) {
            allPlayers.add(a.player);
        }
        lastInfo = "Undone: " + a.text;
        return null;
    }

    // ---------------------------------------------------------------- gameweek

    /** Simulates a gameweek: every player gets random points. */
    String playGameweek() {
        if (team.size() < SQUAD_SIZE) return "Complete your squad of 11 players first (you have " + team.size() + ").";
        gameweek++;
        Player[] all = allPlayers.toArray();
        for (int i = 0; i < all.length; i++) {
            int gw = rnd.nextInt(100) < 12 ? 0 : 1 + rnd.nextInt(12);   // 12% chance of not playing
            all[i].gwPoints = gw;
            all[i].points += gw;
        }
        int score = 0;
        Player[] mine = team.toArray();
        for (int i = 0; i < mine.length; i++) score += mine[i].gwPoints;
        Player cap = team.findById(captainId);
        Player vice = team.findById(viceId);
        if (cap != null && cap.gwPoints > 0) score += cap.gwPoints;          // captain counts double
        else if (vice != null) score += vice.gwPoints;                        // vice replaces captain
        lastGwScore = score;
        totalScore += score;
        lastInfo = "Gameweek " + gameweek + " played. Your team scored " + score + " points";
        return null;
    }

    // ---------------------------------------------------------------- files

    /** Saves everything to fantasy_data.txt. */
    void save() {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8))) {
            out.println("META;" + gameweek + ";" + formation + ";" + captainId + ";" + viceId + ";"
                    + nextId + ";" + totalScore + ";" + lastGwScore);
            Player[] all = allPlayers.toArray();
            for (int i = 0; i < all.length; i++) {
                Player p = all[i];
                out.println("P;" + p.id + ";" + p.name + ";" + p.team + ";" + p.position + ";"
                        + p.points + ";" + p.price + ";" + p.gwPoints);
            }
            Player[] mine = team.toArray();
            for (int i = 0; i < mine.length; i++) out.println("T;" + mine[i].id);
            Player[] waiting = pending.toArray();
            for (int i = 0; i < waiting.length; i++) out.println("Q;" + waiting[i].id);
        } catch (IOException e) {
            lastInfo = "Could not save the data file.";
        }
    }

    /** Loads fantasy_data.txt (or creates sample data the first time). */
    void load() {
        File f = new File(FILE);
        if (!f.exists()) {
            seedData();
            save();
            return;
        }
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] s = line.split(";", -1);
                if (s[0].equals("META")) {
                    gameweek = Integer.parseInt(s[1]);
                    formation = s[2];
                    captainId = Integer.parseInt(s[3]);
                    viceId = Integer.parseInt(s[4]);
                    nextId = Integer.parseInt(s[5]);
                    totalScore = Integer.parseInt(s[6]);
                    lastGwScore = Integer.parseInt(s[7]);
                } else if (s[0].equals("P")) {
                    Player p = new Player(Integer.parseInt(s[1]), s[2], s[3], s[4],
                            Integer.parseInt(s[5]), Double.parseDouble(s[6]));
                    p.gwPoints = Integer.parseInt(s[7]);
                    allPlayers.add(p);
                } else if (s[0].equals("T")) {
                    Player p = allPlayers.findById(Integer.parseInt(s[1]));
                    if (p != null) team.add(p);
                } else if (s[0].equals("Q")) {
                    Player p = allPlayers.findById(Integer.parseInt(s[1]));
                    if (p != null) pending.enqueue(p);
                }
            }
        } catch (Exception e) {
            // corrupted file: start again with sample data
            allPlayers.clear();
            team.clear();
            pending = new PendingQueue();
            captainId = -1;
            viceId = -1;
            gameweek = 0;
            totalScore = 0;
            lastGwScore = 0;
            formation = "4-3-3";
            nextId = 1;
            seedData();
            save();
        }
    }

    /** Adds one sample player. */
    private void seed(String name, String teamName, String pos, int points, double price) {
        allPlayers.add(new Player(nextId++, name, teamName, pos, points, price));
    }

    /** Creates the first sample players. */
    private void seedData() {
        seed("Alisson", "Liverpool", "GK", 62, 5.5);
        seed("Raya", "Arsenal", "GK", 66, 5.5);
        seed("Ederson", "Man City", "GK", 58, 5.5);
        seed("Courtois", "Real Madrid", "GK", 55, 6.0);

        seed("Van Dijk", "Liverpool", "DEF", 70, 6.5);
        seed("Saliba", "Arsenal", "DEF", 72, 6.0);
        seed("Gvardiol", "Man City", "DEF", 60, 6.0);
        seed("Dias", "Man City", "DEF", 56, 5.5);
        seed("Hakimi", "PSG", "DEF", 66, 6.5);
        seed("Rudiger", "Real Madrid", "DEF", 52, 5.0);
        seed("Davies", "Bayern", "DEF", 48, 5.0);
        seed("Trent", "Real Madrid", "DEF", 68, 7.0);
        seed("Cucurella", "Chelsea", "DEF", 50, 4.5);

        seed("Salah", "Liverpool", "MID", 120, 13.0);
        seed("Odegaard", "Arsenal", "MID", 80, 8.5);
        seed("Saka", "Arsenal", "MID", 100, 10.0);
        seed("Bellingham", "Real Madrid", "MID", 95, 10.0);
        seed("Foden", "Man City", "MID", 85, 9.0);
        seed("Rodri", "Man City", "MID", 74, 7.0);
        seed("Musiala", "Bayern", "MID", 88, 9.5);
        seed("Pedri", "Barcelona", "MID", 66, 7.0);
        seed("Kimmich", "Bayern", "MID", 64, 6.5);
        seed("Palmer", "Chelsea", "MID", 98, 10.5);

        seed("Haaland", "Man City", "FWD", 130, 14.0);
        seed("Mbappe", "Real Madrid", "FWD", 125, 13.5);
        seed("Kane", "Bayern", "FWD", 118, 12.5);
        seed("Vinicius", "Real Madrid", "FWD", 110, 12.0);
        seed("Lewandowski", "Barcelona", "FWD", 85, 9.0);
        seed("Marmoush", "Man City", "FWD", 75, 8.0);
        seed("Osimhen", "Galatasaray", "FWD", 80, 8.0);
        seed("Isak", "Liverpool", "FWD", 90, 9.5);
    }
}
