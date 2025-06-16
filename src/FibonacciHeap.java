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
        if (start == null) {
            start = node;
            node.next = node;
            node.prev = node;
            min = node;
        }
        else {
            node.next = start;
            node.prev = start.prev;

            start.prev.next = node;
            start.prev = node;


            if (min == null || node.key < min.key) {
                min = node;
            }
            start = node;
        }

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
    public int logInC(int n){
        int cnt = 0;
        while (n > 0){
            n /= c;
            cnt++;
        }
        return cnt;
    }
    public int deleteMin() {
        if (min == null) {
            return -1; // or throw exception
        }

        HeapNode oldMin = min;

        // If min has children, add them to root list
        if (min.child != null) {
            HeapNode child = min.child;
            HeapNode firstChild = child;

            // Count children and set their parent to null
            int childCount = 0;
            do {
                child.parent = null;
                child = child.next;
                childCount++;
            } while (child != firstChild);

            // Connect children to root list
            HeapNode minPrev = min.prev;
            HeapNode minNext = min.next;

            minPrev.next = firstChild;
            firstChild.prev = minPrev;

            HeapNode lastChild = firstChild.prev;
            lastChild.next = minNext;
            minNext.prev = lastChild;

            numTrees += childCount;
        } else {
            // No children, just remove min from root list
            min.prev.next = min.next;
            min.next.prev = min.prev;
        }

        // Update start pointer if it was pointing to min
        if (start == min) {
            start = (min.next == min) ? null : min.next;
        }

        size--;
        numTrees--; // We removed the min node

        // If heap is now empty
        if (size == 0) {
            min = null;
            start = null;
            numTrees = 0;
            return oldMin.key;
        }

        // Consolidate trees
        HeapNode[] trees = toBuckets();
        fromBuckets(trees);

        return oldMin.key;
    }

    /**
     * Consolidate trees without using collections
     */
    public HeapNode[] toBuckets() {
        if (start == null) return new HeapNode[0];

        int maxRank = logInC(size) + 5; // Add some buffer
        HeapNode[] buckets = new HeapNode[maxRank];

        // Process all nodes in root list
        HeapNode current = start;
        HeapNode next = null;

        // First, break the circular list to avoid infinite loops
        start.prev.next = null;

        while (current != null) {
            next = current.next;

            // Make current a single-node circular list
            current.next = current;
            current.prev = current;
            current.parent = null;

            HeapNode x = current;
            int degree = x.rank;

            // Consolidate trees of same degree
            while (degree < buckets.length && buckets[degree] != null) {
                HeapNode y = buckets[degree];
                buckets[degree] = null;

                // Make sure x has smaller key (will be parent)
                if (x.key > y.key) {
                    HeapNode temp = x;
                    x = y;
                    y = temp;
                }

                // Link y under x
                linkTrees(x, y);
                degree++;
            }

            if (degree < buckets.length) {
                buckets[degree] = x;
            }

            current = next;
        }

        // Rebuild root list from buckets
        return buckets;
    }

    /**
     * Rebuild root list from buckets array
     */
    public void fromBuckets(HeapNode[] buckets) {
        min = null;
        start = null;
        numTrees = 0;

        // Find first non-null bucket
        HeapNode first = null;
        HeapNode last = null;

        for (int i = 0; i < buckets.length; i++) {
            if (buckets[i] != null) {
                HeapNode node = buckets[i];
                node.parent = null;

                if (first == null) {
                    // First node becomes start of list
                    first = node;
                    last = node;
                    node.next = node;
                    node.prev = node;
                    min = node;
                    start = node;
                } else {
                    // Add node to circular list
                    node.next = first;
                    node.prev = last;
                    last.next = node;
                    first.prev = node;
                    last = node;

                    // Update minimum if necessary
                    if (node.key < min.key) {
                        min = node;
                    }
                }
                numTrees++;
            }
        }
    }

    /**
     * Helper method to link two trees during consolidation
     */
    public void linkTrees(HeapNode parent, HeapNode child) {
        // Make child a child of parent
        child.parent = parent;

        if (parent.child == null) {
            parent.child = child;
            child.next = child;
            child.prev = child;
        } else {
            // Add child to parent's child list
            child.next = parent.child;
            child.prev = parent.child.prev;
            parent.child.prev.next = child;
            parent.child.prev = child;
        }

        parent.rank++;
        child.removed = 0;
        totalLinks++;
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
