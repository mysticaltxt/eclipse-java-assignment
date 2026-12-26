package com.shellfish.clicker.model;

public class GameState {

    // LEVEL
    private int level = 1;


    // CURRENCY
    private int shells = 0;
    private int ruby = 0;
    private int emerald = 0;
    private int diamond = 0;


    // BOSS
    private int hpBos = hpMaks();


    // PERMAINAN
    private boolean diskon = false;
    private boolean kapalSiap = false;
    private boolean tamat = false;


    // UPGRADE
    public final Upgrade jaring = new Upgrade(1);

    public final Upgrade tombak = new Upgrade(2);


    // EVENT
    public final Generator event = new Generator();


    // GETTER

    public int level() {
        return level;
    }

    public int shells() {
        return shells;
    }

    public int ruby() {
        return ruby;
    }

    public int emerald() {
        return emerald;
    }

    public int diamond() {
        return diamond;
    }

    public int hpBos() {
        return hpBos;
    }

    public boolean diskon() {
        return diskon;
    }

    public boolean kapalSiap() {
        return kapalSiap;
    }

    public boolean tamat() {
        return tamat;
    }


    // PULAU

    public Pulau pulau() {

        return Pulau.DAFTAR[level - 1];
    }


    public int hpMaks() {

        return 12 * level;
    }


    public int biayaKapal() {

        if (diskon) {
            return 30 * level;
        }

        return 40 * level;
    }


    // WAKTU GAME

 // AUTO COLLECT

 // Max level Auto Collect
 public static final int MAKS_AUTO = 5;

 // Level awal Auto Collect
 private int autoLevel = 0;


 // Level Auto Collect
 public int autoLevel() {
     return autoLevel;
 }


 // Hitung harga upgrade selanjutnya
 public int hargaAuto() {
     return 20 * (autoLevel + 1);
 }


 // Apakah upgrade bisa dibeli
 public boolean bisaBeliAuto() {

     return !tamat
             && autoLevel < MAKS_AUTO
             && shells >= hargaAuto();
 }


 // Beli Auto Collector
 public void beliAuto() {

     if (!bisaBeliAuto()) {
         return;
     }

     shells -= hargaAuto();

     autoLevel++;
 }


 // Load level dari save
 public void pulihkanAuto(int tingkat) {

     if (tingkat < 0 || tingkat > MAKS_AUTO) {
         throw new IllegalArgumentException(
                 "Tingkat pengumpul tidak valid"
         );
     }

     autoLevel = tingkat;
 }


 // Cek pemain ada di pulau terakhir
 public boolean pulauTerakhir() {

     return level == Pulau.DAFTAR.length;
 }


 // Dijalankan setiap satu detik
 public void satuDetik() {

     // Berhenti jika tamat
     if (tamat) {
         return;
     }

     // Waktu event
     event.maju();

     // Shells otomatis
     shells += autoLevel;
 }


    // AMBIL KERANG

//GOLDEN SHELL DAN REBIRTH

//Ma level upgrade Golden Shell
public static final int MAKS_EMAS = 5;

//Jumlah Golden Shell
private int emas = 0;

//Level Golden Luck
private int luck = 0;

//Level Click Power
private int power = 0;

//Jumlah Rebirth
private int rebirth = 0;


//LOAD DATA

public int emas() {
  return emas;
}

public int luck() {
  return luck;
}

public int power() {
  return power;
}

public int rebirth() {
  return rebirth;
}


//PELUANG GOLDEN SHELL

public int peluang() {

  return 5 + (2 * luck);
}


//HARGA UPGRADE

public int hargaLuck() {

  return 2 * (luck + 1);
}

public int hargaPower() {

  return 3 * (power + 1);
}


//DAPET PER KLIK

public int perKlik() {

  return jaring.kekuatan()
          + power
          + (2 * rebirth);
}


//AMBIL KERANG

public boolean ambil() {

  if (tamat) {
      return false;
  }


  // Add Shells biasa
  shells += perKlik();


  // Event currency lama
  switch (event.bonus()) {

      case "Ruby" -> ruby++;

      case "Emerald" -> emerald++;

      case "Diamond" -> diamond++;
  }


  // random Golden Shell
  boolean dapat =
          Math.random() * 100 < peluang();


  // kalo berhasil dapet Golden Shell
  if (dapat) {

      emas++;
  }


  return dapat;
}


//BELI GOLDEN LUCK

public void beliLuck() {

  if (tamat
          || luck >= MAKS_EMAS
          || emas < hargaLuck()) {

      return;
  }

  emas -= hargaLuck();

  luck++;
}


//BELI CLICK POWER

public void beliPower() {

  if (tamat
          || power >= MAKS_EMAS
          || emas < hargaPower()) {

      return;
  }

  emas -= hargaPower();

  power++;
}


//LOAD DATA SAVE

public void pulihkanBonus(
      int emas,
      int luck,
      int power,
      int rebirth) {

  if (emas < 0
          || rebirth < 0
          || luck < 0
          || luck > MAKS_EMAS
          || power < 0
          || power > MAKS_EMAS) {

      throw new IllegalArgumentException(
              "Data bonus tidak valid"
      );
  }

  this.emas = emas;

  this.luck = luck;

  this.power = power;

  this.rebirth = rebirth;
}


//REBIRTH

public GameState setelahRebirth() {

  if (!tamat) {

      throw new IllegalStateException(
              "Belum sampai di kota"
      );
  }


  // Game baru
  GameState baru = new GameState();


  // upgrade permanen
  baru.pulihkanBonus(

          emas,

          luck,

          power,

          rebirth + 1
  );


  return baru;
}

    // BELI JARING

    public void beliJaring() {

        if (tamat || ruby < jaring.harga()) {
            return;
        }

        ruby -= jaring.harga();

        jaring.naik();
    }


    // BELI TOMBAK

    public void beliTombak() {

        if (tamat || emerald < tombak.harga()) {
            return;
        }

        emerald -= tombak.harga();

        tombak.naik();
    }

    // BELI DISKON

    public boolean bisaDiskon() {

        return !tamat
                && diamond >= 3
                && !diskon
                && !kapalSiap;
    }


    public void beliDiskon() {

        if (!bisaDiskon()) {
            return;
        }

        diamond -= 3;

        diskon = true;
    }


    // SERANG BOSS

    public void serang() {

        if (tamat) {
            return;
        }

        hpBos = Math.max(
                0,
                hpBos - tombak.kekuatan()
        );
    }


    // BANGUN KAPAL

    public boolean bisaBangun() {

        return !tamat
                && !kapalSiap
                && shells >= biayaKapal();
    }


    public void bangun() {

        if (!bisaBangun()) {
            return;
        }

        shells -= biayaKapal();

        kapalSiap = true;
    }


    // BERLAYAR

    public boolean bisaBerlayar() {

        return !tamat
                && kapalSiap
                && hpBos == 0;
    }


    public void berlayar() {

        // Player harus mengalahkan boss dan membeli kapal
        if (!bisaBerlayar()) {
            return;
        }

        // Dii pulau terakhir
        if (pulauTerakhir()) {

            tamat = true;

            return;
        }

        // Pergi ke pulau berikutnya
        level++;

        // HP boss
        hpBos = hpMaks();

        // Player harus membuat kapal baru
        kapalSiap = false;

        // Hapus diskon kapal sebelumnya
        diskon = false;
    }


    // SAVE GAME

    public static GameState pulihkan(

            int level,
            int shells,
            int ruby,
            int emerald,
            int diamond,
            int jaring,
            int tombak,
            int detik,
            int hp,
            boolean diskon,
            boolean kapal,
            boolean tamat

    ) {

        if (level < 1
                || level > Pulau.DAFTAR.length
                || hp < 0
                || hp > 12 * level
                || detik < 0
                || detik >= 60
                || shells < 0
                || ruby < 0
                || emerald < 0
                || diamond < 0
                || jaring < 0
                || tombak < 0
                || (tamat && (
                    level != Pulau.DAFTAR.length
                    || hp != 0
                    || !kapal
                ))) {

            throw new IllegalArgumentException(
                    "Data permainan tidak valid"
            );
        }

        GameState g = new GameState();

        g.level = level;

        g.shells = shells;

        g.ruby = ruby;

        g.emerald = emerald;

        g.diamond = diamond;

        g.jaring.pulihkan(jaring);

        g.tombak.pulihkan(tombak);

        g.event.pulihkan(detik);

        g.hpBos = hp;

        g.diskon = diskon;

        g.kapalSiap = kapal;

        g.tamat = tamat;

        return g;
    }
}