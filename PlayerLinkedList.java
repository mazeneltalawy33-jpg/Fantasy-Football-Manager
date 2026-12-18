/** A singly linked list that stores Player objects. */
class PlayerLinkedList {

    /** One node of the list. */
    private static class Node {
        Player data;
        Node next;
        Node(Player data) { this.data = data; }
    }

    private Node head;
    private int size;

    /** Adds a player at the end of the list. */
    void add(Player p) {
        Node n = new Node(p);
        if (head == null) {
            head = n;
        } else {
            Node cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = n;
        }
        size++;
    }

    /** Removes the player with this id. Returns true if it was found. */
    boolean removeById(int id) {
        if (head == null) return false;
        if (head.data.id == id) {
            head = head.next;
            size--;
            return true;
        }
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.data.id == id) {
                cur.next = cur.next.next;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    /** Finds a player by id (linear search). Returns null if not found. */
    Player findById(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.id == id) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    /** Finds a player by exact name (ignoring case). Returns null if not found. */
    Player findByName(String name) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.name.equalsIgnoreCase(name)) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    /** Number of players in the list. */
    int size() { return size; }

    /** Counts players in a given position. */
    int countPosition(String pos) {
        int c = 0;
        Node cur = head;
        while (cur != null) {
            if (cur.data.position.equals(pos)) c++;
            cur = cur.next;
        }
        return c;
    }

    /** Counts players from a given club. */
    int countTeam(String team) {
        int c = 0;
        Node cur = head;
        while (cur != null) {
            if (cur.data.team.equalsIgnoreCase(team)) c++;
            cur = cur.next;
        }
        return c;
    }

    /** Sum of the prices of all players in the list. */
    double totalPrice() {
        double sum = 0;
        Node cur = head;
        while (cur != null) {
            sum += cur.data.price;
            cur = cur.next;
        }
        return sum;
    }

    /** Copies the list into a normal array (used for sorting and displaying). */
    Player[] toArray() {
        Player[] arr = new Player[size];
        Node cur = head;
        int i = 0;
        while (cur != null) {
            arr[i++] = cur.data;
            cur = cur.next;
        }
        return arr;
    }

    /** Empties the list. */
    void clear() {
        head = null;
        size = 0;
    }
}
