/**
 * FibonacciHeap
 * <p>
 * An implementation of Fibonacci heap over positive integers.
 *
 */
public class FibonacciHeap {
    public HeapNode min;
    private int c;
    private HeapNode start;
    private int totalLinks;
    private int totalCuts;
    private int size;
    private int numTrees;

    /**
     *
     * Constructor to initialize an empty heap.
     * pre: c >= 2.
     *
     */
    public FibonacciHeap(int c) {
        this.c = c;
        this.totalLinks = 0;
        this.totalCuts = 0;
    }

    /**
     *
     * pre: key > 0
     * <p>
     * Insert (key,info) into the heap and return the newly generated HeapNode.
     *
     */
    public HeapNode insert(int key, String info) {
        HeapNode node = new HeapNode(key, info);
        node.next = start;
        node.prev = start.prev;


        if (start != null) {
            start.prev = node;
            start.prev.next = node;
        }


        if (min == null || node.key < min.key) {
            min = node;
        }

        start = node;
        this.size++;
        this.numTrees++;

        return node;
    }

    /**
     *
     * Return the minimal HeapNode, null if empty.
     *
     */
    public HeapNode findMin() {
        return min;
    }

    /**
     *
     * Delete the minimal item.
     * Return the number of links.
     *
     */
    public int deleteMin() {
        return 46; // should be replaced by student code

    }

    /**
     *
     * pre: 0 < diff < x.key
     * <p>
     * Decrease the key of x by diff and fix the heap.
     * Return the number of cuts.
     *
     */
    public void cut(HeapNode x, HeapNode y) {
        x.parent = null;
        y.rank -= 1;
        if (x.next.equals(x)) {
            y.child = null;
        }
        else{
            y.child = x.next;
            x.prev.next = x.next;
            x.next.prev = x.prev;
        }
        x.prev = start;
        x.next = start.next;
        start.next = x;
        x.removed = 0;
    }
    public int decreaseKey(HeapNode x, int diff) {
        int cnt = 0;
        x.key -= diff;
        if (x.parent != null) {
            HeapNode node = x.parent;
            cut(x, node);
            cnt += 1;
            this.numTrees += 1;
            node.removed += 1;

            while (node.removed == c) {
                if (node.parent == null) {
                    break;
                }
                HeapNode next = node.parent;
                cut(node, next);
                cnt += 1;
                this.numTrees += 1;
                node = next;
                node.removed += 1;
            }
        }
        totalCuts += cnt;
        return cnt; // should be replaced by student code
    }

    /**
     *
     * Delete the x from the heap.
     * Return the number of links.
     *
     */
    public int delete(HeapNode x) {
        decreaseKey(x, Integer.MAX_VALUE - x.key);
        return deleteMin();
    }


    /**
     *
     * Return the total number of links.
     *
     */
    public int totalLinks() {
        return this.totalLinks;
    }


    /**
     *
     * Return the total number of cuts.
     *
     */
    public int totalCuts() {
        return totalCuts;
    }


    /**
     *
     * Meld the heap with heap2
     *
     */
    public void meld(FibonacciHeap heap2) {
        if (heap2 == null || heap2.min == null) {
            return; // nothing to meld
        }

        // Add the second heap's nodes to the first heap (from the end of the first)
        if (this.start == null) {
            this.start = heap2.start;
        } else {
            HeapNode lastNode = this.start.prev;
            lastNode.next = heap2.start;
            heap2.start.prev = lastNode;
            heap2.start.prev.next = this.start;
        }

        this.size += heap2.size;
        this.numTrees += heap2.numTrees;

        heap2 = null;
    }

    /**
     *
     * Return the number of elements in the heap
     *
     */
    public int size() {
        return size; // should be replaced by student code
    }


    /**
     *
     * Return the number of trees in the heap.
     *
     */
    public int numTrees() {
        return numTrees; // should be replaced by student code
    }

    /**
     * Class implementing a node in a Fibonacci Heap.
     *
     */
    public static class HeapNode {
        public int key;
        public String info;
        public HeapNode child;
        public HeapNode next;
        public HeapNode prev;
        public HeapNode parent;
        public int rank;
        private int removed;

        public HeapNode(int key, String info) {
            this();
            this.key = key;
            this.info = info;
        }

        public HeapNode() {
            this.rank = 0;
            this.removed = 0;
        }
    }
}
