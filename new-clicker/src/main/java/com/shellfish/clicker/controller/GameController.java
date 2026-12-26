package com.shellfish.clicker.controller;

import com.shellfish.clicker.model.*;
import com.shellfish.clicker.service.*;
import com.shellfish.clicker.view.*;

import static com.shellfish.clicker.service.NumberFormatter.format;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class GameController {

    // FXML

    @FXML private StackPane layar;

    @FXML private VBox konten, permainan, intro;

    @FXML private Canvas pantai;

    @FXML private Pemandangan laut;

    @FXML private Label judul, saldo, event;

    @FXML private Label bos, tujuan, pesan, infoAuto;

    @FXML private Label narasi, temuan;

    @FXML private ProgressBar hp;

    @FXML private Button ambil, jaring, tombak;

    @FXML private Button diskon, beliAuto;

    @FXML private Button serang, bangun, layarKapal;

    @FXML private Button beliLuck, beliPower, ulang;

    @FXML private ToggleButton musik;


    // DATA GAME

    private GameState game = new GameState();

    private final SaveManager file =
            new SaveManager();

    private final Kepulangan pulang =
            new Kepulangan();

    private Pembuka pembuka;


    private Timeline jam, animasi;

    private FadeTransition kilau;


    // INITIALISATION 

    @FXML
    private void initialize() {

        // Auto Collect
        beliAuto.setOnAction(e -> {

            game.beliAuto();

            tampil();
        });


        // Efek Golden Shell
        kilau = new FadeTransition(

                Duration.seconds(1.2),

                temuan
        );

        kilau.setFromValue(1);

        kilau.setToValue(0);


        // Waktu game
        jam = new Timeline(

                new KeyFrame(

                        Duration.seconds(1),

                        e -> {

                            game.satuDetik();

                            tampil();
                        }
                )
        );

        jam.setCycleCount(Animation.INDEFINITE);


        // tema
        tema();


        // new permainan

        if (file.baru()) {

            mulaiIntro();

        } else {

            muat();

            jam.play();
        }


        // Animasi game
        animasi = new Timeline(

                new KeyFrame(

                        Duration.millis(40),

                        e -> gambar()
                )
        );

        animasi.setCycleCount(Animation.INDEFINITE);

        animasi.play();
    }


    // ANIMASI

    private void gambar() {

        // Opening Story
        if (intro.isVisible()) {

            double t = pembuka.detik();

            pembuka.gambar(pantai, t);

            narasi.setText(
                    pembuka.cerita(t)
            );

            if (t >= 13) {

                selesaiIntro();
            }


        // Ending
        } else if (game.tamat()) {

            pulang.gambar(laut);


        // Gameplay normal
        } else {

            laut.gambar(game);
        }
    }


 // OPENING STORY

 private void mulaiIntro() {

     // stop game
     jam.stop();

     // restart dari awal
     pembuka = new Pembuka();

     // hide gameplay
     konten.setVisible(false);

     // muncul opening
     intro.setManaged(true);

     intro.setVisible(true);

     // frame pertama
     gambar();
 }
 
    // OPENIN

    @FXML
    private void selesaiIntro() {

        if (!intro.isVisible()) {

            return;
        }

        intro.setVisible(false);

        intro.setManaged(false);

        konten.setVisible(true);


        // buat save file
        if (file.baru()) {

            simpan();
        }


        // start waktu
        jam.playFromStart();

        ambil.requestFocus();
    }


    // KLIK KERANG

    @FXML
    private void ambilKerang() {

        boolean dapatEmas = game.ambil();

        if (dapatEmas) {

            kilau.playFromStart();
        }

        tampil();
    }


    // GOLDEN SHELL SHOP

    @FXML
    private void naikLuck() {

        game.beliLuck();

        tampil();
    }


    @FXML
    private void naikPower() {

        game.beliPower();

        tampil();
    }


    // TOKO LAMA

    @FXML
    private void beliJaring() {

        game.beliJaring();

        tampil();
    }


    @FXML
    private void beliTombak() {

        game.beliTombak();

        tampil();
    }


    @FXML
    private void beliDiskon() {

        game.beliDiskon();

        tampil();
    }


    // BOSS DAN KAPAL

    @FXML
    private void serangBos() {

        game.serang();

        tampil();
    }


    @FXML
    private void bangunKapal() {

        game.bangun();

        tampil();
    }


    @FXML
    private void berlayar() {

        if (!game.tamat()) {

            game.berlayar();
        }

        pesan.setText("");

        tema();
    }


    // REBIRTH

 @FXML
 private void rebirth() {

     // udah di kota
	 if (!game.tamat() || !pulang.sampai()) {

	        return;
	    }


	    ButtonType ya = new ButtonType(
	            "Start a New Life"
	    );


	    int pendapatanBaru =
	            1 + game.power()
	            + 2 * (game.rebirth() + 1);


	    Alert dialog = new Alert(

	            Alert.AlertType.CONFIRMATION,

	            "You will be stranded on the "
	            + "first island once again.\n\n"

	            + "New income: +"
	            + pendapatanBaru
	            + " Shells per click.\n\n"

	            + "Permanent Rewards:\n"
	            + "- Golden Shells\n"
	            + "- Golden Luck\n"
	            + "- Click Power\n"
	            + "- Rebirth Bonus\n\n"

	            + "Progress that will be reset:\n"
	            + "- Island Level\n"
	            + "- Shells, Ruby, Emerald, Diamond\n"
	            + "- Net and Spear\n"
	            + "- Auto Collector\n"
	            + "- Ship, Boss, Coupon and Events\n\n"

	            + "Your new progress will replace "
	            + "your previous save.\n\n"

	            + "Are you sure you want to continue?",

	            ya,

	            ButtonType.CANCEL
	    );


	    dialog.initOwner(
	            layar.getScene().getWindow()
	    );


	    dialog.setTitle("Rebirth");


	    dialog.setHeaderText(

	            "Rebirth " + (game.rebirth() + 1)

	            + " • A New Beginning"
	    );


     // jika dibatalkan
	    if (dialog.showAndWait()
	            .orElse(ButtonType.CANCEL) != ya) {

	        return;
	    }


     // new game
	    GameState baru = game.setelahRebirth();


	    try {

	        // Menyimpan progres Rebirth
	        file.simpan(baru);

	        // Mengaktifkan kehidupan baru
	        game = baru;

	        // Mengembalikan tema pulau pertama
	        tema();

	        // Memulai ulang Opening Story
	        mulaiIntro();

	        pesan.setText(

	                "Rebirth successful! "
	                + "Welcome back."
	        );

	    } catch (IOException ex) {

	        pesan.setText(

	                "Failed to save. "
	                + "Rebirth cancelled."
	        );
	    }
	}


    // SAVE

    @FXML
    private void simpan() {

    	 try {

    	        file.simpan(game);

    	        pesan.setText(
    	                "Game saved successfully."
    	        );

    	    } catch (IOException ex) {

    	        pesan.setText(
    	                "Failed to save game."
    	        );
    	    }
    	}


    // LOAD

    @FXML
    private void muat() {

    	try {

            game = file.muat();

            tema();

            pesan.setText(
                    "Game loaded successfully."
            );

        } catch (NoSuchFileException ex) {

            pesan.setText(
                    "No saved game found."
            );

        } catch (IOException | IllegalArgumentException ex) {

            pesan.setText(

                    "Unable to read save data."
            );
        }
    }


    // TEMA GAME

    private void tema() {

        kilau.stop();

        temuan.setOpacity(0);


        boolean akhir = game.tamat();


        permainan.setVisible(!akhir);

        permainan.setManaged(!akhir);


        laut.setHeight(akhir ? 370 : 150);


        if (akhir) {

            pulang.mulai();
        }


        Pulau p = game.pulau();


        String warna = akhir
                ? "#352B60"
                : p.laut();


        String aksen = akhir
                ? "#FFDA8D"
                : p.aksen();


        layar.setStyle(

                "warna-laut: " + warna + ";"

                + " warna-aksen: " + aksen + ";"
        );


        gambar();

        tampil();


        FadeTransition fade = new FadeTransition(

                Duration.millis(650),

                laut
        );

        fade.setFromValue(0.2);

        fade.setToValue(1);

        fade.play();
    }


    // tampilan baru

    private void tampil() {

        // Currency
        saldo.setText(

                "Shells " + format(game.shells())

                + "    Ruby " + format(game.ruby())

                + "    Emerald " + format(game.emerald())

                + "    Diamond " + format(game.diamond())

                + "    Golden Shell " + format(game.emas())
        );


        // check dampe di kota
        boolean tiba =
                game.tamat() && pulang.sampai();

        // tombol Rebirth
        ulang.setVisible(tiba);

        ulang.setManaged(tiba);


        // ENDING
        if (game.tamat()) {

            judul.setText(

                    tiba

                    ? "THE END  •  Welcome Home!"

                    : "The Journey Home"
            );


            tujuan.setText(pulang.cerita());


            layarKapal.setText(

                    tiba

                    ? "REPLAY ENDING"

                    : "SAILING HOME..."
            );


            layarKapal.setDisable(!tiba);

            return;
        }


        // LEVEL REBIRTH

        Pulau p = game.pulau();


        judul.setText(

                "Level " + game.level()

                + " / 5  •  "

                + p.nama()

                + "  •  Rebirth "

                + game.rebirth()
        );


        // EVENT

        String bonus = game.event.bonus();

        String info;


        if (bonus.equals("Jeda")) {

            info = "Next Event";

        } else {

            info = "Bonus +1 " + bonus + " per click";
        }


        event.setText(

                info

                + "  •  "

                + game.event.sisa()

                + " sec"
        );


        // KLIK DIDAPAT

        ambil.setText(

                "COLLECT SHELLS   +"

                + game.perKlik()

                + " per click"
        );


        // TOKO

        jaring.setText(

                "Net | "

                + game.jaring.harga()

                + " Ruby"
        );


        tombak.setText(

                "Spear | "

                + game.tombak.harga()

                + " Emerald"
        );


        jaring.setDisable(

                game.ruby() < game.jaring.harga()
        );


        tombak.setDisable(

                game.emerald() < game.tombak.harga()
        );


        diskon.setDisable(
                !game.bisaDiskon()
        );


        // AUTO COLLECT

        int lv = game.autoLevel();


        infoAuto.setText(

                "Auto Collector Lv. "

                + lv

                + "  •  +"

                + lv

                + " Shells/sec"
        );


        if (lv == GameState.MAKS_AUTO) {

            beliAuto.setText("MAX LEVEL");

        } else if (lv == 0) {

            beliAuto.setText(

                    "Buy | "

                    + game.hargaAuto()

                    + " Shells"
            );

        } else {

            beliAuto.setText(

                    "Upgrade | "

                    + game.hargaAuto()

                    + " Shells"
            );
        }


        beliAuto.setDisable(

                !game.bisaBeliAuto()
        );


        // GOLDEN SHELL SHOP

        tombolEmas(

                beliLuck,

                "Luck " + game.peluang() + "%",

                game.luck(),

                game.hargaLuck()
        );


        tombolEmas(

                beliPower,

                "Power +" + game.power() + "/click",

                game.power(),

                game.hargaPower()
        );


        // BOSS

        bos.setText(

                p.bos()

                + "  •  HP "

                + game.hpBos()

                + " / "

                + game.hpMaks()
        );


        hp.setProgress(

                (double) game.hpBos()

                / game.hpMaks()
        );


        serang.setText(

                "Attack | "

                + game.tombak.kekuatan()

                + " damage"
        );


        serang.setDisable(

                game.hpBos() == 0
        );


        // TRADE KERANG KAPAL

        if (game.kapalSiap()) {

            bangun.setText(

                    p.kapal() + " Ready"
            );

        } else {

            bangun.setText(

                    "Trade "

                    + game.biayaKapal()

                    + " Shells | "

                    + p.kapal()
            );
        }


        bangun.setDisable(

                !game.bisaBangun()
        );


        // BERLAYAR

        if (game.pulauTerakhir()) {

            layarKapal.setText(

                    "RETURN TO THE CITY"
            );

        } else {

            layarKapal.setText("SET SAIL");
        }


        layarKapal.setDisable(

                !game.bisaBerlayar()
        );


        // MISI

        if (game.bisaBerlayar()) {

            if (game.pulauTerakhir()) {

                tujuan.setText(

                        "The city awaits. "
                        + "It is time to go home!"
                );

            } else {

                tujuan.setText(

                        "The coast is clear! "
                        + "Time to set sail."
                );
            }

        } else if (game.hpBos() == 0) {

            tujuan.setText(

                    "Boss defeated! Trade your Shells "
                    + "for a boat to set sail."
            );

        } else if (game.kapalSiap()) {

            tujuan.setText(

                    "Your boat is ready. "
                    + "Defeat the boss to set sail."
            );

        } else {

            tujuan.setText(

                    "Defeat the boss and trade Shells "
                    + "for a boat to escape the island."
            );
        }
    }


    // TOMBOL GOLDEN SHELL

    private void tombolEmas(

            Button tombol,

            String nama,

            int lv,

            int harga) {


        boolean maks =
                lv >= GameState.MAKS_EMAS;


        String bonus;


        if (tombol == beliLuck) {

            bonus = " (+2%)";

        } else {

            bonus = " (+1)";
        }


        if (maks) {

            tombol.setText(

                    nama + " | MAX LEVEL"
            );

        } else {

            tombol.setText(

                    nama

                    + bonus

                    + " | "

                    + harga

                    + " Golden Shell"
            );
        }


        tombol.setDisable(

                maks || game.emas() < harga
        );
    }


    // CLOSE

    public void tutup() {

        jam.stop();

        animasi.stop();

        kilau.stop();

    }
}