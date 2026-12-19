# Steam Data Analyzer - Processador de Dados de Jogos

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://java.com)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Sistema Java para análise e processamento de dados da plataforma Steam, permitindo filtragem por período, média de jogadores e busca por nome, com menu interativo em console e geração de relatórios CSV.

## Descrição

Aplicação que processa o dataset `games.csv` (83k+ registros do SteamCharts) para filtrar jogos por ano, mês, média de jogadores ativos e nome, com opções de exibição em console e geração de arquivos CSV. A arquitetura segue o padrão **MVC** (Model-View-Controller), mantendo a lógica de decisão (imprimir vs. salvar) na **View**.

## Arquitetura do Sistema

```
Steam Data Analyzer
├── View        (Principal)          → menu interativo e decisões de saída
├── Controller  (SteamController)    → filtros e persistência
│               (FilesController)    → operações genéricas de arquivo
└── Model       (Game)               → representação de um registro
```

## Estrutura do Projeto

```
.
├── bin/                              # classes compiladas
├── data/
│   ├── games.csv                     # dataset de entrada
│   └── output/                       # arquivos CSV gerados
├── src/
│   ├── controller/
│   │   ├── IFilesController.java     # interface de operações de arquivo
│   │   ├── FilesController.java      # implementação (ler/criar/abrir)
│   │   └── SteamController.java      # lógica de filtragem e saída
│   ├── model/
│   │   └── Game.java                 # modelo de um jogo
│   └── view/
│       └── Principal.java            # menu interativo
├── README.md
└── LICENSE
```

## Funcionalidades

### **Filtros disponíveis**
- Por **ano + mês + média mínima**
- Por **ano + mês**
- Por **média mínima** (qualquer período)
- Por **ano**
- Por **mês**
- Por **nome** (substring, case-insensitive)
- **Top N** jogos por média (ordenado decrescente)

### **Saída**
- **Console**: tabela alinhada com nome, período e média
- **CSV**: arquivo com separador `;`, cabeçalho e dados filtrados
- A View pergunta ao usuário se deseja salvar após cada filtro

### **Operações de arquivo (`FilesController`)**
- Listar diretório (`readDir`)
- Criar arquivo com conteúdo digitado via `JOptionPane` (`createFile`)
- Ler arquivo (`readFile`)
- Abrir arquivo no sistema operacional (`openFile`)

### **Processamento eficiente**
- Dataset carregado uma única vez em memória (`loadGames`)
- Filtros implementados com `Stream` + `Predicate`
- Leitura bufferizada (`BufferedReader`) e `try-with-resources`

## Implementação

### **Model — `Game`**
```java
public class Game {
    private String name;
    private String year;
    private String month;
    private double avgPlayers;
    // getters + toString formatado
}
```

### **Controller — `SteamController`**
```java
public class SteamController {
    // Carregamento
    public List<Game> loadGames() throws IOException;

    // Filtros (retornam List<Game>)
    public List<Game> filterByYearMonthAndMean(String year, String month, double mean) throws IOException;
    public List<Game> filterByYearMonth(String year, String month) throws IOException;
    public List<Game> filterByMean(double mean) throws IOException;
    public List<Game> filterByYear(String year) throws IOException;
    public List<Game> filterByMonth(String month) throws IOException;
    public List<Game> filterByNameContains(String term) throws IOException;
    public List<Game> topNByMean(int n) throws IOException;
    public List<Game> filter(Predicate<Game> predicate) throws IOException;

    // Saída
    public void printGames(List<Game> games);
    public void saveGames(List<Game> games, String outPath, String outName, String outExt) throws IOException;
}
```

### **Controller — `FilesController`**
```java
public class FilesController implements IFilesController {
    public void readDir(String path) throws IOException;
    public void createFile(String path, String name, String extension) throws IOException;
    public void readFile(String path, String name, String extension) throws IOException;
    public void openFile(String path, String name, String extension) throws IOException;
}
```

## Como Executar

### **Compilação**
```bash
javac -d bin src/model/*.java src/controller/*.java src/view/*.java
```

### **Execução**
```bash
java -cp bin view.Principal
```

## Dataset

O projeto **não inclui** o arquivo `games.csv` completo (83k+ registros) por questões de tamanho. O repositório traz apenas um arquivo de exemplo (`games.csv.example`) com uma linha para ilustrar o formato esperado.

### Como obter o dataset

1. Baixe o arquivo `games.csv` da fonte oficial:
   - **TidyTuesday 2021-03-16**: https://github.com/rfordatascience/tidytuesday/tree/master/data/2021/2021-03-16
   - Link direto: `https://raw.githubusercontent.com/rfordatascience/tidytuesday/master/data/2021/2021-03-16/games.csv`

2. Renomeie/coloque o arquivo baixado em `data/` com o nome **`games.csv`**:

```
data/
├── games.csv          ← arquivo baixado (obrigatório)
├── games.csv.example  ← exemplo do formato (opcional)
└── output/            ← arquivos gerados pelo programa
```

3. O arquivo deve seguir o formato:

```
gamename,year,month,avg,gain,peak,avg_peak_perc
Counter-Strike: Global Offensive,2021,February,741013.24,-2196.42,1123485,65.9567%
```

> **Dica:** se quiser testar rapidamente sem baixar o dataset completo, copie `games.csv.example` para `games.csv`:
> ```bash
> cp data/games.csv.example data/games.csv
> ```
> O programa funcionará, mas com apenas 1 registro.
```

## Exemplo de Uso

### **Menu interativo**
```
==========================================
        STEAM ANALYTICS - MENU
==========================================
1 - Filtrar por ano + mês + média mínima
2 - Filtrar por ano + mês
3 - Filtrar por média mínima
4 - Filtrar por ano
5 - Filtrar por mês
6 - Buscar por nome (substring)
7 - Top N jogos por média
0 - Sair
==========================================
Escolha uma opção: 1
Ano (ex: 2017): 2017
Mês (ex: January): January
Média mínima (ex: 7000.0): 7000
```

### **Saída no console**
```
=========================================================================
NOME_JOGO                                          PERIODO    MEDIA
=========================================================================
Counter-Strike: Global Offensive                   January/2017  85,642.85
Dota 2                                             January/2017  73,421.92
PUBG: BATTLEGROUNDS                                January/2017  15,234.67
Total: 3 jogo(s)
=========================================================================
Deseja salvar em CSV? (s/n): s
Nome do arquivo (Enter para 'filtro_2017_January'):
Arquivo salvo em: data/output/filtro_2017_January.csv (3 registros)
```

### **CSV gerado**
```csv
NOME DO JOGO;ANO;MES;MEDIA DE JOGADORES ATIVOS
Counter-Strike: Global Offensive;2017;January;85642.85
Dota 2;2017;January;73421.92
PUBG: BATTLEGROUNDS;2017;January;15234.67
```

## Casos de Uso

### **Análise de popularidade**
```java
List<Game> result = ctrl.filterByYearMonthAndMean("2017", "January", 7000.0);
```

### **Exportação de dados**
```java
ctrl.saveGames(result, "data/output/", "relatorio_2017_01", ".csv");
```

### **Business Intelligence**
- Identificação de tendências sazonais
- Análise de performance de jogos
- Ranking Top N por média de jogadores
- Geração de relatórios para publishers

## Tecnologias Utilizadas

- **Java SE 17** (Streams, lambdas, `Predicate`, `try-with-resources`)
- **Manipulação de arquivos CSV** (`BufferedReader`, `PrintWriter`)
- **Swing** (`JOptionPane` no `FilesController`)
- **AWT Desktop** (abrir arquivos no SO)
- **Arquitetura MVC**

## Fluxo de Processamento

1. **Menu** → usuário escolhe filtro
2. **Controller** → carrega `games.csv` e aplica `Predicate`
3. **View** → exibe resultado e pergunta se deseja salvar
4. **Controller** → grava CSV em `data/output/`
5. **Validação** → diretórios e arquivos

## Autor

**Gabriel** - [GabrielGit10110](https://github.com/GabrielGit10110)

```
