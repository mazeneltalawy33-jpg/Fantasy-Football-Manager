import javax.swing.*;
import java.awt.*;

/** Draws two players side by side with bars. */
class ComparePanel extends JPanel {
    private Player a;
    private Player b;

    /** Creates the compare panel. */
    ComparePanel() {
        setBackground(Theme.CARD);
        setPreferredSize(new Dimension(700, 400));
    }

    /** Sets the two players to compare. */
    void setPlayers(Player a, Player b) {
        this.a = a;
        this.b = b;
        repaint();
    }

    /** Paints names and bars. */
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int cx = w / 2;

        if (a == null || b == null) {
            g.setColor(Theme.MUTED);
            g.setFont(Theme.BOLD);
            Theme.centered(g, "Pick two players to compare", cx, getHeight() / 2);
            return;
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.setColor(Theme.TEXT);
        g.drawString(a.name, 24, 36);
        g.drawString(b.name, w - 24 - g.getFontMetrics().stringWidth(b.name), 36);
        g.setFont(Theme.BASE);
        g.setColor(Theme.MUTED);
        g.drawString(a.team + " - " + a.position, 24, 58);
        String sub = b.team + " - " + b.position;
        g.drawString(sub, w - 24 - g.getFontMetrics().stringWidth(sub), 58);

        String[] labels = {"Points", "Price (M)", "Value (pts per M)", "Last gameweek"};
        double[] va = {a.points, a.price, a.getValue(), a.gwPoints};
        double[] vb = {b.points, b.price, b.getValue(), b.gwPoints};
        boolean[] higherBetter = {true, false, true, true};
        int maxLen = cx - 100;
        Color worse = new Color(90, 100, 125);

        for (int i = 0; i < labels.length; i++) {
            int y = 95 + i * 72;
            g.setFont(Theme.BOLD);
            g.setColor(Theme.MUTED);
            Theme.centered(g, labels[i], cx, y);

            double max = Math.max(Math.max(va[i], vb[i]), 0.0001);
            int la = (int) (va[i] / max * maxLen);
            int lb = (int) (vb[i] / max * maxLen);
            boolean aBetter = higherBetter[i] ? va[i] > vb[i] : va[i] < vb[i];
            boolean bBetter = higherBetter[i] ? vb[i] > va[i] : vb[i] < va[i];

            g.setColor(aBetter ? Theme.ACCENT : worse);
            g.fillRoundRect(cx - 6 - la, y + 12, Math.max(la, 4), 24, 10, 10);
            g.setColor(bBetter ? Theme.ACCENT : worse);
            g.fillRoundRect(cx + 6, y + 12, Math.max(lb, 4), 24, 10, 10);

            String sa = (i == 1 || i == 2) ? GameManager.f1(va[i]) : String.valueOf((int) va[i]);
            String sb = (i == 1 || i == 2) ? GameManager.f1(vb[i]) : String.valueOf((int) vb[i]);
            g.setColor(Theme.TEXT);
            g.drawString(sa, cx - 6 - Math.max(la, 4) - 10 - g.getFontMetrics().stringWidth(sa), y + 30);
            g.drawString(sb, cx + 6 + Math.max(lb, 4) + 10, y + 30);
        }
    }
}
