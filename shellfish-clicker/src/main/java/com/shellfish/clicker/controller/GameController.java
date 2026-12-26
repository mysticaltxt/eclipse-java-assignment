package com.shellfish.clicker.controller;

import com.shellfish.clicker.model.GameState;
import com.shellfish.clicker.model.Upgrade;
import com.shellfish.clicker.service.NumberFormatter;
import com.shellfish.clicker.service.SaveManager;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** Ocean Empire presentation. Original public entry points are preserved. */
public class GameController {
    private final GameState state = new GameState();
    private final SaveManager saveManager = new SaveManager();
    private Label shellsLabel, clickLabel, incomeLabel, levelLabel, rebirthLabel, lifetimeLabel,
            messageLabel, currencyLabel, rubyLabel, emeraldLabel, diamondLabel, eventTitle, eventInfo, eventTimer, worldTitle, achievementSummary;
    private ProgressBar levelBar, eventBar;
    private Button rebirthButton, permanentButton, shellButton, autoClickButton;
    private AnimationTimer gameLoop;
    private long lastUpdate;
    private double saveTimer, autoClickTimer;
    private boolean autoClickEnabled;
    private Timeline autoBlink;
    private Timeline clamIdleTimeline;
    private Timeline clamActionTimeline;
    private ImageView clamSprite;
    private final VBox upgradeList = new VBox(10);
    private final VBox achievementList = new VBox(9);
    private final Pane bubbleLayer = new Pane();
    private ImageView backgroundView;
    private StackPane backgroundTint;
    private BorderPane gameRoot;
    private int lastWorld = -1;
    private String lastEventTheme = "";
    private MediaPlayer musicPlayer;
    private Label petStatus, bossStatus, kingdomStatus, questStatus;
    private ProgressBar bossBar, questBar;
    private Button petButton, bossButton, kingdomButton, questButton, musicButton;

    public GameController() { saveManager.load(state); }

    public Parent createView() {
        gameRoot = new BorderPane();
        gameRoot.getStyleClass().add("game-root");
        gameRoot.setPadding(new Insets(20));
        Label title = new Label("SHELLFISH  •  OCEAN EMPIRE");
        title.getStyleClass().add("game-title");
        Label subtitle = new Label("COLLECT • DISCOVER • ASCEND  |  YOUR UNDERWATER LEGEND STARTS HERE");
        subtitle.getStyleClass().add("subtitle");
        VBox header = new VBox(5, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.getStyleClass().add("header-card");
        gameRoot.setTop(header);

        VBox stats = createStatsPanel();
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("⚒  Upgrades", createUpgradePanel()),
                new Tab("🌊  Ocean Worlds", createWorldPanel()),
                new Tab("⚡  Live Events", createEventPanel()),
                new Tab("🏆  Achievements", createAchievementPanel()),
                new Tab("✨  Rebirth Shop", createRebirthPanel()),
                new Tab("🐠  Pet Sanctuary", createPetPanel()),
                new Tab("🐙  Boss Arena", createBossPanel()),
                new Tab("🏰  Kingdom", createKingdomPanel()),
                new Tab("📜  Quests", createQuestPanel()),
                new Tab("🎵  Settings", createSettingsPanel()));
        StackPane click = createClickPanel();
        HBox body = new HBox(14, stats, click, tabs);
        body.setPadding(new Insets(18, 0, 12, 0));
        HBox.setHgrow(click, Priority.ALWAYS);
        HBox.setHgrow(tabs, Priority.ALWAYS);
        tabs.setPrefWidth(430);
        gameRoot.setCenter(body);
        messageLabel = new Label("Welcome, Ocean Emperor. A new tide of treasure awaits.");
        messageLabel.getStyleClass().add("message-banner");
        BorderPane.setAlignment(messageLabel, Pos.CENTER);
        gameRoot.setBottom(messageLabel);
        startBackgroundMusic();

        backgroundView = new ImageView();
        backgroundView.setPreserveRatio(false);
        backgroundView.setSmooth(true);
        backgroundView.fitWidthProperty().bind(gameRoot.widthProperty());
        backgroundView.fitHeightProperty().bind(gameRoot.heightProperty());
        backgroundTint = new StackPane();
        backgroundTint.getStyleClass().add("world-tint");
        backgroundTint.setMouseTransparent(true);
        StackPane scene = new StackPane(backgroundView, backgroundTint, gameRoot);
        updateUI();
        return scene;
    }

    private ImageView image(String path, double size) {
        var url = getClass().getResource(path);
        ImageView view = new ImageView(url == null ? null : new Image(url.toExternalForm(), true));
        view.setFitWidth(size); view.setFitHeight(size); view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    private VBox createStatsPanel() {
        VBox p = new VBox(12); p.setPrefWidth(220); p.getStyleClass().add("glass-panel");
        Label h = new Label("YOUR TREASURE VAULT"); h.getStyleClass().add("section-title");
        shellsLabel = statValue("0"); clickLabel = statValue("1"); incomeLabel = statValue("0/s");
        levelLabel = statValue("Sunlit Shores"); rebirthLabel = statValue("1.00x"); lifetimeLabel = statValue("0");
        currencyLabel = statValue("");
        HBox shellAmount = new HBox(7, image("/images/shell-coin.png", 28), shellsLabel);
        shellAmount.setAlignment(Pos.CENTER_LEFT);
        HBox rareCurrencies = new HBox(9);
        rareCurrencies.setAlignment(Pos.CENTER_LEFT);
        rubyLabel = statValue("0"); emeraldLabel = statValue("0"); diamondLabel = statValue("0");
        rareCurrencies.getChildren().addAll(currencyItem("/images/ruby.png", rubyLabel),
                currencyItem("/images/emerald.png", emeraldLabel), currencyItem("/images/diamond.png", diamondLabel));
        p.getChildren().addAll(h, statBlock("🐚  SHELL COINS", shellAmount),
                statBlock("👆  SHELLS / CLICK", clickLabel), statBlock("🫧  PASSIVE / SEC", incomeLabel),
                statBlock("🗺  CURRENT WORLD", levelLabel), statBlock("✨  TOTAL POWER", rebirthLabel),
                statBlock("🏆  LIFETIME SHELLS", lifetimeLabel), new Separator(),
                statBlock("RARE CURRENCIES", rareCurrencies));
        return p;
    }
    private VBox currencyItem(String path, Label amount) {
        VBox item = new VBox(2, image(path, 30), amount);
        item.setAlignment(Pos.CENTER);
        return item;
    }
    private Label statValue(String value) { Label l = new Label(value); l.getStyleClass().add("stat-value"); l.setWrapText(true); return l; }
    private VBox statBlock(String name, javafx.scene.Node value) { Label n = new Label(name); n.getStyleClass().add("stat-name"); return new VBox(3, n, value); }

    private StackPane createClickPanel() {
        VBox p = new VBox(13); p.setAlignment(Pos.CENTER); p.getStyleClass().add("click-panel"); p.setMinWidth(290);
        worldTitle = new Label("☀ SUNLIT SHORES"); worldTitle.getStyleClass().add("world-title");
        Label instruction = new Label("TAP THE PEARL OF THE OCEAN"); instruction.getStyleClass().add("section-title");
        shellButton = new Button();
        clamSprite = createAnimatedClam();
        shellButton.setGraphic(clamSprite);
        shellButton.getStyleClass().add("shell-button"); shellButton.setTooltip(new Tooltip("Click to collect shell coins"));
        shellButton.setOnAction(e -> collectClick(false));
        autoClickButton = new Button("▶  AUTO CLICK: OFF"); autoClickButton.getStyleClass().add("auto-button");
        autoClickButton.setMaxWidth(Double.MAX_VALUE);
        autoClickButton.setOnAction(e -> toggleAutoClick());
        Label hint = new Label("Your pearl-powered empire grows with every click. Upgrade your ocean and uncover new worlds.");
        hint.setWrapText(true); hint.setAlignment(Pos.CENTER); hint.getStyleClass().add("subtitle");
        Label prog = new Label("WORLD DISCOVERY"); prog.getStyleClass().add("stat-name");
        levelBar = new ProgressBar(0); levelBar.setMaxWidth(Double.MAX_VALUE);
        Label info = new Label(); info.setId("worldProgress"); info.getStyleClass().add("subtitle");
        p.getChildren().addAll(worldTitle, instruction, shellButton, autoClickButton, hint, prog, levelBar, info);
        bubbleLayer.setMouseTransparent(true);
        StackPane stack = new StackPane(p, bubbleLayer); StackPane.setAlignment(bubbleLayer, Pos.CENTER);
        return stack;
    }

    private void collectClick(boolean automatic) {
        double earned = state.getShellsPerClick() * state.getEventMultiplier() * state.getWorldMultiplier();
        state.click();
        messageLabel.setText("+" + NumberFormatter.format(earned) + " shell coins" + (automatic ? " • Auto diver collected" : " • The pearl shines brighter!"));
        animateClick(automatic);
        updateUI();
    }

    private void toggleAutoClick() {
        autoClickEnabled = !autoClickEnabled;
        autoClickTimer = 0;
        if (autoClickEnabled) {
            autoClickButton.setText("●  AUTO CLICK: ON");
            autoClickButton.getStyleClass().remove("auto-off");
            if (autoBlink != null) autoBlink.stop();
            autoBlink = new Timeline(new KeyFrame(Duration.ZERO, e -> shellButton.setOpacity(1.0)),
                    new KeyFrame(Duration.millis(360), e -> shellButton.setOpacity(0.48)),
                    new KeyFrame(Duration.millis(720), e -> shellButton.setOpacity(1.0)));
            autoBlink.setCycleCount(Animation.INDEFINITE); autoBlink.play();
            messageLabel.setText("Auto Click activated • the open clam is pulsing!");
        } else {
            autoClickButton.setText("▶  AUTO CLICK: OFF");
            if (autoBlink != null) autoBlink.stop();
            shellButton.setOpacity(1.0);
            messageLabel.setText("Auto Click paused.");
        }
    }

    private VBox createUpgradePanel() {
        VBox p = new VBox(12); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(14));
        Label h = new Label("OCEAN TECHNOLOGY"); h.getStyleClass().add("section-title"); upgradeList.getChildren().clear();
        String[] icons = {"🐚", "🦪", "🫧", "✨", "🐙", "🔱"};
        int index = 0;
        for (Upgrade u : state.getUpgrades()) {
            VBox card = new VBox(6); card.getStyleClass().add("upgrade-card");
            Label n = new Label(icons[Math.min(index++, icons.length - 1)] + "  " + u.getName()); n.getStyleClass().add("upgrade-name");
            Label d = new Label(u.getDescription()); d.getStyleClass().add("subtitle");
            Label owned = new Label(); owned.getStyleClass().add("stat-name");
            Button buy = new Button(); buy.getStyleClass().add("buy-button"); buy.setMaxWidth(Double.MAX_VALUE);
            buy.setOnAction(e -> { if (state.buy(u)) messageLabel.setText("Upgrade acquired: " + u.getName() + "!"); else messageLabel.setText("Not enough shell coins yet."); updateUI(); });
            card.getChildren().addAll(n, d, owned, buy); upgradeList.getChildren().add(card);
            u.setUiRefresh(() -> { owned.setText("Owned: " + u.getOwned()); buy.setText("BUY  •  " + NumberFormatter.format(u.getCurrentCost()) + " 🐚"); buy.setDisable(state.getShells() < u.getCurrentCost()); });
        }
        ScrollPane sc = new ScrollPane(upgradeList); sc.setFitToWidth(true); sc.getStyleClass().add("clean-scroll"); VBox.setVgrow(sc, Priority.ALWAYS);
        p.getChildren().addAll(h, sc); return p;
    }

    private VBox createWorldPanel() {
        VBox p = new VBox(12); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(15));
        Label h = new Label("FIVE OCEANS. ONE DESTINY."); h.getStyleClass().add("section-title");
        String[] names = {"☀ Sunlit Shores", "🪸 Coral Paradise", "🌋 Volcanic Abyss", "🧊 Frozen Trench", "🔱 Lost Atlantis"};
        String[] desc = {"A bright tropical lagoon and the first pearl harvest.", "A colorful reef full of life and hidden riches.", "A dangerous volcanic rift glowing beneath the sea.", "A silent world of ancient ice and blue crystals.", "A legendary city glowing beneath the deepest waters."};
        String[] files = {"sunlit-shores.jpg", "coral-paradise.jpg", "volcanic-abyss.jpg", "frozen-trench.jpg", "lost-atlantis.jpg"};
        double[] req = {0, 500, 5000, 50000, 500000};
        for (int i = 0; i < names.length; i++) {
            HBox card = new HBox(10); card.setAlignment(Pos.CENTER_LEFT); card.getStyleClass().add("upgrade-card");
            ImageView thumb = new ImageView(new Image(getClass().getResource("/images/" + files[i]).toExternalForm(), 112, 72, false, true));
            thumb.setFitWidth(112); thumb.setFitHeight(72); thumb.setPreserveRatio(false); thumb.getStyleClass().add("world-thumb");
            VBox text = new VBox(4); Label n = new Label(names[i]); n.getStyleClass().add("upgrade-name");
            Label d = new Label(desc[i]); d.setWrapText(true); d.getStyleClass().add("subtitle");
            Label r = new Label("Unlock at " + NumberFormatter.format(req[i]) + " lifetime shells"); r.getStyleClass().add("stat-name");
            text.getChildren().addAll(n, d, r); HBox.setHgrow(text, Priority.ALWAYS); card.getChildren().addAll(thumb, text); p.getChildren().add(card);
        }
        Label note = new Label("Each world adds +15% shell production. The active world changes the scene behind your empire."); note.setWrapText(true); note.getStyleClass().add("message"); p.getChildren().addAll(note); return p;
    }

    private VBox createEventPanel() {
        VBox p = new VBox(13); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("LIMITED-TIME OCEAN CHAOS"); h.getStyleClass().add("section-title");
        eventTitle = new Label("The sea is gathering energy..."); eventTitle.getStyleClass().add("event-title");
        eventInfo = new Label("A surprise event will arrive soon."); eventInfo.setWrapText(true); eventInfo.getStyleClass().add("subtitle");
        eventTimer = new Label("Waiting for next event"); eventTimer.getStyleClass().add("stat-value");
        eventBar = new ProgressBar(0); eventBar.setMaxWidth(Double.MAX_VALUE);
        Label types = new Label("🌊 TSUNAMI SURGE  •  x2 / x3 / x4 shell coins\n💎 RUBY RUSH  •  quick click challenge\n🟢 EMERALD EXPEDITION  •  tough challenge\n🔷 DIAMOND ABYSS  •  nightmare challenge");
        types.getStyleClass().add("message"); types.setWrapText(true);
        Label tip = new Label("Events now rotate frequently. Complete gem-event click goals before the countdown ends to claim rare rewards. Each event also changes the ocean's color atmosphere.");
        tip.setWrapText(true); tip.getStyleClass().add("subtitle"); p.getChildren().addAll(h, eventTitle, eventInfo, eventTimer, eventBar, new Separator(), types, tip); return p;
    }

    private VBox createAchievementPanel() {
        VBox p = new VBox(12); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("YOUR OCEAN LEGACY"); h.getStyleClass().add("section-title"); achievementSummary = new Label(); achievementSummary.getStyleClass().add("stat-value"); achievementList.getChildren().clear();
        String[] desc = {"Earn 100 lifetime shells", "Click the shell 1,000 times", "Earn 10,000 lifetime shells", "Collect 10 rubies", "Collect 5 emeralds", "Find your first diamond", "Earn 500,000 lifetime shells", "Perform your first rebirth"};
        String[] names = state.getAchievementNames();
        for (int i = 0; i < names.length; i++) { Label a = new Label("🔒  " + names[i] + " — " + desc[i]); a.setWrapText(true); a.getStyleClass().add("achievement-item"); achievementList.getChildren().add(a); }
        p.getChildren().addAll(h, achievementSummary, achievementList); return p;
    }

    private VBox createRebirthPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("ASCEND BEYOND THE TIDE"); h.getStyleClass().add("section-title");
        Label explain = new Label("Reset your current run to earn Rebirth Points. Permanent blessings keep powering every future ocean."); explain.setWrapText(true); explain.getStyleClass().add("subtitle");
        Label points = new Label(); points.setId("rebirthPoints"); points.getStyleClass().add("stat-value");
        rebirthButton = new Button(); rebirthButton.getStyleClass().add("rebirth-button"); rebirthButton.setMaxWidth(Double.MAX_VALUE);
        rebirthButton.setOnAction(e -> { int gained = state.performRebirth(); if (gained > 0) messageLabel.setText("ASCENSION! You gained " + gained + " Rebirth Points."); updateUI(); });
        Label shop = new Label("PERMANENT REBIRTH SHOP"); shop.getStyleClass().add("section-title");
        Label detail = new Label("Abyssal Blessing: +20% permanent production multiplier per level."); detail.setWrapText(true); detail.getStyleClass().add("subtitle");
        permanentButton = new Button(); permanentButton.getStyleClass().add("buy-button"); permanentButton.setMaxWidth(Double.MAX_VALUE);
        permanentButton.setOnAction(e -> { if (state.buyPermanentUpgrade()) messageLabel.setText("Permanent blessing upgraded!"); else messageLabel.setText("Not enough Rebirth Points."); updateUI(); });
        p.getChildren().addAll(h, explain, points, rebirthButton, new Separator(), shop, detail, permanentButton); return p;
    }


    private VBox createPetPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("OCEAN PET SANCTUARY"); h.getStyleClass().add("section-title");
        Label info = new Label("Hatch magical sea companions with rubies. Each pet level increases your global shell production by 5%.\n\n" +
                "Turtle Guardian  |  Dolphin Scout  |  Mini Kraken  |  Abyss Shark  |  Ancient Sea Dragon");
        info.setWrapText(true);
        info.getStyleClass().add("subtitle");
        petStatus = new Label(); petStatus.getStyleClass().add("stat-value"); petButton = new Button(); petButton.getStyleClass().add("buy-button"); petButton.setOnAction(e -> { if(state.hatchPet()) messageLabel.setText("A new ocean companion joined your sanctuary!"); else messageLabel.setText("Not enough rubies to hatch a pet."); updateUI(); });
        p.getChildren().addAll(h, info, petStatus, petButton); return p;
    }
    private VBox createBossPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("KRAKEN BOSS ARENA"); h.getStyleClass().add("section-title");
        Label lore = new Label("A colossal Kraken guards the ancient treasure. Click the pearl to damage the boss. Defeat it to earn rubies and a shell treasure reward. Each victory makes the next encounter stronger."); lore.setWrapText(true); lore.getStyleClass().add("subtitle");
        bossStatus = new Label(); bossStatus.getStyleClass().add("stat-value"); bossBar = new ProgressBar(0); bossBar.setMaxWidth(Double.MAX_VALUE);
        bossButton = new Button("⚔  CHALLENGE THE KRAKEN"); bossButton.getStyleClass().add("rebirth-button"); bossButton.setOnAction(e -> { messageLabel.setText("Keep clicking the glowing clam to damage the Kraken!"); });
        p.getChildren().addAll(h, lore, bossStatus, bossBar, bossButton); return p;
    }
    private VBox createKingdomPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("BUILD YOUR UNDERWATER EMPIRE"); h.getStyleClass().add("section-title");
        Label lore = new Label("Invest in Pearl Farms, Coral Castles, Ruby Mines and glowing Aquariums. Kingdom levels generate bonus shell income every second."); lore.setWrapText(true); lore.getStyleClass().add("subtitle");
        kingdomStatus = new Label(); kingdomStatus.getStyleClass().add("stat-value"); kingdomButton = new Button(); kingdomButton.getStyleClass().add("buy-button"); kingdomButton.setOnAction(e -> { if(state.upgradeKingdom()) messageLabel.setText("Kingdom upgraded! Your empire now generates more shells."); else messageLabel.setText("Not enough shells to expand your kingdom."); updateUI(); });
        p.getChildren().addAll(h, lore, kingdomStatus, kingdomButton); return p;
    }
    private VBox createQuestPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("DAILY OCEAN QUEST"); h.getStyleClass().add("section-title");
        Label lore = new Label("Complete 100 actions (manual or auto clicks) to claim a quest chest. Rewards: 1,500 shells and 2 emeralds. Progress is saved with your game."); lore.setWrapText(true); lore.getStyleClass().add("subtitle");
        questStatus = new Label(); questStatus.getStyleClass().add("stat-value"); questBar = new ProgressBar(0); questBar.setMaxWidth(Double.MAX_VALUE); questButton = new Button("🎁  CLAIM QUEST CHEST"); questButton.getStyleClass().add("buy-button"); questButton.setOnAction(e -> { if(state.claimQuest()) messageLabel.setText("Quest complete! +1,500 shells and +2 emeralds."); updateUI(); });
        p.getChildren().addAll(h, lore, questStatus, questBar, questButton); return p;
    }
    private VBox createSettingsPanel() {
        VBox p = new VBox(14); p.getStyleClass().add("glass-panel"); p.setPadding(new Insets(18));
        Label h = new Label("OCEAN AUDIO SETTINGS"); h.getStyleClass().add("section-title");
        Label note = new Label("Ambient music is generated for this game and plays locally. You can toggle it at any time."); note.setWrapText(true); note.getStyleClass().add("subtitle");
        musicButton = new Button("🎵  MUSIC: ON"); musicButton.getStyleClass().add("buy-button"); musicButton.setOnAction(e -> toggleMusic());
        p.getChildren().addAll(h, note, musicButton); return p;
    }
    private void startBackgroundMusic() {
        try { var url = getClass().getResource("/audio/ocean-ambient.wav"); if(url != null) { musicPlayer = new MediaPlayer(new Media(url.toExternalForm())); musicPlayer.setCycleCount(MediaPlayer.INDEFINITE); musicPlayer.setVolume(0.22); musicPlayer.play(); } } catch(Exception ex) { System.err.println("Audio unavailable: " + ex.getMessage()); }
    }
    private void toggleMusic() { if(musicPlayer == null) return; if(musicPlayer.getStatus() == MediaPlayer.Status.PLAYING) { musicPlayer.pause(); musicButton.setText("🔇  MUSIC: OFF"); } else { musicPlayer.play(); musicButton.setText("🎵  MUSIC: ON"); } }

    private ImageView createAnimatedClam() {
        Image spriteSheet = new Image(getClass().getResourceAsStream("/images/clam-animation-strip.png"));
        final double frameWidth = spriteSheet.getWidth() / 4.0;
        final double frameHeight = spriteSheet.getHeight();
        ImageView view = new ImageView(spriteSheet);
        view.setViewport(new javafx.geometry.Rectangle2D(0, 0, frameWidth, frameHeight));
        view.setFitWidth(190);
        view.setFitHeight(190);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        clamIdleTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> setClamFrame(1)),
                new KeyFrame(Duration.millis(420), e -> setClamFrame(2)),
                new KeyFrame(Duration.millis(840), e -> setClamFrame(1)),
                new KeyFrame(Duration.millis(1260), e -> setClamFrame(0)));
        clamIdleTimeline.setCycleCount(Animation.INDEFINITE);
        clamIdleTimeline.play();
        return view;
    }

    private void setClamFrame(int frame) {
        if (clamSprite == null) return;
        double frameWidth = clamSprite.getImage().getWidth() / 4.0;
        double frameHeight = clamSprite.getImage().getHeight();
        clamSprite.setViewport(new javafx.geometry.Rectangle2D(frame * frameWidth, 0, frameWidth, frameHeight));
    }

    private void playClamOpenAnimation() {
        if (clamIdleTimeline != null) clamIdleTimeline.pause();
        if (clamActionTimeline != null) clamActionTimeline.stop();
        // Do not stop or dispose background music when the clam is clicked.
        clamActionTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> setClamFrame(0)),
                new KeyFrame(Duration.millis(45), e -> setClamFrame(1)),
                new KeyFrame(Duration.millis(90), e -> setClamFrame(2)),
                new KeyFrame(Duration.millis(135), e -> setClamFrame(3)),
                new KeyFrame(Duration.millis(180), e -> setClamFrame(2)),
                new KeyFrame(Duration.millis(225), e -> setClamFrame(1)),
                new KeyFrame(Duration.millis(270), e -> setClamFrame(0)));
        clamActionTimeline.setOnFinished(e -> {
            if (clamIdleTimeline != null) clamIdleTimeline.playFromStart();
        });
        clamActionTimeline.playFromStart();
    }

    private void animateClick(boolean automatic) {
        playClamOpenAnimation();
        ScaleTransition scale = new ScaleTransition(Duration.millis(95), shellButton); scale.setFromX(1); scale.setFromY(1); scale.setToX(automatic ? 0.96 : 0.88); scale.setToY(automatic ? 0.96 : 0.88); scale.setAutoReverse(true); scale.setCycleCount(2); scale.play();
        Label floatText = new Label(automatic ? "+ SHELLS  ✦" : "+ PEARL SHELLS  ✨"); floatText.getStyleClass().add("float-text"); bubbleLayer.getChildren().add(floatText); floatText.setTranslateY(20);
        FadeTransition fade = new FadeTransition(Duration.millis(850), floatText); fade.setFromValue(1); fade.setToValue(0);
        TranslateTransition move = new TranslateTransition(Duration.millis(850), floatText); move.setByY(-95);
        ParallelTransition combo = new ParallelTransition(fade, move); combo.setOnFinished(e -> bubbleLayer.getChildren().remove(floatText)); combo.play();
        for (int i = 0; i < (automatic ? 1 : 3); i++) { Circle b = new Circle(4 + i * 2, Color.rgb(157, 235, 244, .55)); b.setTranslateX((i - 1) * 45); bubbleLayer.getChildren().add(b); TranslateTransition t = new TranslateTransition(Duration.millis(900 + i * 100), b); t.setByY(-110); t.setByX((i - 1) * 15); t.setOnFinished(e -> bubbleLayer.getChildren().remove(b)); t.play(); }
    }

    private void updateBackgroundAndTheme() {
        int world = state.getLevel();
        String[] files = {"sunlit-shores.jpg", "coral-paradise.jpg", "volcanic-abyss.jpg", "frozen-trench.jpg", "lost-atlantis.jpg"};
        if (backgroundView != null && world != lastWorld) {
            var url = getClass().getResource("/images/" + files[world]);
            if (url != null) { Image next = new Image(url.toExternalForm()); backgroundView.setImage(next); FadeTransition fade = new FadeTransition(Duration.millis(650), backgroundView); fade.setFromValue(.55); fade.setToValue(1); fade.play(); }
            lastWorld = world;
        }
        String theme = "";
        if (state.isEventActive()) {
            String name = state.getEventName();
            if (name.contains("TSUNAMI")) theme = "event-tsunami";
            else if (name.contains("RUBY")) theme = "event-ruby";
            else if (name.contains("EMERALD")) theme = "event-emerald";
            else if (name.contains("DIAMOND")) theme = "event-diamond";
        }
        if (!theme.equals(lastEventTheme) && gameRoot != null) {
            gameRoot.getStyleClass().removeAll("event-tsunami", "event-ruby", "event-emerald", "event-diamond");
            if (!theme.isEmpty()) gameRoot.getStyleClass().add(theme);
            lastEventTheme = theme;
        }
    }

    public void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override public void handle(long now) {
                if (lastUpdate == 0) { lastUpdate = now; return; }
                double seconds = (now - lastUpdate) / 1_000_000_000.0; lastUpdate = now;
                double delta = Math.min(seconds, .25);
                state.tick(delta);
                if (autoClickEnabled) { autoClickTimer += delta; while (autoClickTimer >= .32) { autoClickTimer -= .32; collectClick(true); } }
                saveTimer += seconds; if (saveTimer >= 5) { saveManager.save(state); saveTimer = 0; }
                updateUI();
            }
        };
        gameLoop.start();
    }

    private void updateUI() {
        if (shellsLabel == null) return;
        updateBackgroundAndTheme();
        shellsLabel.setText(NumberFormatter.format(state.getShells()));
        clickLabel.setText(NumberFormatter.format(state.getShellsPerClick() * state.getWorldMultiplier() * state.getEventMultiplier()));
        incomeLabel.setText(NumberFormatter.format(state.getShellsPerSecond() * state.getWorldMultiplier() * state.getEventMultiplier()) + "/s");
        levelLabel.setText(state.getLevelName());
        rebirthLabel.setText(String.format("%.2fx", state.getRebirthMultiplier() * state.getWorldMultiplier()));
        lifetimeLabel.setText(NumberFormatter.format(state.getLifetimeEarned()));
        rubyLabel.setText(Integer.toString(state.getRubies())); emeraldLabel.setText(Integer.toString(state.getEmeralds())); diamondLabel.setText(Integer.toString(state.getDiamonds()));
        worldTitle.setText(state.getWorldTheme()); levelBar.setProgress(state.getLevelProgress());
        Label info = (Label) ((VBox) levelBar.getParent()).getChildren().get(7);
        double next = state.getNextLevelRequirement(); info.setText(next < 0 ? "ALL WORLDS CONQUERED!" : "Lifetime: " + NumberFormatter.format(state.getLifetimeEarned()) + " / " + NumberFormatter.format(next));
        for (Upgrade u : state.getUpgrades()) u.refreshUi();
        eventTitle.setText(state.getEventName()); eventInfo.setText(state.getEventDescription());
        eventTimer.setText(state.isEventActive() ? "TIME LEFT: " + String.format("%.0f", state.getEventRemaining()) + "s • " + state.getEventDifficulty() + " • " + state.getEventProgress() + " / " + state.getEventGoal() : "A new event will emerge soon...");
        eventBar.setProgress(state.isEventActive() && state.getEventGoal() > 0 ? Math.min(1, (double) state.getEventProgress() / state.getEventGoal()) : 0);
        achievementSummary.setText(state.getAchievementCount() + " / 8 ACHIEVEMENTS UNLOCKED");
        if(petStatus!=null){petStatus.setText("Companion level: " + state.getPetLevel() + " • Production bonus: +" + (state.getPetLevel()*5) + "%");petButton.setText("🥚  HATCH COMPANION • " + (int)state.getPetCost() + " RUBIES");petButton.setDisable(state.getRubies()<state.getPetCost());}
        if(bossStatus!=null){bossStatus.setText("KRAKEN HP: " + NumberFormatter.format(state.getBossHp()) + " / " + NumberFormatter.format(state.getBossMaxHp()) + " • Victories: " + state.getBossDefeated());bossBar.setProgress(state.getBossHp()/state.getBossMaxHp());}
        if(kingdomStatus!=null){kingdomStatus.setText("Kingdom level: " + state.getBuildingLevel() + " • Bonus income: " + NumberFormatter.format(state.getBuildingLevel()*2.5) + " shells/sec");kingdomButton.setText("🏰  UPGRADE KINGDOM • " + NumberFormatter.format(state.getKingdomCost()) + " SHELLS");kingdomButton.setDisable(state.getShells()<state.getKingdomCost());}
        if(questStatus!=null){questStatus.setText("Quest progress: " + (int)state.getQuestProgress() + " / 100 • Chests claimed: " + state.getQuestClaims());questBar.setProgress(state.getQuestFraction());questButton.setDisable(state.getQuestProgress()<100);}

        for (int i = 0; i < achievementList.getChildren().size(); i++) { Label a = (Label) achievementList.getChildren().get(i); String[] names = state.getAchievementNames(); if (state.isAchievementUnlocked(i)) { a.setText("🏆  " + names[i] + " — UNLOCKED"); if (!a.getStyleClass().contains("achievement-unlocked")) a.getStyleClass().add("achievement-unlocked"); } else { a.setText("🔒  " + names[i] + " — LOCKED"); a.getStyleClass().remove("achievement-unlocked"); } }
        rebirthButton.setDisable(!state.canRebirth()); rebirthButton.setText(state.canRebirth() ? "REBIRTH • GAIN " + (int) (state.getRunEarned() / state.getRebirthRequirement()) + " POINT(S)" : "REBIRTH AT 10K RUN SHELLS");
        Label points = (Label) rebirthButton.getParent().getChildrenUnmodifiable().get(2); points.setText("AVAILABLE REBIRTH POINTS: " + state.getRebirthPoints() + " • OWNED: " + state.getRebirths());
        permanentButton.setText("UPGRADE PERMANENT MULTIPLIER • COST " + state.getPermanentUpgradeCost() + " RP • LEVEL " + state.getPermanentLevels()); permanentButton.setDisable(state.getRebirthPoints() < state.getPermanentUpgradeCost());
    }

    private void stopMusicSafely() {
        MediaPlayer player = musicPlayer;
        musicPlayer = null;
        if (player == null) return;
        try {
            player.setOnError(null);
            player.stop();
        } catch (RuntimeException ex) {
            // JavaFX can throw when the native media player failed to initialize.
            System.err.println("Audio stop skipped: " + ex.getMessage());
        }
        try {
            player.dispose();
        } catch (RuntimeException ex) {
            System.err.println("Audio cleanup skipped: " + ex.getMessage());
        }
    }

    public void saveAndStop() {
        if (gameLoop != null) gameLoop.stop();
        if (autoBlink != null) autoBlink.stop();
        if (clamIdleTimeline != null) clamIdleTimeline.stop();
        if (clamActionTimeline != null) clamActionTimeline.stop();
        stopMusicSafely();
        if (shellButton != null) shellButton.setOpacity(1.0);
        saveManager.save(state);
    }
}
