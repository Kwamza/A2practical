import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Anagrams {
    // Helper method
    public static String signature(String word) {
        char[] chars = word.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }

    public static void main(String[] args) {
        String inputFile = args.length == 1 ? args[0] : "joyce1922_ulysses.text";
        System.out.println("Data file: " + inputFile);

        //Read data, clean it up, and separate into words 
        Map<String, Integer> wordFrequencies = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] words = line.split("\\s+"); 
                
                for (String w : words) {
                    // Clean up word but leave apostrophes, and make lowercase [cite: 48]
                    w = w.replaceAll("^[^a-zA-Z0-9']+|[^a-zA-Z0-9']+$", "").toLowerCase();
                    
                    if (!w.isEmpty()) {
                        wordFrequencies.put(w, wordFrequencies.getOrDefault(w, 0) + 1);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        //Make signatures and collect words with the same signature 
        Map<String, List<String>> anagramMap = new HashMap<>();

        for (String w : wordFrequencies.keySet()) {
            String sig = signature(w);
            
            if (!anagramMap.containsKey(sig)) {
                List<String> list = new ArrayList<>();
                list.add(w);
                anagramMap.put(sig, list);
            } else {
                anagramMap.get(sig).add(w);
            }
        }

        //Create permutations of lists with length > 1
        List<String> sortedAnagramLines = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : anagramMap.entrySet()) {
            List<String> anagrams = entry.getValue();
            
            if (anagrams.size() > 1) { // Anagrams are words whose lists are two or longer [cite: 51]
                String anagramList = String.join(" ", anagrams);
                sortedAnagramLines.add(anagramList + "\\\\");
                
                // Create permutations (rotations) of the anagram list
                for (int i = 0; i < anagrams.size() - 1; i++) {
                    int spaceIndex = anagramList.indexOf(' ');
                    if (spaceIndex != -1) {
                        anagramList = anagramList.substring(spaceIndex + 1) + " " + anagramList.substring(0, spaceIndex);
                        sortedAnagramLines.add(anagramList + "\\\\");
                    }
                }
            }
        }

        //Sort the lines alphabetically in memory
        Collections.sort(sortedAnagramLines);

        //Produce a Dictionary of Anagrams for a LaTeX document 
        File latexDir = new File("latex");
        if (!latexDir.exists()) {
            latexDir.mkdir();
        }

        try (PrintWriter texOut = new PrintWriter(new FileWriter("latex/theAnagrams.tex"))) {
            char currentLetter = 'X';
            
            for (String lemma : sortedAnagramLines) {
                if (lemma.isEmpty()) continue;
                
                char initial = lemma.charAt(0);
                if (Character.toLowerCase(initial) != Character.toLowerCase(currentLetter)) {
                    currentLetter = initial;
                    texOut.println("\n\\vspace{14pt}\n\\noindent\\textbf{\\Large " 
                            + Character.toUpperCase(initial) + "}\\\\*[+12pt]");
                }
                texOut.println(lemma);
            }
            System.out.println("Successfully generated latex/theAnagrams.tex!");
        } catch (IOException e) {
            System.out.println("Error writing LaTeX file: " + e.getMessage());
        }
    }
}

