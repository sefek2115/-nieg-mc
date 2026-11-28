package pl.snieg;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Prosty plik config/snieg.properties - można zmieniać bez przebudowy moda (restart serwera). */
public final class SnowConfig {
	/** Przerwa między opadami (minuty, losowo z zakresu). */
	public static int gapMinMinutes = 30, gapMaxMinutes = 60;
	/** Maksymalny czas jednego opadu (minuty, losowo z zakresu). */
	public static int durationMinMinutes = 8, durationMaxMinutes = 15;
	/** Pierwszy opad po starcie serwera (minuty, losowo z zakresu). */
	public static int startMinMinutes = 3, startMaxMinutes = 10;
	/** Maksymalna liczba warstw śniegu (1-3). Śnieg nie ma kolizji, więc nie przeszkadza w chodzeniu. */
	public static int maxLayers = 2;
	/** Promień wokół gracza, w którym pojawia się śnieg (bloki). */
	public static int radius = 40;
	/** Ile prób ułożenia śniegu na gracza co 2 ticki. */
	public static int attempts = 4;
	/** Topnienie: średnio 1 na N losowych tików bloku (większe = wolniej). */
	public static int meltChance = 2;
	/** Czy deszcz ma być zamieniany na śnieg we wszystkich biomach z opadami. */
	public static boolean rainBecomesSnow = true;

	private SnowConfig() {}

	public static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("snieg.properties");
		Properties p = new Properties();
		if (Files.exists(file)) {
			try (InputStream in = Files.newInputStream(file)) {
				p.load(in);
			} catch (IOException ignored) {}
		}
		gapMinMinutes = geti(p, "gapMinMinutes", gapMinMinutes, 1, 1440);
		gapMaxMinutes = Math.max(gapMinMinutes, geti(p, "gapMaxMinutes", gapMaxMinutes, 1, 1440));
		durationMinMinutes = geti(p, "durationMinMinutes", durationMinMinutes, 1, 120);
		durationMaxMinutes = Math.max(durationMinMinutes, geti(p, "durationMaxMinutes", durationMaxMinutes, 1, 120));
		startMinMinutes = geti(p, "startMinMinutes", startMinMinutes, 1, 1440);
		startMaxMinutes = Math.max(startMinMinutes, geti(p, "startMaxMinutes", startMaxMinutes, 1, 1440));
		maxLayers = geti(p, "maxLayers", maxLayers, 1, 3);
		radius = geti(p, "radius", radius, 8, 96);
		attempts = geti(p, "attempts", attempts, 1, 32);
		meltChance = geti(p, "meltChance", meltChance, 1, 100);
		rainBecomesSnow = Boolean.parseBoolean(p.getProperty("rainBecomesSnow", String.valueOf(rainBecomesSnow)));

		Properties out = new Properties();
		out.setProperty("gapMinMinutes", String.valueOf(gapMinMinutes));
		out.setProperty("gapMaxMinutes", String.valueOf(gapMaxMinutes));
		out.setProperty("durationMinMinutes", String.valueOf(durationMinMinutes));
		out.setProperty("durationMaxMinutes", String.valueOf(durationMaxMinutes));
		out.setProperty("startMinMinutes", String.valueOf(startMinMinutes));
		out.setProperty("startMaxMinutes", String.valueOf(startMaxMinutes));
		out.setProperty("maxLayers", String.valueOf(maxLayers));
		out.setProperty("radius", String.valueOf(radius));
		out.setProperty("attempts", String.valueOf(attempts));
		out.setProperty("meltChance", String.valueOf(meltChance));
		out.setProperty("rainBecomesSnow", String.valueOf(rainBecomesSnow));
		try (OutputStream os = Files.newOutputStream(file)) {
			out.store(os, "Przyjemny Snieg - ustawienia (zmiany wchodza po restarcie serwera)");
		} catch (IOException ignored) {}
	}

	private static int geti(Properties p, String key, int def, int min, int max) {
		try {
			return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, String.valueOf(def)).trim())));
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
