package services;

import java.io.*;
import application.GameState;
import application.Currency;
import application.Upgrades;
import java.nio.file.*;
import java.util.Properties;

public class SaveManager {

    // save file location, save defaults to C:/user
    private static final Path FILE = Path.of(
            System.getProperty("user.home"),
            "Shellbound",
            "save.properties");

    // save game progress
    public static void save() throws IOException {

        Properties data = new Properties();

        // save statistics
        data.setProperty("luck", String.valueOf(GameState.luck));
        data.setProperty("rebirth", String.valueOf(GameState.rebirth_count));
        data.setProperty("perClick", String.valueOf(GameState.shellsPerClick));

        // save currencies and passive income
        for (Currency c : Currency.values()) {

            long balance = GameState.wallet.getOrDefault(c, 0L);
            long income = GameState.income.getOrDefault(c, 0L);

            data.setProperty("wallet." + c.name(), String.valueOf(balance));
            data.setProperty("income." + c.name(), String.valueOf(income));
        }

        // save upgrade levels
        for (Upgrades u : GameState.upgrades) {

            data.setProperty("level." + u.getName(),
                    String.valueOf(u.getLevel()));
        }

        // create save folder
        Files.createDirectories(FILE.getParent());

        // write temporary file
        Path temp = FILE.resolveSibling("save.tmp");

        try (OutputStream output = Files.newOutputStream(temp)) {

            data.store(output, "Shellbound Save Data");
        }

        // replace save before
        Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Game saved successfully.");
    }

    // load game progress
    public static void load() throws IOException {

        // start new game 
        if (Files.notExists(FILE)) {
            return;
        }

        Properties data = new Properties();

        try (InputStream input = Files.newInputStream(FILE)) {

            data.load(input);

            // load statistics
            GameState.luck = Long.parseLong(data.getProperty("luck"));

            GameState.rebirth_count =
                    Long.parseLong(data.getProperty("rebirth"));

            GameState.shellsPerClick =
                    Long.parseLong(data.getProperty("perClick"));

            // load currencies and passive income
            for (Currency c : Currency.values()) {

                long balance = Long.parseLong(
                        data.getProperty("wallet." + c.name()));

                long income = Long.parseLong(
                        data.getProperty("income." + c.name()));

                GameState.wallet.put(c, balance);
                GameState.income.put(c, income);
            }

            // load levels
            for (Upgrades u : GameState.upgrades) {

                long level = Long.parseLong(
                        data.getProperty("level." + u.getName(), "0"));

                u.restoreLevel(level);
            }

            System.out.println("Game loaded successfully.");

        } catch (IllegalArgumentException e) {

            throw new IOException("Invalid save data.", e);
        }
    }
}