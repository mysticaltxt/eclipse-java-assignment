package com.shellfish.clicker.model;

public record Pulau(
        String nama,
        String kapal,
        String bos,
        String langit,
        String laut,
        String aksen,
        String efek) {

    static final Pulau[] DAFTAR = {

        // LEVEL 1
        new Pulau(
                "Castaway Island",
                "Wooden Raft",
                "Giant Crab",
                "#83D9FF",
                "#117F9A",
                "#FFDA76",
                "kilau"
        ),

        // LEVEL 2
        new Pulau(
                "Coral Island",
                "Fishing Boat",
                "Coral Guardian",
                "#FFB6A3",
                "#197D88",
                "#FFAC96",
                "gelembung"
        ),

        // LEVEL 3
        new Pulau(
                "Volcanic Island",
                "Reinforced Ship",
                "Magma Serpent",
                "#AC3943",
                "#451A38",
                "#FF9C52",
                "bara"
        ),

        // LEVEL 4
        new Pulau(
                "Frozen Island",
                "Icebreaker Ship",
                "Ice Dragon",
                "#B1CBEF",
                "#376793",
                "#B7F5FF",
                "salju"
        ),

        // LEVEL 5 - LAST
        new Pulau(
                "Atlantis Island",
                "Royal Ocean Vessel",
                "Ancient Kraken",
                "#3C89BB",
                "#09406D",
                "#70F4CF",
                "cahaya"
        )
    };
}