package controller;

import java.io.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import model.Game;

public class SteamController {

    private String path;
    private String name;
    private String extension;

    public SteamController() {}

    public SteamController(String path, String name, String extension) {
        this.path = path;
        this.name = name;
        this.extension = extension;
    }

    /** Lê o CSV inteiro e devolve a lista de jogos. */
    public List<Game> loadGames() throws IOException {
        File file = new File(path, name + extension);
        if (!file.exists() || !file.isFile())
            throw new IOException("Invalid file: " + name);

        List<Game> games = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file)))) {

            String line = br.readLine(); // cabeçalho
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] g = line.split(",");
                if (g.length < 4) continue;
                try {
                    games.add(new Game(g[0], g[1], g[2], Double.parseDouble(g[3])));
                } catch (NumberFormatException ignored) { }
            }
        }
        return games;
    }

    /** Filtro por ano e mês exatos. */
    public List<Game> filterByYearMonth(String year, String month) throws IOException {
        return filter(g -> g.getYear().equals(year) && g.getMonth().equals(month));
    }

    /** Filtro por ano e mês com média mínima. */
    public List<Game> filterByYearMonthAndMean(String year, String month, double mean) throws IOException {
        return filter(g -> g.getYear().equals(year)
                       && g.getMonth().equals(month)
                       && g.getAvgPlayers() >= mean);
    }

    /** Filtro por média mínima (qualquer período). */
    public List<Game> filterByMean(double mean) throws IOException {
        return filter(g -> g.getAvgPlayers() >= mean);
    }

    /** Filtro por ano (todos os meses). */
    public List<Game> filterByYear(String year) throws IOException {
        return filter(g -> g.getYear().equals(year));
    }

    /** Filtro por mês (todos os anos). */
    public List<Game> filterByMonth(String month) throws IOException {
        return filter(g -> g.getMonth().equals(month));
    }

    /** Busca por substring no nome do jogo (case-insensitive). */
    public List<Game> filterByNameContains(String term) throws IOException {
        String t = term.toLowerCase();
        return filter(g -> g.getName().toLowerCase().contains(t));
    }

    /** Top N jogos por média (descendente). */
    public List<Game> topNByMean(int n) throws IOException {
        return loadGames().stream()
                .sorted(Comparator.comparingDouble(Game::getAvgPlayers).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    /** Filtro genérico — permite combinar critérios livremente. */
    public List<Game> filter(Predicate<Game> predicate) throws IOException {
        return loadGames().stream().filter(predicate).collect(Collectors.toList());
    }

    public void printGames(List<Game> games) {
        System.out.println("=========================================================================");
        System.out.printf("%-50s %-10s %s%n", "NOME_JOGO", "PERIODO", "MEDIA");
        System.out.println("=========================================================================");
        if (games.isEmpty()) {
            System.out.println("(nenhum resultado)");
        } else {
            for (Game g : games) System.out.println(g);
        }
        System.out.println("Total: " + games.size() + " jogo(s)");
        System.out.println("=========================================================================");
    }

    /**
     * Salva a lista filtrada em CSV (separador ';').
     */
    public void saveGames(List<Game> games, String outPath, String outName, String outExt)
            throws IOException {
        File dir = new File(outPath);
        if (!dir.exists() || !dir.isDirectory())
            throw new IOException("Invalid directory: " + outPath);

        File file = new File(outPath, outName + outExt);
        boolean append = file.exists() && file.isFile();

        try (PrintWriter pw = new PrintWriter(new FileWriter(file, append))) {
            if (!append) {
                pw.println("NOME DO JOGO;ANO;MES;MEDIA DE JOGADORES ATIVOS");
            }
            for (Game g : games) {
                pw.println(g.getName() + ";" + g.getYear() + ";"
                         + g.getMonth() + ";" + g.getAvgPlayers());
            }
        }
        System.out.println("\nArquivo salvo em: " + file.getAbsolutePath()
                         + " (" + games.size() + " registros)");
    }
}
