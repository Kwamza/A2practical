import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Anagrams {
    // signature: alphabetically sort the characters of a word.
    public static String signature(String word) {
        char[] chars = word.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: java Anagrams <inputfile>");
            System.exit(1);
        }

        String inputFile = args[0];
        System.out.println("Data file: " + inputFile);

        //Read & clean the file
        HashMap<String, Integer> D = new HashMap<>();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(inputFile),
                        StandardCharsets.ISO_8859_1));   // latin-1, like Python

        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            String[] words = line.split("\\s+");        // split on whitespace
            for (String w : words) {
                if (w.isEmpty()) continue;
                // Strip leading/trailing punctuation but keep apostrophes
                w = w.replaceAll("^[^a-zA-Z']+|[^a-zA-Z']+$", "");
                w = w.toLowerCase();        
                if (w.isEmpty()) continue;

                D.merge(w, 1, Integer::sum);         
            }
        }
        reader.close();
        System.out.printf("Lines read: %d | Unique words: %d%n", lineNumber, D.size());

        //Build the anagram groups
        HashMap<String, List<String>> A = new HashMap<>();

        for (String w : D.keySet()) {
            String sig = signature(w);
            A.computeIfAbsent(sig, k -> new ArrayList<>()).add(w);
        }

        //Print all anagram groups to stdout
        System.out.println("\n── Anagram groups (signature : [words]) ──");
        int groups = 0;
        for (Map.Entry<String, List<String>> entry : A.entrySet()) {
            if (entry.getValue().size() > 1) {
                System.out.printf("%-20s : %s%n",
                        entry.getKey(), entry.getValue());
                groups++;
            }
        }
        System.out.printf("%nTotal anagram groups found: %d%n", groups);

        // Build all cyclic permutations & write temp file
        List<String> anagramLines = new ArrayList<>();

        for (List<String> group : A.values()) {
            if (group.size() < 2) continue;

            // Build initial line as space-joined words
            String anagramList = String.join(" ", group);
            anagramLines.add(anagramList + "\\\\");    // LaTeX line break

            // Cyclic rotations
            List<String> cycle = new ArrayList<>(group);
            for (int r = 0; r < group.size() - 1; r++) {
                String first = cycle.remove(0);
                cycle.add(first);
                anagramLines.add(String.join(" ", cycle) + "\\\\");
            }
        }

        //Sort lines and write LaTeX output
        Collections.sort(anagramLines, String.CASE_INSENSITIVE_ORDER);

        new File("latex").mkdirs();
        PrintWriter texWriter = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream("latex/theAnagrams.tex"),
                        StandardCharsets.UTF_8));

        char letter = 'X';   // sentinel — guaranteed to differ from 'a'
        for (String lemma : anagramLines) {
            char initial = lemma.charAt(0);
            if (Character.toLowerCase(initial) != Character.toLowerCase(letter)) {
                letter = initial;
                texWriter.printf("%n\\vspace{14pt}%n\\noindent\\textbf{\\Large %s}\\\\*[+12pt]%n",
                        Character.toUpperCase(letter));
            }
            texWriter.println(lemma);
        }
        texWriter.close();
        System.out.println("\nLaTeX output written to: latex/theAnagrams.tex");
    }
}
