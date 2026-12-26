package application;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GameState {
	public static long rebirth_count = 0L;
	public static List<Upgrades> upgrades = Main.setInitialState();
	public static Map<Currency, Long> wallet = new EnumMap<>(Currency.class); // holds currencies
	public static long luck;
	public static Map<Currency, Long> income = new EnumMap<>(Currency.class); // holds passive incomes
	public static long shellsPerClick = 1;
}
