package parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ParserTest {

    @TempDir
    Path tmp;

    private Parser parserDe(String conteudo) throws IOException {
        Path arquivo = tmp.resolve("Teste.asm");
        Files.writeString(arquivo, conteudo);
        return new Parser(arquivo.toString());
    }

    @Test
    void ignoraComentariosEEspacos() throws IOException {
        Parser p = parserDe("// comentário\n\n   @2   // fim de linha\n\tD=A\n");

        assertTrue(p.hasMoreInstructions());
        p.advance();
        assertEquals(InstructionType.A_INSTRUCTION, p.instructionType());
        p.advance();
        assertEquals(InstructionType.C_INSTRUCTION, p.instructionType());
        assertFalse(p.hasMoreInstructions());
    }

    @Test
    void arquivoSoComComentariosNaoTemInstrucoes() throws IOException {
        Parser p = parserDe("// nada\n\n   \n");
        assertFalse(p.hasMoreInstructions());
    }

    @Test
    void aceitaFimDeLinhaWindows() throws IOException {
        Parser p = parserDe("@21\r\nD=A\r\n");

        p.advance();
        assertEquals("21", p.symbol());
        p.advance();
        assertEquals("A", p.comp());
    }

    @Test
    void reconheceOsTresTiposDeInstrucao() throws IOException {
        Parser p = parserDe("@LOOP\n(END)\nD;JGT\n");

        p.advance();
        assertEquals(InstructionType.A_INSTRUCTION, p.instructionType());
        p.advance();
        assertEquals(InstructionType.L_INSTRUCTION, p.instructionType());
        p.advance();
        assertEquals(InstructionType.C_INSTRUCTION, p.instructionType());
    }

    @Test
    void symbolParaAeL() throws IOException {
        Parser p = parserDe("@21\n@LOOP\n(END)\n");

        p.advance();
        assertEquals("21", p.symbol());
        p.advance();
        assertEquals("LOOP", p.symbol());
        p.advance();
        assertEquals("END", p.symbol());
    }

    @Test
    void camposDeCInstructionCompleta() throws IOException {
        Parser p = parserDe("AMD=D+M;JEQ\n");
        p.advance();

        assertEquals("AMD", p.dest());
        assertEquals("D+M", p.comp());
        assertEquals("JEQ", p.jump());
    }

    @Test
    void cInstructionSemJump() throws IOException {
        Parser p = parserDe("MD=M+1\n");
        p.advance();

        assertEquals("MD", p.dest());
        assertEquals("M+1", p.comp());
        assertEquals("", p.jump());
    }

    @Test
    void cInstructionSemDest() throws IOException {
        Parser p = parserDe("0;JMP\n");
        p.advance();

        assertEquals("", p.dest());
        assertEquals("0", p.comp());
        assertEquals("JMP", p.jump());
    }

    @Test
    void espacosDentroDaInstrucaoSaoRemovidos() throws IOException {
        Parser p = parserDe("D = D + 1 ; JGT\n");
        p.advance();

        assertEquals("D", p.dest());
        assertEquals("D+1", p.comp());
        assertEquals("JGT", p.jump());
    }
}