/** A FIFO queue of players waiting to be added to the team. */
class PendingQueue {

    /** One node of the queue. */
    private static class Node {
        Player data;
        Node next;
        Node(Player data) { this.data = data; }
    }

    private Node front;
    private Node rear;
    private int size;

    /** Adds a player at the back of the queue. */
    void enqueue(Player p) {
        Node n = new Node(p);
        if (rear == null) {
            front = n;
            rear = n;
        } else {
            rear.next = n;
            rear = n;
        }
        size++;
    }

    /** Removes and returns the player at the front (null if empty). */
    Player dequeue() {
        if (front == null) return null;
        Player p = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return p;
    }

    /** Looks at the front player without removing it. */
    Player peek() {
        return front == null ? null : front.data;
    }

    /** Is a player with this id waiting in the queue? */
    boolean contains(int id) {
        Node cur = front;
        while (cur != null) {
            if (cur.data.id == id) return true;
            cur = cur.next;
        }
        return false;
    }

    /** Removes a player from anywhere in the queue (used when a player is deleted). */
    void removeById(int id) {
        Node prev = null;
        Node cur = front;
        while (cur != null) {
            if (cur.data.id == id) {
                if (prev == null) front = cur.next;
                else prev.next = cur.next;
                if (cur == rear) rear = prev;
                size--;
                return;
            }
            prev = cur;
            cur = cur.next;
        }
    }

    /** Number of waiting players. */
    int size() { return size; }

    /** Returns the queue content from front to back. */
    Player[] toArray() {
        Player[] arr = new Player[size];
        Node cur = front;
        int i = 0;
        while (cur != null) {
            arr[i++] = cur.data;
            cur = cur.next;
        }
        return arr;
    }
}
