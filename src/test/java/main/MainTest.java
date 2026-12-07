package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import symboltable.SymbolTable;

class MainTest {

    @TempDir
    Path tmp;

    private Path escreve(String nome, String conteudo) throws IOException {
        Path arquivo = tmp.resolve(nome);
        Files.writeString(arquivo, conteudo);
        return arquivo;
    }

    /** Monta o programa e devolve as linhas do .hack. */
    private List<String> monta(String asm) throws IOException {
        Path entrada = escreve("Prog.asm", asm);
        Path saida = tmp.resolve("Prog.hack");
        Main.translate(entrada.toString(), saida.toString());
        return Files.readAllLines(saida);
    }

    @Test
    void primeiraPassagemRegistraRotuloComEnderecoDaProximaInstrucao() throws IOException {
        Path asm = escreve("Rotulos.asm",
                "@2\nD=A\n(LOOP)\nD=D+1\n@LOOP\n0;JMP\n(END)\n@END\n0;JMP\n");

        SymbolTable table = Main.firstPass(asm.toString());

        assertEquals(2, table.getAddress("LOOP"));
        assertEquals(5, table.getAddress("END"));
    }

    @Test
    void rotuloUsadoAntesDeDeclaradoEResolvido() throws IOException {
        List<String> hack = monta("@END\n0;JMP\n(END)\n@END\n0;JMP\n");

        assertEquals(4, hack.size());                     // (END) não gera linha
        assertEquals("0000000000000010", hack.get(0));   // @END -> 2
        assertEquals("0000000000000010", hack.get(2));
    }

    @Test
    void rotuloDuplicadoLancaExcecao() throws IOException {
        Path asm = escreve("Dup.asm", "(X)\n@1\n(X)\n@2\n");
        assertThrows(IllegalArgumentException.class, () -> Main.firstPass(asm.toString()));
    }

    @Test
    void rotuloComNomeDeSimboloPredefinidoLancaExcecao() throws IOException {
        Path asm = escreve("Pre.asm", "(SCREEN)\n@1\n");
        assertThrows(IllegalArgumentException.class, () -> Main.firstPass(asm.toString()));
    }

    @Test
    void variaveisComecamEm16EReutilizamOMesmoEndereco() throws IOException {
        List<String> hack = monta("@i\nM=1\n@sum\nM=0\n@i\nD=M\n");

        assertEquals("0000000000010000", hack.get(0));   // i   -> 16
        assertEquals("0000000000010001", hack.get(2));   // sum -> 17
        assertEquals("0000000000010000", hack.get(4));   // i   -> 16 de novo
    }

    @Test
    void simbolosPredefinidosSaoResolvidos() throws IOException {
        List<String> hack = monta("@R0\n@R15\n@SP\n@THAT\n@SCREEN\n@KBD\n");

        assertEquals("0000000000000000", hack.get(0));
        assertEquals("0000000000001111", hack.get(1));
        assertEquals("0000000000000000", hack.get(2));
        assertEquals("0000000000000100", hack.get(3));
        assertEquals("0100000000000000", hack.get(4));   // 16384
        assertEquals("0110000000000000", hack.get(5));   // 24576
    }

    @Test
    void maxComSimbolosIgualAMaxSemSimbolos() throws IOException {
        String comSimbolos = String.join("\n",
                "@R0", "D=M", "@R1", "D=D-M", "@OUTPUT_FIRST", "D;JGT",
                "@R1", "D=M", "@OUTPUT_D", "0;JMP",
                "(OUTPUT_FIRST)", "@R0", "D=M",
                "(OUTPUT_D)", "@R2", "M=D",
                "(INFINITE_LOOP)", "@INFINITE_LOOP", "0;JMP", "");
        String semSimbolos = String.join("\n",
                "@0", "D=M", "@1", "D=D-M", "@10", "D;JGT",
                "@1", "D=M", "@12", "0;JMP",
                "@0", "D=M",
                "@2", "M=D",
                "@14", "0;JMP", "");

        List<String> a = monta(comSimbolos);
        assertEquals(16, a.size());
        assertEquals(monta(semSimbolos), a);
    }

    @Test
    void maiorValorDe15BitsEAceito() throws IOException {
        assertEquals("0111111111111111", monta("@32767\n").get(0));
    }

    @Test
    void valorAcimaDe15BitsLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> monta("@32768\n"));
    }

    /**
     * Teste opcional: define a variável de ambiente P6 com o caminho da pasta
     * projects/6. Sem ela, o teste é ignorado.
     */
    @Test
    void programasComSimbolosSaoIdenticosAsVersoesL() throws IOException {
        String p6 = System.getenv("P6");
        Assumptions.assumeTrue(p6 != null && Files.isDirectory(Path.of(p6)),
                "variável de ambiente P6 não definida");

        String[][] pares = {
                {"max/Max.asm", "max/MaxL.asm"},
                {"rect/Rect.asm", "rect/RectL.asm"},
                {"pong/Pong.asm", "pong/PongL.asm"}
        };

        for (String[] par : pares) {
            Path comSimbolos = tmp.resolve("S.hack");
            Path semSimbolos = tmp.resolve("L.hack");
            Main.translate(Path.of(p6, par[0]).toString(), comSimbolos.toString());
            Main.translate(Path.of(p6, par[1]).toString(), semSimbolos.toString());

            assertEquals(Files.readAllLines(semSimbolos), Files.readAllLines(comSimbolos),
                    "divergência em " + par[0]);
        }
    }
}