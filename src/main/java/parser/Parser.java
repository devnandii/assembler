package parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<String> instructions = new ArrayList<>();
    private int index = -1;
    private String current;

    public Parser(String filename) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(filename), StandardCharsets.UTF_8);
        for (String line : lines) {
            String clean = clean(line);
            if (!clean.isEmpty()) {
                instructions.add(clean);
            }
        }
    }

    private static String clean(String line) {
        int comment = line.indexOf("//");
        if (comment >= 0) {
            line = line.substring(0, comment);
        }
        return line.replaceAll("\\s+", "");
    }

    public boolean hasMoreInstructions() {
        return index + 1 < instructions.size();
    }

    public void advance() {
        index++;
        current = instructions.get(index);
    }

    public InstructionType instructionType() {
        if (current.startsWith("@")) {
            return InstructionType.A_INSTRUCTION;
        }
        if (current.startsWith("(")) {
            return InstructionType.L_INSTRUCTION;
        }
        return InstructionType.C_INSTRUCTION;
    }

    public String symbol() {
        if (current.startsWith("@")) {
            return current.substring(1);
        }
        // L_INSTRUCTION: (XXX)
        return current.substring(1, current.length() - 1);
    }

    public String dest() {
        int eq = current.indexOf('=');
        return eq >= 0 ? current.substring(0, eq) : "";
    }

    public String comp() {
        int eq = current.indexOf('=');
        int semi = current.indexOf(';');
        int start = eq >= 0 ? eq + 1 : 0;
        int end = semi >= 0 ? semi : current.length();
        return current.substring(start, end);
    }

    public String jump() {
        int semi = current.indexOf(';');
        return semi >= 0 ? current.substring(semi + 1) : "";
    }
}