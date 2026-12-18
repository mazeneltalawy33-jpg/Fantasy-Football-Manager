/** A stack of Actions built with linked nodes. */
class ActionStack {

    /** One node of the stack. */
    private static class Node {
        Action data;
        Node next;
        Node(Action data) { this.data = data; }
    }

    private Node top;
    private int size;

    /** Puts an action on top of the stack. */
    void push(Action a) {
        Node n = new Node(a);
        n.next = top;
        top = n;
        size++;
    }

    /** Removes and returns the top action (null if empty). */
    Action pop() {
        if (top == null) return null;
        Action a = top.data;
        top = top.next;
        size--;
        return a;
    }

    /** Is the stack empty? */
    boolean isEmpty() { return top == null; }

    /** Number of actions. */
    int size() { return size; }

    /** Returns all actions, newest first. */
    Action[] toArray() {
        Action[] arr = new Action[size];
        Node cur = top;
        int i = 0;
        while (cur != null) {
            arr[i++] = cur.data;
            cur = cur.next;
        }
        return arr;
    }
}
