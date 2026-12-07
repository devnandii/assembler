package symboltable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SymbolTableTest {

    private SymbolTable st;

    @BeforeEach
    void criaTabela() {
        st = new SymbolTable();
    }

    @Test
    void registradoresR0aR15() {
        for (int i = 0; i <= 15; i++) {
            assertTrue(st.contains("R" + i));
            assertEquals(i, st.getAddress("R" + i));
        }
    }

    @Test
    void registradoresNaoPassamDeR15() {
        assertFalse(st.contains("R16"));
    }

    @Test
    void simbolosPredefinidosDaMaquinaVirtual() {
        assertEquals(0, st.getAddress("SP"));
        assertEquals(1, st.getAddress("LCL"));
        assertEquals(2, st.getAddress("ARG"));
        assertEquals(3, st.getAddress("THIS"));
        assertEquals(4, st.getAddress("THAT"));
    }

    @Test
    void simbolosDeEntradaESaida() {
        assertEquals(16384, st.getAddress("SCREEN"));
        assertEquals(24576, st.getAddress("KBD"));
    }

    @Test
    void simboloNovoNaoExisteAteSerAdicionado() {
        assertFalse(st.contains("LOOP"));
        st.addEntry("LOOP", 10);
        assertTrue(st.contains("LOOP"));
        assertEquals(10, st.getAddress("LOOP"));
    }

    @Test
    void variaveisPodemUsarEnderecosAPartirDe16() {
        st.addEntry("i", 16);
        st.addEntry("sum", 17);
        assertEquals(16, st.getAddress("i"));
        assertEquals(17, st.getAddress("sum"));
    }

    @Test
    void tabelasSaoIndependentes() {
        st.addEntry("X", 99);
        assertFalse(new SymbolTable().contains("X"));
    }

    @Test
    void simboloInexistenteLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> st.getAddress("NAO_EXISTE"));
    }

    @Test
    void simbolosDistinguemMaiusculasDeMinusculas() {
        assertFalse(st.contains("screen"));
        assertFalse(st.contains("r0"));
    }
}