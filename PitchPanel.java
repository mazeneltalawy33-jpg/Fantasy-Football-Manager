import javax.swing.*;
import java.awt.*;

/** Draws the football pitch with my 11 players. */
class PitchPanel extends JPanel {
    private final GameManager gm;

    /** Creates the pitch. */
    PitchPanel(GameManager gm) {
        this.gm = gm;
        setPreferredSize(new Dimension(420, 520));
        setOpaque(false);
    }

    /** Returns only the players of one position. */
    private Player[] pick(Player[] squad, String pos) {
        int count = 0;
        for (int i = 0; i < squad.length; i++) if (squad[i].position.equals(pos)) count++;
        Player[] result = new Player[count];
        int k = 0;
        for (int i = 0; i < squad.length; i++) if (squad[i].position.equals(pos)) result[k++] = squad[i];
        return result;
    }

    /** Paints the pitch, the lines and the players. */
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g.setPaint(new GradientPaint(0, 0, new Color(34, 139, 60), 0, h, new Color(20, 100, 45)));
        g.fillRoundRect(0, 0, w, h, 24, 24);
        g.setColor(new Color(255, 255, 255, 16));
        for (int i = 0; i < 8; i += 2) g.fillRect(0, i * h / 8, w, h / 8);

        g.setColor(new Color(255, 255, 255, 170));
        g.setStroke(new BasicStroke(2f));
        g.drawRect(12, 12, w - 24, h - 24);
        g.drawLine(12, h / 2, w - 12, h / 2);
        g.drawOval(w / 2 - 45, h / 2 - 45, 90, 90);
        g.drawRect(w / 2 - 90, 12, 180, 60);
        g.drawRect(w / 2 - 90, h - 72, 180, 60);

        String[] rows = {"FWD", "MID", "DEF", "GK"};
        double[] ys = {0.17, 0.40, 0.64, 0.87};
        Player[] squad = gm.team.toArray();

        for (int r = 0; r < rows.length; r++) {
            Player[] inPos = pick(squad, rows[r]);
            int n = Math.max(gm.slots(rows[r]), inPos.length);
            for (int i = 0; i < n; i++) {
                int cx = (int) (w * (i + 1.0) / (n + 1));
                int cy = (int) (h * ys[r]);
                if (i < inPos.length) drawPlayer(g, inPos[i], cx, cy);
                else drawEmpty(g, rows[r], cx, cy);
            }
        }
    }

    /** Draws an empty slot. */
    private void drawEmpty(Graphics2D g, String pos, int cx, int cy) {
        g.setColor(new Color(255, 255, 255, 110));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 5f}, 0f));
        g.drawOval(cx - 24, cy - 24, 48, 48);
        g.setFont(Theme.BOLD);
        Theme.centered(g, pos, cx, cy);
    }

    /** Draws one player circle with points, name and captain badge. */
    private void drawPlayer(Graphics2D g, Player p, int cx, int cy) {
        g.setStroke(new BasicStroke(2f));
        g.setColor(Theme.posColor(p.position));
        g.fillOval(cx - 26, cy - 26, 52, 52);
        g.setColor(Color.WHITE);
        g.drawOval(cx - 26, cy - 26, 52, 52);

        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        Theme.centered(g, String.valueOf(p.points), cx, cy);

        String name = p.name.length() > 11 ? p.name.substring(0, 11) : p.name;
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.setColor(new Color(0, 0, 0, 140));
        Theme.centered(g, name, cx + 1, cy + 41);
        g.setColor(Color.WHITE);
        Theme.centered(g, name, cx, cy + 40);

        if (p.id == gm.captainId) badge(g, "C", new Color(255, 215, 0), cx + 20, cy - 22);
        else if (p.id == gm.viceId) badge(g, "V", new Color(210, 210, 210), cx + 20, cy - 22);
    }

    /** Draws the small C / V badge. */
    private void badge(Graphics2D g, String text, Color color, int x, int y) {
        g.setColor(color);
        g.fillOval(x - 10, y - 10, 20, 20);
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        Theme.centered(g, text, x, y);
    }
}
