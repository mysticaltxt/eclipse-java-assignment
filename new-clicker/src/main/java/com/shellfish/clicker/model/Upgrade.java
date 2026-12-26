package com.shellfish.clicker.model;

public class Upgrade {

    private int tingkat = 0;

    private final int bonus;


    // Constructor
    Upgrade(int bonus) {

        this.bonus = bonus;
    }


    // Ngitung harga upgrade
    public int harga() {

        return 4 * (tingkat + 1);
    }


    // Hitung kekuatan upgrade
    public int kekuatan() {

        return 1 + tingkat * bonus;
    }


    // Hitung level upgrade
    public int tingkat() {

        return tingkat;
    }


    // Naik level upgrade
    void naik() {

        tingkat++;
    }


    // Ngambil data dari save
    void pulihkan(int nilai) {

        tingkat = nilai;
    }
}