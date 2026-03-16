import java.io.*;
import java.util.*;

public class tryHeapsort {

    static class Node {
        String word;
        Node(String word) {
            this.word = word;
        }
    }

    
    // Heap fields
    private Node[] heap;
    private int size;

    public tryHeapsort(int capacity) {
        heap = new Node[capacity];
        size = 0;
    }

    // Some helper Methods
    private int parent(int i) { return (i - 1) / 2; }
    private int left(int i)   { return 2 * i + 1; }
    private int right(int i)  { return 2 * i + 2; }

    private void swap(int i, int j) {
        Node temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    // Compares two nodes alphabetically
    private int compare(Node a, Node b) {
        return a.word.compareTo(b.word);
    }


    private void siftDown(int i, int heapSize) {
        int largest = i;
        int left    = left(i);
        int right   = right(i);

        if (left < heapSize && compare(heap[left], heap[largest]) > 0)
            largest = left;
        if (right < heapSize && compare(heap[right], heap[largest]) > 0)
            largest = right;

        if (largest != i) {
            swap(i, largest);
            siftDown(largest, heapSize);
        }
    }


    private void siftUp(int i) {
        while (i > 0 && compare(heap[parent(i)], heap[i]) < 0) {
            swap(i, parent(i));
            i = parent(i);
        }
    }


    public void buildUp(Node[] data) {
        size = data.length;
        heap = Arrays.copyOf(data, size);
        // Start from last internal node, sift down each
        for (int i = (size / 2) - 1; i >= 0; i--) {
            siftDown(i, size);
        }
    }

    public void insert(Node n) {
        heap[size] = n;
        siftUp(size);
        size++;
    }

    public void buildTopDown(Node[] data) {
        size = 0;
        heap = new Node[data.length];
        for (Node n : data) {
            insert(n);
        }
    }


    public String[] heapSort() {
        // Working on a copy so original heap is preserved
        Node[] temp = Arrays.copyOf(heap, size);
        int n = size;

        for (int i = n - 1; i > 0; i--) {
            // Swap root (max) to the end
            Node t = temp[0];
            temp[0] = temp[i];
            temp[i] = t;
            siftDownOnArray(temp, 0, i);
        }

        // temp is now in ascending order
        String[] sorted = new String[n];
        for (int i = 0; i < n; i++) sorted[i] = temp[i].word;
        return sorted;
    }

    
    private void siftDownOnArray(Node[] arr, int i, int heapSize) {
        int largest = i;
        int left    = 2 * i + 1;
        int right   = 2 * i + 2;

        if (left < heapSize && compare(arr[left], arr[largest]) > 0)
            largest = left;
        if (right < heapSize && compare(arr[right], arr[largest]) > 0)
            largest = right;

        if (largest != i) {
            Node t = arr[i]; arr[i] = arr[largest]; arr[largest] = t;
            siftDownOnArray(arr, largest, heapSize);
        }
    }


    public static Node[] loadWords(String filename) throws IOException {
        List<String> words = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            String w = line.trim();
            if (!w.isEmpty()) words.add(w);
        }
        br.close();

        Node[] nodes = new Node[words.size()];
        for (int i = 0; i < words.size(); i++)
            nodes[i] = new Node(words.get(i));
        return nodes;
    }

    // Display first n sorted results
    public static void displayFirst(String[] sorted, int n) {
        System.out.println("First " + n + " sorted words:");
        for (int i = 0; i < Math.min(n, sorted.length); i++)
            System.out.println("  " + sorted[i]);
    }

    public static void main(String[] args) throws IOException {

        // ── Short test array (≤20 words) ──────────────────────────────
        System.out.println("===== SHORT TEST (20 words) =====");
        String[] testWords = {
                "zebra","mango","apple","fig","date","grape","kiwi",
                "lemon","nectarine","orange","pear","quince","raspberry",
                "strawberry","tangerine","ugli","vanilla","watermelon",
                "xigua","yuzu"
        };
        Node[] testNodes = new Node[testWords.length];
        for (int i = 0; i < testWords.length; i++)
            testNodes[i] = new Node(testWords[i]);

        tryHeapsort h = new tryHeapsort(testNodes.length);

        h.buildUp(testNodes);
        String[] sorted = h.heapSort();
        System.out.print("Bottom-up sorted: ");
        System.out.println(Arrays.toString(sorted));

        h.buildTopDown(testNodes);
        sorted = h.heapSort();
        System.out.print("Top-down sorted:  ");
        System.out.println(Arrays.toString(sorted));

        // ── Full Ulysses dataset ──────────────────────────────────────
        System.out.println("\n===== FULL ULYSSES DATASET =====");
        // Adjust path to match your cleaned words file from last week's prac
        Node[] words = loadWords("joyce1922_ulysses.text");
        System.out.println("Total words loaded: " + words.length);

        tryHeapsort heap1 = new tryHeapsort(words.length);
        tryHeapsort heap2 = new tryHeapsort(words.length);

        //Bottom-Up build + sort
        long start = System.currentTimeMillis();
        heap1.buildUp(words);
        long buildUpTime = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        String[] sortedBottomUp = heap1.heapSort();
        long sortUpTime = System.currentTimeMillis() - start;

        //Top-Down build + sort
        start = System.currentTimeMillis();
        heap2.buildTopDown(words);
        long buildDownTime = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        String[] sortedTopDown = heap2.heapSort();
        long sortDownTime = System.currentTimeMillis() - start;

        //Display timings
        System.out.println("\n========== TIMINGS ==========");
        System.out.printf("Bottom-Up build time : %d ms%n", buildUpTime);
        System.out.printf("Top-Down build time  : %d ms%n", buildDownTime);
        System.out.printf("Sort time (shared)   : bottom-up heap -> %d ms  |  top-down heap -> %d ms%n",
                          sortUpTime, sortDownTime);
        System.out.printf("Total bottom-up      : %d ms%n", buildUpTime + sortUpTime);
        System.out.printf("Total top-down       : %d ms%n", buildDownTime + sortDownTime);
        System.out.println("==============================");
    }


}
