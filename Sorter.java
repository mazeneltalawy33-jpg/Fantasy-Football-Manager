/** Sorting algorithms written by hand. */
class Sorter {
    static final int POINTS = 0;
    static final int PRICE = 1;
    static final int VALUE = 2;
    static final int NAME = 3;

    /** Compares two players by a key in ascending order (negative if a is "smaller"). */
    private static int compare(Player a, Player b, int key, boolean desc) {
        int result;
        if (key == POINTS) result = Integer.compare(a.points, b.points);
        else if (key == PRICE) result = Double.compare(a.price, b.price);
        else if (key == VALUE) result = Double.compare(a.getValue(), b.getValue());
        else result = a.name.compareToIgnoreCase(b.name);
        return desc ? -result : result;
    }

    /** Insertion Sort: good for small arrays. */
    static void insertionSort(Player[] a, int key, boolean desc) {
        for (int i = 1; i < a.length; i++) {
            Player current = a[i];
            int j = i - 1;
            while (j >= 0 && compare(a[j], current, key, desc) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = current;
        }
    }

    /** Merge Sort: fast for bigger arrays (O(n log n)). */
    static void mergeSort(Player[] a, int key, boolean desc) {
        if (a.length < 2) return;
        Player[] temp = new Player[a.length];
        mergeSortRec(a, temp, 0, a.length - 1, key, desc);
    }

    /** Recursive part of merge sort: sorts a[lo..hi]. */
    private static void mergeSortRec(Player[] a, Player[] temp, int lo, int hi, int key, boolean desc) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        mergeSortRec(a, temp, lo, mid, key, desc);
        mergeSortRec(a, temp, mid + 1, hi, key, desc);
        merge(a, temp, lo, mid, hi, key, desc);
    }

    /** Merges the two sorted halves a[lo..mid] and a[mid+1..hi]. */
    private static void merge(Player[] a, Player[] temp, int lo, int mid, int hi, int key, boolean desc) {
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            if (compare(a[i], a[j], key, desc) <= 0) temp[k++] = a[i++];
            else temp[k++] = a[j++];
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= hi) temp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = temp[k];
    }
}
