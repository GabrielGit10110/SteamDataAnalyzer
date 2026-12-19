package view;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import controller.SteamController;
import model.Game;

public class Principal {

    private static final Scanner sc = new Scanner(System.in);
    private static SteamController ctrl;
    private static final String OUT_PATH = "data/output/";
    private static final String OUT_EXT  = ".csv";

    public static void main(String[] args) {
        String path = "data/";
        String file = "games";
        String extension = ".csv";
        ctrl = new SteamController(path, file, extension);

        int option;
        do {
            printMenu();
            option = readInt("Escolha uma opção: ");

            try {
                switch (option) {
                    case 1 -> handleByYearMonthAndMean();
                    case 2 -> handleByYearMonth();
                    case 3 -> handleByMean();
                    case 4 -> handleByYear();
                    case 5 -> handleByMonth();
                    case 6 -> handleByName();
                    case 7 -> handleTopN();
                    case 0 -> System.out.println("Encerrando...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (IOException e) {
                System.err.println("Erro de I/O: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.err.println("Valor numérico inválido: " + e.getMessage());
            }

        } while (option != 0);

        sc.close();
    }

    // ---------------- MENU ----------------

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("        STEAM ANALYTICS - MENU");
        System.out.println("==========================================");
        System.out.println("1 - Filtrar por ano + mês + média mínima");
        System.out.println("2 - Filtrar por ano + mês");
        System.out.println("3 - Filtrar por média mínima");
        System.out.println("4 - Filtrar por ano");
        System.out.println("5 - Filtrar por mês");
        System.out.println("6 - Buscar por nome (substring)");
        System.out.println("7 - Top N jogos por média");
        System.out.println("0 - Sair");
        System.out.println("==========================================");
    }

    // ---------------- HANDLERS ----------------

    private static void handleByYearMonthAndMean() throws IOException {
        String year  = readString("Ano (ex: 2017): ");
        String month = readString("Mês (ex: January): ");
        double mean  = readDouble("Média mínima (ex: 7000.0): ");

        List<Game> result = ctrl.filterByYearMonthAndMean(year, month, mean);
        output(result, "filtro_" + year + "_" + month);
    }

    private static void handleByYearMonth() throws IOException {
        String year  = readString("Ano (ex: 2017): ");
        String month = readString("Mês (ex: January): ");

        List<Game> result = ctrl.filterByYearMonth(year, month);
        output(result, "filtro_" + year + "_" + month);
    }

    private static void handleByMean() throws IOException {
        double mean = readDouble("Média mínima: ");
        List<Game> result = ctrl.filterByMean(mean);
        output(result, "filtro_media_" + mean);
    }

    private static void handleByYear() throws IOException {
        String year = readString("Ano: ");
        List<Game> result = ctrl.filterByYear(year);
        output(result, "filtro_ano_" + year);
    }

    private static void handleByMonth() throws IOException {
        String month = readString("Mês: ");
        List<Game> result = ctrl.filterByMonth(month);
        output(result, "filtro_mes_" + month);
    }

    private static void handleByName() throws IOException {
        String term = readString("Termo de busca: ");
        List<Game> result = ctrl.filterByNameContains(term);
        output(result, "filtro_nome_" + term.replaceAll("\\s+", "_"));
    }

    private static void handleTopN() throws IOException {
        int n = readInt("Quantos jogos (N): ");
        List<Game> result = ctrl.topNByMean(n);
        output(result, "top_" + n);
    }

    // ---------------- SAÍDA (decisão fica na view) ----------------

    /**
     * Imprime o resultado e pergunta se o usuário deseja salvar em CSV.
     * O nome do arquivo é sugerido a partir do filtro aplicado.
     */
    private static void output(List<Game> result, String suggestedName) throws IOException {
        if (result == null || result.isEmpty()) {
            System.out.println("Nenhum jogo encontrado com esses critérios.");
            return;
        }

        // 1) Sempre imprime
        ctrl.printGames(result);

        // 2) Pergunta se quer salvar
        String resp = readString("Deseja salvar em CSV? (s/n): ");
        if (resp.equalsIgnoreCase("s")) {
            String fileName = readString("Nome do arquivo (Enter para '" + suggestedName + "'): ");
            if (fileName.isBlank()) fileName = suggestedName;
            ctrl.saveGames(result, OUT_PATH, fileName, OUT_EXT);
        }
    }

    // ---------------- HELPERS ----------------

    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readString(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readString(prompt).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido (ex: 7000.0).");
            }
        }
    }
}
