package com.shellfish.clicker.view;

import javafx.scene.canvas.*;
import javafx.scene.paint.*;
import javafx.scene.shape.ArcType;

public class Pembuka {

    // Waktu awal animasi
    private long awal;


    // Menghitung waktu animasi
    public double detik() {

        if (awal == 0) {

            awal = System.nanoTime();
        }

        return (System.nanoTime() - awal)
                / 1_000_000_000.0;
    }


    // OPENING 

    public String cerita(double t) {

        if (t < 4) {

            return "You wake up stranded on an island.";
        }

        if (t < 8) {

            return "You meet the villagers. "
                    + "They use shellfish as currency.";
        }

        return "Collect enough shellfish to trade "
                + "for a boat and leave the island.";
    }


    // Gerakan jadi smooth
    private double gerak(double x) {

        x = Math.max(0, Math.min(1, x));

        return x * x * (3 - 2 * x);
    }


    // GAMBAR 

    public void gambar(Canvas kanvas, double t) {

        GraphicsContext g =
                kanvas.getGraphicsContext2D();


        // Langit pagi
        g.setFill(new LinearGradient(

                0, 0,

                0, 180,

                false,

                CycleMethod.NO_CYCLE,

                new Stop(0, Color.web("#5779bd")),

                new Stop(1, Color.web("#ffce97"))
        ));

        g.fillRect(0, 0, 660, 180);


        // Matahari terbit
        g.setFill(Color.web("#fff1ad"));

        g.fillOval(

                415,

                132 - 69 * gerak(t / 4),

                76,

                76
        );


        // Gunung 
        g.setFill(Color.web("#14688a"));

        g.fillPolygon(

                new double[]{
                    487, 552, 579, 620, 660, 660
                },

                new double[]{
                    180, 129, 150, 115, 133, 180
                },

                6
        );


        // Laut
        g.setFill(Color.web("#169fa8"));

        g.fillRect(0, 180, 660, 160);


        // Pantulan matahari
        g.setFill(Color.web("#ffedb7", 0.75));

        for (int i = 0; i < 18; i++) {

            g.fillRect(

                    411 + 12 * Math.sin(t * 3 + i) + i,

                    183 + i * 6,

                    82 - 3 * i,

                    3
            );
        }


        // Ombak
        for (int i = 0; i < 45; i++) {

            g.fillRect(

                    (i * 93 + t * 22) % 660,

                    186 + i * 37 % 152,

                    16,

                    2
            );
        }


        // Air 
        g.setFill(Color.web("#9ae8ce"));

        g.fillOval(

                -260,

                207 + 4 * Math.sin(t * 2),

                755,

                266
        );


        // Pasir
        g.setFill(Color.web("#ffda92"));

        g.fillOval(-260, 217, 740, 270);


        // Desa muncul 
        desa(

                g,

                -340 * (1 - gerak((t - 2.5) / 2)),

                t
        );


        // Kerang 
        if (t >= 4) {

            kerang(

                    g,

                    360,

                    197 + 6 * Math.sin(t * 3)
            );
        }


        // Kapal datang
        perahu(

                g,

                750 - 204 * gerak((t - 7.5) / 3),

                262 + 4 * Math.sin(t * 3)
        );


        // Mata player
        double tutup =
                170 * (1 - gerak(t / 1.6));

        g.setFill(Color.web("#081729"));

        g.fillRect(0, 0, 660, tutup);

        g.fillRect(
                0,
                340 - tutup,
                660,
                tutup
        );
    }


    // RUMAH VILLAGER

    private void desa(
            GraphicsContext g,
            double x,
            double t) {

        g.save();

        g.translate(x, 0);


        // Dinding 
        g.setFill(Color.web("#ad5737"));

        g.fillRect(47, 157, 146, 110);


        // Pintu
        g.setFill(Color.web("#673649"));

        g.fillRect(99, 185, 42, 82);


        // Atap
        g.fillPolygon(

                new double[]{16, 120, 224},

                new double[]{171, 77, 171},

                3
        );

        g.setFill(Color.web("#e9914c"));

        g.fillPolygon(

                new double[]{15, 120, 225},

                new double[]{158, 72, 158},

                3
        );


        // Jendela
        g.setFill(Color.web("#ffe4a2"));

        g.fillRect(59, 192, 26, 27);

        g.fillRect(155, 192, 26, 27);


        // Kaki dan tangan villager
        g.setLineWidth(10);

        g.setStroke(Color.web("#874731"));

        g.strokeLine(253, 257, 253, 283);

        g.strokeLine(277, 257, 277, 283);

        g.strokeLine(245, 222, 223, 245);

        g.strokeLine(285, 222, 304, 212);


        // Lambai
        g.strokeLine(

                304,

                212,

                309 + 10 * Math.sin(t * 6),

                179
        );


        // Baju
        g.setFill(Color.web("#195875"));

        g.fillRoundRect(
                240, 209, 50, 56, 15, 15
        );


        // Kepala
        g.setFill(Color.web("#c77a4b"));

        g.fillOval(236, 157, 58, 58);


        // Mata
        g.setFill(Color.web("#472b30"));

        g.fillOval(251, 182, 5, 7);

        g.fillOval(274, 182, 5, 7);


        // Senyum
        g.setStroke(Color.web("#703633"));

        g.setLineWidth(2);

        g.strokeArc(

                256, 189,

                18, 13,

                195, 150,

                ArcType.OPEN
        );


        // Topi
        g.setFill(Color.web("#ffbd55"));

        g.fillOval(239, 139, 52, 38);

        g.fillOval(218, 159, 94, 14);

        g.restore();
    }


    // GAMBAR KERANG

    private void kerang(
            GraphicsContext g,
            double x,
            double y) {

        g.save();

        g.translate(x, y);

        g.setStroke(Color.web("#bf6b24"));

        g.setLineWidth(2);


        for (int i = -3; i <= 3; i++) {

            g.save();

            g.rotate(i * 17);

            g.setFill(Color.web("#ffdb61"));

            g.fillOval(-7, -33, 14, 36);

            g.strokeOval(-7, -33, 14, 36);

            g.restore();
        }


        g.setFill(Color.web("#fff0a5"));

        g.fillOval(-9, -6, 18, 12);

        g.restore();
    }


    // KAPAL

    private void perahu(
            GraphicsContext g,
            double x,
            double y) {

        g.save();

        g.translate(x, y);


        // Tiang
        g.setFill(Color.web("#593b42"));

        g.fillRect(-4, -107, 6, 107);


        // Badan kapal
        g.fillPolygon(

                new double[]{-76, 76, 52, -51},

                new double[]{0, 0, 25, 25},

                4
        );


        // Layar kiri
        g.setFill(Color.web("#fff4cc"));

        g.fillPolygon(

                new double[]{-10, -10, -63},

                new double[]{-98, -8, -8},

                3
        );


        // Layar kanan
        g.setFill(Color.web("#ff905b"));

        g.fillPolygon(

                new double[]{7, 7, 62},

                new double[]{-80, -8, -8},

                3
        );

        g.fillRect(-62, 4, 124, 4);

        g.restore();
    }
}