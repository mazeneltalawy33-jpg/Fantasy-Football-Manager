/** One football player. */
class Player {
    int id;
    String name;
    String team;
    String position;   // GK, DEF, MID or FWD
    int points;        // total points in the season
    double price;      // price in millions
    int gwPoints;      // points in the last gameweek

    /** Creates a player with all of its data. */
    Player(int id, String name, String team, String position, int points, double price) {
        this.id = id;
        this.name = name;
        this.team = team;
        this.position = position;
        this.points = points;
        this.price = price;
    }

    /** Value for money = points per million. */
    double getValue() {
        return price == 0 ? 0 : points / price;
    }

    /** Text shown in combo boxes. */
    public String toString() {
        return name + " (" + team + ")";
    }
}
