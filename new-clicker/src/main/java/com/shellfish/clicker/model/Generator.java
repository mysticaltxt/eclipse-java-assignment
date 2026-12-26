package com.shellfish.clicker.model;

public class Generator {

    private int detik = 0;


    // Waktu saat ini
    public int detik() {

        return detik;
    }


    // Sisa waktu event
    public int sisa() {

        return 10 - detik % 10;
    }


    // Nambah waktu permainan
    void maju() {

        detik = (detik + 1) % 60;
    }


    // save
    void pulihkan(int nilai) {

        detik = nilai;
    }


    // Kapan bonus event
    public String bonus() {

        if (detik < 10) {
            return "Ruby";
        }

        if (detik < 20) {
            return "Jeda";
        }

        if (detik < 30) {
            return "Emerald";
        }

        if (detik < 40) {
            return "Jeda";
        }

        if (detik < 50) {
            return "Diamond";
        }

        return "Jeda";
    }
}