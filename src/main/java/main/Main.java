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
        Parser parser = new Parser(entrada);

        try (BufferedWriter out = Files.newBufferedWriter(Path.of(saida), StandardCharsets.UTF_8)) {
            while (parser.hasMoreInstructions()) {
                parser.advance();
                InstructionType tipo = parser.instructionType();

                if (tipo == InstructionType.A_INSTRUCTION) {
                    out.write(encodeA(parser.symbol()) + "\n");
                } else if (tipo == InstructionType.C_INSTRUCTION) {
                    out.write("111"
                            + Code.comp(parser.comp())
                            + Code.dest(parser.dest())
                            + Code.jump(parser.jump()) + "\n");
                }
                // L_INSTRUCTION não gera código (tratada na Etapa 2)
            }
        }
    }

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

    private static String encodeA(String symbol) {
        if (!symbol.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                    "símbolo '" + symbol + "' não suportado ainda (Etapa 1 só aceita números)");
        }
        int valor = Integer.parseInt(symbol);
        if (valor > MAX_ADDRESS) {
            throw new IllegalArgumentException("valor fora de 15 bits: " + valor);
        }
        return "0" + String.format("%15s", Integer.toBinaryString(valor)).replace(' ', '0');
    }
}