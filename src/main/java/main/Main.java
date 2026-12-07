package main;

import code.Code;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import parser.InstructionType;
import parser.Parser;
import symboltable.SymbolTable;

public class Main {

    private static final int MAX_ADDRESS = 32767;
    private static final int FIRST_VARIABLE_ADDRESS = 16;

    public static void main(String[] args) {
        if (args.length != 1 || !args[0].endsWith(".asm")) {
            System.err.println("Uso: assembler caminho/Prog.asm");
            System.exit(1);
        }

        String entrada = args[0];
        String saida = entrada.substring(0, entrada.length() - 4) + ".hack";

        try {
            translate(entrada, saida);
        } catch (IOException e) {
            System.err.println("Erro de arquivo: " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Erro de montagem: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void translate(String entrada, String saida) throws IOException {
        SymbolTable table = firstPass(entrada);
        secondPass(entrada, saida, table);
    }

    /** Primeira passagem: registra os rótulos (XXX) com o endereço da próxima instrução. */
    public static SymbolTable firstPass(String entrada) throws IOException {
        SymbolTable table = new SymbolTable();
        Parser parser = new Parser(entrada);
        int rom = 0;

        while (parser.hasMoreInstructions()) {
            parser.advance();

            if (parser.instructionType() == InstructionType.L_INSTRUCTION) {
                String label = parser.symbol();
                if (table.contains(label)) {
                    throw new IllegalArgumentException("rótulo duplicado ou já definido: " + label);
                }
                table.addEntry(label, rom);
            } else {
                rom++;
            }
        }
        return table;
    }

    /** Segunda passagem: gera o código, resolvendo símbolos e alocando variáveis a partir de 16. */
    private static void secondPass(String entrada, String saida, SymbolTable table) throws IOException {
        Parser parser = new Parser(entrada);
        int nextVariable = FIRST_VARIABLE_ADDRESS;

        try (BufferedWriter out = Files.newBufferedWriter(Path.of(saida), StandardCharsets.UTF_8)) {
            while (parser.hasMoreInstructions()) {
                parser.advance();
                InstructionType tipo = parser.instructionType();

                if (tipo == InstructionType.A_INSTRUCTION) {
                    String symbol = parser.symbol();
                    int valor;

                    if (isNumber(symbol)) {
                        valor = Integer.parseInt(symbol);
                    } else {
                        if (!table.contains(symbol)) {
                            table.addEntry(symbol, nextVariable);
                            nextVariable++;
                        }
                        valor = table.getAddress(symbol);
                    }
                    out.write(encodeA(valor) + "\n");
                } else if (tipo == InstructionType.C_INSTRUCTION) {
                    out.write("111"
                            + Code.comp(parser.comp())
                            + Code.dest(parser.dest())
                            + Code.jump(parser.jump()) + "\n");
                }
                // L_INSTRUCTION: nada a gerar
            }
        }
    }

    private static boolean isNumber(String symbol) {
        return !symbol.isEmpty() && symbol.chars().allMatch(Character::isDigit);
    }

    private static String encodeA(int valor) {
        if (valor > MAX_ADDRESS) {
            throw new IllegalArgumentException("valor fora de 15 bits: " + valor);
        }
        return "0" + String.format("%15s", Integer.toBinaryString(valor)).replace(' ', '0');
    }
}