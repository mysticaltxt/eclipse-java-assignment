package com.shellfish.clicker.view;

import javafx.scene.canvas.*;
import javafx.scene.paint.*;

public class Kepulangan {

    // Waktu awal animasi
    private long awal;

    // Durasi (detik)
    private static final double DURASI = 6.0;


    // Mulai animasi
    public void mulai() {

        awal = System.nanoTime();
    }


    // Lama waktu
    private double detik() {

        return (System.nanoTime() - awal)
                / 1_000_000_000.0;
    }


    // Check kapal sudah sampai
    public boolean sampai() {

        return detik() >= DURASI;
    }


    // Cerita 
    public String cerita() {

        if (detik() < 3) {

            return "Your ship leaves Atlantis behind. "
                    + "The island fades into the distance.";
        }

        if (!sampai()) {

            return "The city lights appear on the horizon. "
                    + "Your ship approaches the harbor.";
        }

        return "Five islands conquered. "
                + "You have finally returned home!";
    }


    // Menggambar animasis
    public void gambar(Canvas layar) {

        GraphicsContext g =
                layar.getGraphicsContext2D();

        double t = detik();

        double p = Math.min(1, t / DURASI);

        // Biar smooth
        p = p * p * (3 - 2 * p);


        // LANGIT SENJA

        g.setFill(new LinearGradient(

                0, 0,

                0, 220,

                false,

                CycleMethod.NO_CYCLE,

                new Stop(0, Color.web("#302c67")),

                new Stop(0.55, Color.web("#ed7d88")),

                new Stop(1, Color.web("#ffd592"))
        ));

        g.fillRect(0, 0, 660, 220);


        // MATAHARI

        double x = 360 - 200 * p;

        g.setFill(Color.web("#ffe6a8"));

        g.fillOval(
                x - 41,
                114 + 24 * p,
                82,
                82
        );


        // LAUT

        g.setFill(new LinearGradient(

                0, 220,

                0, 370,

                false,

                CycleMethod.NO_CYCLE,

                new Stop(0, Color.web("#905586")),

                new Stop(1, Color.web("#102745"))
        ));

        g.fillRect(0, 220, 660, 150);


        // Matahari
        g.setFill(Color.web("#ffc485", 0.58));

        for (int i = 0; i < 23; i++) {

            double lebar = 86 - i * 3;

            double geser =
                    Math.sin(t * 3 + i * 7) * 14;

            g.fillRect(
                    x - lebar / 2 + geser,
                    221 + 6 * i,
                    lebar,
                    3
            );
        }


        // Ombak 
        g.setFill(Color.web("#ffefdf", 0.35));

        for (int i = 0; i < 50; i++) {

            g.fillRect(
                    (i * 97 + 20 * t) % 660,
                    225 + i * 43 % 143,
                    17,
                    2
            );
        }


        // PULAU YANG DITINGGALKAN

        g.save();

        g.translate(-245 * p, 0);

        g.setFill(Color.web("#26345a"));

        g.fillPolygon(
                new double[]{0, 53, 114, 180, 0},
                new double[]{132, 96, 191, 220, 220},
                5
        );


        // Pasir
        g.setFill(Color.web("#ffcd88"));

        g.fillOval(-85, 208, 265, 31);


        // Pohon kelapa
        g.setStroke(Color.web("#142843"));

        g.setLineWidth(7);

        g.strokeLine(110, 218, 133, 132);

        for (int i = -2; i <= 2; i++) {

            g.strokeLine(
                    133,
                    132,
                    133 + i * 19,
                    105 + i * i * 11
            );
        }

        g.restore();


        // KOTA DAN KAPAL

        kota(g, 685 - 385 * p);

        kapal(
                g,
                192 + 275 * p,
                289 + 3 * Math.sin(t * 3)
        );


        // KEMBANG API

        if (t >= DURASI) {

            pesta(
                    g,
                    370,
                    70,
                    t - DURASI,
                    Color.GOLD
            );

            pesta(
                    g,
                    558,
                    54,
                    t - DURASI - 0.7,
                    Color.AQUAMARINE
            );
        }
    }


    // Geedung kota
    private void kota(GraphicsContext g, double kiri) {

        for (int i = 0; i < 12; i++) {

            double x = kiri + 32 * i;

            int h = 46 + (i * 37) % 96;

            if (i % 2 == 0) {

                g.setFill(Color.web("#293363"));

            } else {

                g.setFill(Color.web("#182745"));
            }


            // Gedung
            g.fillRect(x, 220 - h, 33, h);

            // Atap gedung
            g.fillRect(x + 10, 211 - h, 12, 10);


            // Lampu jendela
            g.setFill(Color.web("#ffda8d"));

            for (int y = 230 - h; y < 215; y += 13) {

                g.fillRect(x + 6, y, 5, 6);

                g.fillRect(x + 20, y, 5, 6);
            }
        }


        // Dermaga
        g.setFill(Color.web("#101d39"));

        g.fillRect(kiri + 225, 274, 160, 12);

        for (int i = 0; i < 4; i++) {

            g.fillRect(
                    kiri + 233 + i * 38,
                    261,
                    9,
                    55
            );
        }
    }


    // Menggambar kapal pemain
    private void kapal(
            GraphicsContext g,
            double x,
            double y) {

        g.save();

        g.translate(x, y);


        // Tiang kapal
        g.setFill(Color.web("#162345"));

        g.fillRect(-3, -92, 5, 92);


        // Badan kapal
        g.fillPolygon(
                new double[]{-55, 55, 35, -40},
                new double[]{0, 0, 22, 22},
                4
        );


        // Layar kiri
        g.setFill(Color.web("#fff3cb"));

        g.fillPolygon(
                new double[]{-8, -8, -48},
                new double[]{-80, -6, -6},
                3
        );


        // Layar kanan
        g.setFill(Color.web("#ffc16f"));

        g.fillPolygon(
                new double[]{6, 6, 46},
                new double[]{-66, -6, -6},
                3
        );


        // Dek kapal
        g.fillRect(-48, 4, 94, 4);


        // Bendera
        g.setFill(Color.TOMATO);

        g.fillPolygon(
                new double[]{0, 27, 0},
                new double[]{-92, -85, -78},
                3
        );

        g.restore();
    }


    // Animasi kembang api
    private void pesta(
            GraphicsContext g,
            double x,
            double y,
            double t,
            Color warna) {

        if (t < 0) {
            return;
        }

        double r = t % 1.8;

        g.setFill(warna);

        g.setGlobalAlpha(
                Math.max(0, 1 - r)
        );

        for (int i = 0; i < 24; i++) {

            double a = i * Math.PI / 12;

            g.fillOval(

                    x + Math.cos(a) * r * 65,

                    y + Math.sin(a) * r * 65
                            + r * r * 24,

                    5,

                    5
            );
        }

        g.setGlobalAlpha(1);
    }
}