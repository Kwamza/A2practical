class tNode {
    int data;
    tNode left, right;

    public tNode(int item) {
        data = item;
        left = right = null;
    }
} 
public class tryBST {
    tNode root;

    public tryBST() {
        root = null;
    }

    //Predicate to check if the tree is a valid BST
    public boolean isBST() {
        return isBSTUtil(root, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    private boolean isBSTUtil(tNode node, int min, int max) {
        if (node == null) return true;
        if (node.data <= min || node.data >= max) return false;
        return isBSTUtil(node.left, min, node.data) && isBSTUtil(node.right, node.data, max);
    }

    public void insert(int key) {
        root = insertRec(root, key);
    }

    private tNode insertRec(tNode root, int key) {
        if (root == null) {
            root = new tNode(key);
            return root;
        }
        if (key < root.data)
            root.left = insertRec(root.left, key);
        else if (key > root.data)
            root.right = insertRec(root.right, key);
        return root;
    }

    //Populate tree by finding the middle and recursing on left/right halves
    public void populateTree(int start, int end) {
        if (start > end) return;
        int mid = start + (end - start) / 2;
        insert(mid);
        populateTree(start, mid - 1);
        populateTree(mid + 1, end);
    }

    // Standard BST Delete
    public void delete(int key) {
        root = deleteRec(root, key);
    }

    private tNode deleteRec(tNode root, int key) {
        if (root == null) return root;

        if (key < root.data) {
            root.left = deleteRec(root.left, key);
        } else if (key > root.data) {
            root.right = deleteRec(root.right, key);
        } else {
            //Node with only one child or no child
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;

            //Get the inorder successor (smallest in the right subtree)
            root.data = minValue(root.right);
            root.right = deleteRec(root.right, root.data);
        }
        return root;
    }

    private int minValue(tNode root) {
        int minv = root.data;
        while (root.left != null) {
            minv = root.left.data;
            root = root.left;
        }
        return minv;
    }

    //Helper method for standard deviation
    public static double calculateSD(long[] timeArray, double mean) {
        double standardDeviation = 0.0;
        for (long num : timeArray) {
            standardDeviation += Math.pow(num - mean, 2);
        }
        return Math.sqrt(standardDeviation / timeArray.length);
    }

    public static void main(String[] args) {
        int n = 20; 
        int maxVal = (1 << n) - 1; // 2^n - 1
        int repetitions = 30;

        long[] populateTimes = new long[repetitions];
        long[] removeTimes = new long[repetitions];
        long totalPopulateTime = 0;
        long totalRemoveTime = 0;

        System.out.println("Running test with n = " + n + " (" + maxVal + " keys)...");
        System.out.println("Gathering statistics over " + repetitions + " repetitions...\n");

        for (int i = 0; i < repetitions; i++) {
            tryBST tree = new tryBST();

            // Measure Population Time
            long startPop = System.currentTimeMillis();
            tree.populateTree(1, maxVal);
            long endPop = System.currentTimeMillis();
            
            populateTimes[i] = (endPop - startPop);
            totalPopulateTime += populateTimes[i];

            // Verify it's a perfect BST on the first run
            if (i == 0) {
                if (!tree.isBST()) {
                    System.out.println("ERROR: Tree is not a valid BST!");
                    return;
                }
            }

            // Measure Even Number Removal Time
            long startRem = System.currentTimeMillis();
            for (int k = 2; k <= maxVal; k += 2) {
                tree.delete(k);
            }
            long endRem = System.currentTimeMillis();
            
            removeTimes[i] = (endRem - startRem);
            totalRemoveTime += removeTimes[i];
        }

        double avgPopulate = (double) totalPopulateTime / repetitions;
        double avgRemove = (double) totalRemoveTime / repetitions;

        // Calculate Standard Deviations
        double sdPopulate = calculateSD(populateTimes, avgPopulate);
        double sdRemove = calculateSD(removeTimes, avgRemove);

        System.out.printf("%-30s %-15s %-20s %-20s%n", 
            "Method", "Number of keys n", "Average time in ms.", "Standard Deviation");
        System.out.printf("%-30s %-15d %-20.2f %-20.2f%n", 
            "Populate tree", n, avgPopulate, sdPopulate);
        System.out.printf("%-30s %-15d %-20.2f %-20.2f%n", 
            "Remove evens from the tree", n, avgRemove, sdRemove);
            
        System.out.println("\nNote: If average times are below 1000ms, increase the value of n.");
    }   
}
