# Assembler — Montador Hack

Montador (assembler) que traduz programas em **Assembly Hack**
(`.asm`) para **código de máquina binário** (`.hack`), executável no CPU
Emulator do Nand2Tetris. Referente ao Projeto 06.

## 👥 Integrantes

- Irlanda Hildeney Oliveira Teixeira — 20250013345
- Isaque Mendonça Costa — 20250042641

## 💻 Linguagem e versão

Java 27.0.1.1 (mínimo: Java 17).

Escolhemos Java para manter o mesmo padrão do nosso VMTranslator
(pacotes por módulo, testes com JUnit).

## 📁 Estrutura

```text
assembler/
├── src/main/java/
│   ├── parser/       # InstructionType, Parser
│   ├── code/         # Code (tabelas comp, dest, jump)
│   ├── symboltable/  # SymbolTable (símbolos pré-definidos)
│   └── main/         # Main (duas passagens)
├── src/test/java/    # testes JUnit (Parser, Code, SymbolTable, Main)
├── assembler.bat     # atalho (Windows)
├── assembler.sh      # atalho (Linux/macOS)
└── pom.xml
```

Fluxo de dados: `Main` cria um `Parser` e uma `SymbolTable`. Na
**primeira passagem**, registra os rótulos `(XXX)`. Na **segunda**, resolve
cada `@xxx` e traduz cada C-instruction com o `Code`.

## 🚀 Como compilar e executar

Pré-requisito: JDK 17 ou superior (`javac -version`).
O script compila automaticamente na primeira execução.

**Windows (PowerShell):**

```powershell
.\assembler.bat caminho\Prog.asm
```

**Linux/macOS:**

```bash
chmod +x assembler.sh
./assembler.sh caminho/Prog.asm
```

Gera `caminho/Prog.hack` na mesma pasta do `.asm`. Para recompilar
depois de alterar o código, apague a pasta `bin/`.

Compilação manual (sem os scripts):

```powershell
$fontes = Get-ChildItem src\main -Recurse -Filter *.java | Resolve-Path -Relative
javac -encoding UTF-8 -d bin $fontes
java -cp bin main.Main caminho\Prog.asm
```

### Exemplos de uso

```powershell
.\assembler.bat projects\6\add\Add.asm    # gera Add.hack
.\assembler.bat projects\6\max\Max.asm    # com rótulos e símbolos pré-definidos
.\assembler.bat projects\6\rect\Rect.asm  # com variáveis, SCREEN e DM=
.\assembler.bat projects\6\pong\Pong.asm  # ~27 mil instruções
```

Erros são mostrados em `stderr` e o programa termina com código 1:

```text
Uso: assembler caminho/Prog.asm
Erro de arquivo: ...
Erro de montagem: rótulo duplicado ou já definido: X
```

## 🧪 Testes automatizados

Os testes usam JUnit 5 e cobrem `Parser`, `Code`, `SymbolTable` e as duas
passagens do `Main`. Sem Maven, com o jar standalone do JUnit:

```powershell
mkdir lib
curl.exe -L -o lib\junit-platform-console-standalone-1.12.0.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.12.0/junit-platform-console-standalone-1.12.0.jar
$fontes = Get-ChildItem src -Recurse -Filter *.java | Resolve-Path -Relative
javac -encoding UTF-8 -d bin -cp lib\junit-platform-console-standalone-1.12.0.jar $fontes
java -jar lib\junit-platform-console-standalone-1.12.0.jar execute --class-path bin --scan-class-path
```

Um teste adicional compara `Max`, `Rect` e `Pong` com as versões `L`. Ele
só roda se a variável de ambiente `P6` apontar para a pasta `projects/6`:

```powershell
$env:P6 = "caminho\para\projects\6"
```

Com Maven instalado, `mvn test` também funciona.

## 📊 Resultados dos testes

Os `.hack` das versões **L** (Etapa 1) foram comparados linha a linha com
a saída do Assembler oficial do Nand2Tetris. Os da Etapa 2 foram
comparados com as versões **L** e também com o Assembler oficial.

| Etapa | Programa | Linhas | Comparado com | Resultado |
|---|---|---|---|---|
| 1 | `Add.asm` | 6 | Assembler oficial | ✅ idêntico |
| 1 | `MaxL.asm` | 16 | Assembler oficial | ✅ idêntico |
| 1 | `RectL.asm` | 25 | Assembler oficial | ✅ idêntico |
| 1 | `PongL.asm` | 27483 | Assembler oficial | ✅ idêntico |
| 2 | `Max.asm` | 16 | `MaxL.hack` | ✅ idêntico |
| 2 | `Rect.asm` | 25 | `RectL.hack` e Assembler oficial | ✅ idêntico |
| 2 | `Pong.asm` | 27483 | `PongL.hack` e Assembler oficial | ✅ idêntico |

Execução no CPU Emulator:

| Programa | Teste | Resultado |
|---|---|---|
| `Add` | rodar até o fim | ✅ `RAM[0] = 5` |
| `Max` | `RAM[0]=3`, `RAM[1]=7` | ✅ `RAM[2] = 7` |
| `Max` | `RAM[0]=9`, `RAM[1]=4` | ✅ `RAM[2] = 9` |
| `Rect` | `RAM[0]=16` | ✅ retângulo 16×16 no canto superior esquerdo; `RAM[16]=0` e `RAM[17]=16896` |
| `Pong` | rodar e usar as setas | ✅ jogável (bola, raquete e placar funcionam) |

Testes unitários: 35 testes, 0 falhas.

## 🗂 Decisões de projeto

- `DM` e `ADM` são aceitos como sinônimos de `MD` e `AMD` (usados em
  `Rect.asm` e `Pong.asm`).
- Rótulo duplicado, ou rótulo com nome de símbolo pré-definido, gera erro
  de montagem em vez de um `.hack` incorreto.
- A-instruction acima de 32767 gera erro, pois só há 15 bits de valor.
- O `Code` lança exceção para mnemônico inválido, evitando bits errados
  em silêncio.
- A tag `etapa1` marca o fim da Etapa 1 (programas sem símbolos).

## 🎥 Vídeo de Apresentação

Link: https://drive.google.com/drive/folders/1l_UUosjRdULbHW_WTAIEmX45IsD0fJsz?usp=sharing

