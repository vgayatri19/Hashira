import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class PolynomialConstantFinder {

    public static void main(String[] args) {
        try {
            // ✅ Check if filename is passed
            if (args.length == 0) {
                System.out.println("Usage: java PolynomialConstantFinder <json-file>");
                return;
            }

            String fileName = args[0];

            // ✅ Read entire JSON file into a string
            StringBuilder sb = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
            br.close();

            String json = sb.toString();

            // ✅ Extract n and k
            int n = extractInt(json, "\"n\"");
            int k = extractInt(json, "\"k\"");

            // ✅ Collect first k roots
            List<BigInteger> roots = new ArrayList<>();
            for (int i = 1; i <= k; i++) {
                String sectionKey = "\"" + i + "\"";

                int base = extractInt(json.substring(json.indexOf(sectionKey)), "\"base\"");
                String value = extractString(json.substring(json.indexOf(sectionKey)), "\"value\"");

                BigInteger root = new BigInteger(value, base);
                roots.add(root);
            }

            // ✅ Compute constant term = (-1)^k * product of roots
            BigInteger product = BigInteger.ONE;
            for (BigInteger r : roots) {
                product = product.multiply(r);
            }
            if (k % 2 != 0) {
                product = product.negate();
            }

            System.out.println("Constant term of polynomial = " + product);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Helper: extract integer after a key (whitespace tolerant)
    private static int extractInt(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) {
            throw new RuntimeException("Key not found: " + key);
        }
        idx += key.length();

        // ✅ Move forward until digit is found
        while (idx < json.length() && !Character.isDigit(json.charAt(idx))) {
            idx++;
        }

        StringBuilder num = new StringBuilder();
        while (idx < json.length() && Character.isDigit(json.charAt(idx))) {
            num.append(json.charAt(idx++));
        }

        if (num.length() == 0) {
            throw new RuntimeException("No number found after key: " + key);
        }

        return Integer.parseInt(num.toString());
    }

    // --- Helper: extract string after a key (whitespace tolerant)
    private static String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) {
            throw new RuntimeException("Key not found: " + key);
        }

        // ✅ Move to first quote
        idx = json.indexOf("\"", idx + key.length());
        if (idx == -1) throw new RuntimeException("Opening quote not found for: " + key);
        idx++; // skip quote

        StringBuilder val = new StringBuilder();
        while (idx < json.length() && json.charAt(idx) != '"') {
            val.append(json.charAt(idx++));
        }

        if (val.length() == 0) {
            throw new RuntimeException("No string value found for key: " + key);
        }

        return val.toString();
    }
}
