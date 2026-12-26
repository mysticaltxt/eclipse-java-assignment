package com.shellfish.clicker.view;

import com.shellfish.clicker.model.GameState;
import com.shellfish.clicker.model.Pulau;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Pemandangan extends Canvas {

    private int waktu = 0;

    public Pemandangan() {

        super(660, 150);
    }


    public void gambar(GameState game) {

        Pulau p = game.pulau();

        GraphicsContext g = getGraphicsContext2D();

        waktu = (waktu + 1) % 66000;


        // GAMBAR LANGIT

        g.setFill(Color.web(p.langit()));

        g.fillRect(0, 0, 660, 150);


        // GAMBAR MATAHARI

        g.setFill(Color.web(p.aksen()));

        g.fillOval(494, 15, 58, 58);


        // GAMBAR PEGUNUNGAN

        Color laut = Color.web(p.laut());

        g.setFill(laut.darker());

        g.fillPolygon(

                new double[]{0, 78, 130, 188, 265, 0},

                new double[]{75, 34, 78, 55, 96, 96},

                6
        );

        g.fillPolygon(

                new double[]{555, 623, 660, 660},

                new double[]{96, 57, 76, 96},

                4
        );


        // GAMBAR LAUT

        g.setFill(laut);

        g.fillRect(0, 95, 660, 55);


        // ANIMASI GELOMBANG AIR

        g.setFill(Color.rgb(255, 255, 255, 0.35));

        for (int i = 0; i < 32; i++) {

            int x = (i * 97 + waktu) % 660;

            int y = 99 + i * 17 % 50;

            g.fillRect(x, y, 20, 2);
        }


        // ANIMASI TIAP PULAU

        g.setFill(Color.web(p.aksen()));

        g.setStroke(Color.WHITE);

        for (int i = 0; i < 28; i++) {

            int x = (i * 113 + waktu) % 660;

            int y = (i * 37 + waktu) % 150;

            switch (p.efek()) {

                case "kilau" ->

                    g.fillRect(
                            x,
                            98 + y % 50,
                            9,
                            2
                    );

                case "gelembung" ->

                    g.strokeOval(
                            x,
                            150 - y,
                            7,
                            7
                    );

                case "bara" ->

                    g.fillOval(
                            x % 218,
                            95 - y,
                            4,
                            5
                    );

                case "salju" ->

                    g.fillOval(
                            x,
                            y,
                            5,
                            5
                    );

                case "cahaya" ->

                    g.fillOval(
                            x,
                            150 - y,
                            3,
                            14
                    );

                case "kabut" ->

                    g.fillOval(
                            x,
                            65 + y % 22,
                            45,
                            3
                    );

                case "kristal" ->

                    g.strokeRect(
                            x,
                            150 - y,
                            5,
                            5
                    );

                case "hujan" ->

                    g.strokeLine(
                            660 - x,
                            y,
                            655 - x,
                            y + 12
                    );

                case "bintang" ->

                    g.fillOval(
                            x,
                            y % 85,
                            3,
                            3
                    );

                case "emas" ->

                    g.fillRect(
                            x,
                            y,
                            5,
                            8
                    );
            }
        }


        // KAPAL MUNCUL HABIS DIBANGUN

        if (game.kapalSiap()) {

            double y = 110
                    + 3 * Math.sin(waktu / 7.0);

            g.setFill(Color.WHITE);

            g.fillPolygon(

                    new double[]{300, 331, 331},

                    new double[]{
                            y - 5,
                            y - 43,
                            y - 5
                    },

                    3
            );

            g.setFill(Color.web(p.aksen()));

            g.fillPolygon(

                    new double[]{288, 370, 356, 302},

                    new double[]{
                            y,
                            y,
                            y + 14,
                            y + 14
                    },

                    4
            );
        }
    }
}