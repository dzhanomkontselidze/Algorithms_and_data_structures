import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCoding {

  
    private static class Node implements Comparable<Node> {
        char ch;      
        int freq;     
        Node left;    
        Node right;    

        Node(char ch, int freq) {
            this.ch = ch;
            this.freq = freq;
        }

        Node(int freq, Node left, Node right) {
            this.ch = '\0';
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() {
            return left == null && right == null;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.freq, other.freq);
        }
    }

    public static Map<Character, Integer> buildFrequencyMap(String text) {
        Map<Character, Integer> freqMap = new HashMap<>();
        for (char c : text.toCharArray()) {
            freqMap.put(c, freqMap.getOrDefault(c, 0) + 1);
        }
        return freqMap;
    }

    public static Node buildHuffmanTree(Map<Character, Integer> freqMap) {
        PriorityQueue<Node> pq = new PriorityQueue<>();

        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue()));
        }

        while (pq.size() > 1) {
            Node left = pq.poll();  
            Node right = pq.poll();


            Node parent = new Node(left.freq + right.freq, left, right);
            pq.add(parent);
        }

        return pq.poll(); 
    }
в)
    public static void generateCodes(Node root, String code, Map<Character, String> huffmanCodes) {
        if (root == null) {
            return;
        }
        if (root.isLeaf()) {
          
            huffmanCodes.put(root.ch, code.isEmpty() ? "0" : code);
            return;
        }
        generateCodes(root.left, code + "0", huffmanCodes);
        generateCodes(root.right, code + "1", huffmanCodes);
    }

    public static String encode(String text, Map<Character, String> huffmanCodes) {
        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            encoded.append(huffmanCodes.get(c));
        }
        return encoded.toString();
    }

    public static String decode(String encodedText, Node root) {
        StringBuilder decoded = new StringBuilder();
        Node current = root;

        for (char bit : encodedText.toCharArray()) {
            current = (bit == '0') ? current.left : current.right;

            if (current.isLeaf()) {
                decoded.append(current.ch);
                current = root; 
            }
        }
        return decoded.toString();
    }

    public static void main(String[] args) {
        String text = "абабагаламага";

        Map<Character, Integer> freqMap = buildFrequencyMap(text);

   
        Node root = buildHuffmanTree(freqMap);

        Map<Character, String> huffmanCodes = new HashMap<>();
        generateCodes(root, "", huffmanCodes);

        System.out.println("Початкова фраза: \"" + text + "\"");
        System.out.println("\nСловник кодування:");
        System.out.printf("%-8s | %-10s | %-10s%n", "Символ", "Частота", "Код");
        System.out.println("----------------------------------");
        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            char ch = entry.getKey();
            System.out.printf("%-8s | %-10d | %-10s%n", ch, entry.getValue(), huffmanCodes.get(ch));
        }

        String encodedText = encode(text, huffmanCodes);
        String decodedText = decode(encodedText, root);

        System.out.println("\nЗакодований рядок: " + encodedText);
        System.out.println("Декодований рядок: " + decodedText);

        int uniqueChars = freqMap.size();
      
        int bitsPerCharUniform = (uniqueChars <= 1) ? 1 : (int) Math.ceil(Math.log(uniqueChars) / Math.log(2));
        int uniformTotalBits = text.length() * bitsPerCharUniform;
        int huffmanTotalBits = encodedText.length();

        System.out.println("\n=== Порівняння ефективності ===");
        System.out.println("Довжина тексту: " + text.length() + " символів (" + uniqueChars + " унікальних)");
        System.out.println("Рівномірний код (" + bitsPerCharUniform + " біт/символ): " + uniformTotalBits + " біт");
        System.out.println("Код Хаффмана (змінної довжини): " + huffmanTotalBits + " біт");
        double compression = (1.0 - (double) huffmanTotalBits / uniformTotalBits) * 100;
        System.out.printf("Економія пам'яті: %.1f%%%n", compression);
    }
}
