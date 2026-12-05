package code;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CodeTest {

    @Test
    void destTraduzTodosOsMnemonicos() {
        assertEquals("000", Code.dest(""));
        assertEquals("001", Code.dest("M"));
        assertEquals("010", Code.dest("D"));
        assertEquals("011", Code.dest("MD"));
        assertEquals("100", Code.dest("A"));
        assertEquals("101", Code.dest("AM"));
        assertEquals("110", Code.dest("AD"));
        assertEquals("111", Code.dest("AMD"));
    }

    @Test
    void destAceitaSinonimosDMeADM() {
        assertEquals(Code.dest("MD"), Code.dest("DM"));
        assertEquals(Code.dest("AMD"), Code.dest("ADM"));
    }

    @Test
    void jumpTraduzTodosOsMnemonicos() {
        assertEquals("000", Code.jump(""));
        assertEquals("001", Code.jump("JGT"));
        assertEquals("010", Code.jump("JEQ"));
        assertEquals("011", Code.jump("JGE"));
        assertEquals("100", Code.jump("JLT"));
        assertEquals("101", Code.jump("JNE"));
        assertEquals("110", Code.jump("JLE"));
        assertEquals("111", Code.jump("JMP"));
    }

    @Test
    void compComRegistradorA() {
        assertEquals("0101010", Code.comp("0"));
        assertEquals("0111111", Code.comp("1"));
        assertEquals("0111010", Code.comp("-1"));
        assertEquals("0001100", Code.comp("D"));
        assertEquals("0110000", Code.comp("A"));
        assertEquals("0011111", Code.comp("D+1"));
        assertEquals("0000010", Code.comp("D+A"));
        assertEquals("0010101", Code.comp("D|A"));
    }

    @Test
    void compComMemoriaTemBitAUm() {
        assertEquals("1110000", Code.comp("M"));
        assertEquals("1110111", Code.comp("M+1"));
        assertEquals("1000010", Code.comp("D+M"));
        assertEquals("1010011", Code.comp("D-M"));
        assertEquals("1000111", Code.comp("M-D"));
        assertEquals("1010101", Code.comp("D|M"));
    }

    @Test
    void instrucaoCCompletaDoEnunciado() {
        // MD=M+1 -> 1111110111011000
        String bits = "111" + Code.comp("M+1") + Code.dest("MD") + Code.jump("");
        assertEquals("1111110111011000", bits);
    }

    @Test
    void mnemonicoInvalidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> Code.comp("X+1"));
        assertThrows(IllegalArgumentException.class, () -> Code.dest("Z"));
        assertThrows(IllegalArgumentException.class, () -> Code.jump("JXX"));
    }
}