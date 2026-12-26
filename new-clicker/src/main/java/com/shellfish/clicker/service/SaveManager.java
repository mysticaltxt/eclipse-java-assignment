package com.shellfish.clicker.service;

import com.shellfish.clicker.model.GameState;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.Properties;

public class SaveManager {

    private final Path file =
            Path.of("shellfish-latihan.properties");
    
    public boolean baru() {

        return Files.notExists(file);
    }


    // SAVE GAME

    public void simpan(GameState g) throws IOException {

        Properties p = new Properties();

        p.setProperty("level", "" + g.level());

        p.setProperty("shells", "" + g.shells());

        p.setProperty("ruby", "" + g.ruby());

        p.setProperty("emerald", "" + g.emerald());

        p.setProperty("diamond", "" + g.diamond());

        p.setProperty(
                "jaring",
                "" + g.jaring.tingkat()
        );

        p.setProperty(
                "tombak",
                "" + g.tombak.tingkat()
        );

        p.setProperty(
                "detik",
                "" + g.event.detik()
        );

        p.setProperty("hp", "" + g.hpBos());

        p.setProperty("diskon", "" + g.diskon());

        p.setProperty("kapal", "" + g.kapalSiap());

        p.setProperty("tamat", "" + g.tamat());
        
        p.setProperty("autoLevel", "" + g.autoLevel());
        
        p.setProperty("emas", "" + g.emas());

        p.setProperty("luck", "" + g.luck());

        p.setProperty("power", "" + g.power());

        p.setProperty("rebirth", "" + g.rebirth());


        // Data sementara

        Path temp = file.resolveSibling(
                "shellfish-latihan.tmp"
        );

        try (var out = Files.newOutputStream(temp)) {

            p.store(out, "Shellfish Clicker");
        }


        // Save setelah penulisan 

        Files.move(
                temp,
                file,
                StandardCopyOption.REPLACE_EXISTING
        );
    }


    // LOAD GAME
    public GameState muat() throws IOException {

        Properties p = new Properties();

        try (var in = Files.newInputStream(file)) {

            p.load(in);
        }

        int level = angka(p, "level");

        int hp = angka(p, "hp");

        boolean diskon = status(p, "diskon");

        boolean kapal = status(p, "kapal");

        boolean tamat = status(p, "tamat");

        // Save lama 
        int auto = Integer.parseInt(
                p.getProperty("autoLevel", "0")
        );


        // Auto level lama
        if (!p.containsKey("autoLevel")
                && level >= 6
                && level <= 10) {

            level = 5;

            hp = 0;

            kapal = true;

            diskon = false;

            tamat = true;
        }


        // Load data 
        GameState g = GameState.pulihkan(

                level,

                angka(p, "shells"),

                angka(p, "ruby"),

                angka(p, "emerald"),

                angka(p, "diamond"),

                angka(p, "jaring"),

                angka(p, "tombak"),

                angka(p, "detik"),

                hp,

                diskon,

                kapal,

                tamat
        );


        // Load Auto Collect
        g.pulihkanAuto(auto);


     // Load Golden Shell Rebirth
     g.pulihkanBonus(

             Integer.parseInt(
                     p.getProperty("emas", "0")
             ),

             Integer.parseInt(
                     p.getProperty("luck", "0")
             ),

             Integer.parseInt(
                     p.getProperty("power", "0")
             ),

             Integer.parseInt(
                     p.getProperty("rebirth", "0")
             )
     );


     return g;
    }


    // BACA ANGKA

    private int angka(Properties p, String key) {

        return Integer.parseInt(
                p.getProperty(key)
        );
    }


    // BACA BOOLEAN

    private boolean status(Properties p, String key) {

        String nilai = p.getProperty(key);

        if ("true".equals(nilai)) {
            return true;
        }

        if ("false".equals(nilai)) {
            return false;
        }

        throw new IllegalArgumentException(key);
    }
}