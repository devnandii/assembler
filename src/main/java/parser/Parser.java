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
}