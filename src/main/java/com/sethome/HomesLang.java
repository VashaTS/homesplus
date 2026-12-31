package com.sethome;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-side translations for Homes+.
 *
 * <p>Dedicated servers cannot rely on vanilla clients having this mod, so
 * {@link Component#translatable(String)} would show a raw key. Fabric already
 * loads {@code assets/sethome/lang/en_us.json} into the server language map.
 * This loader also reads every bundled language ({@code zh_cn}, {@code de_de},
 * {@code fr_fr}) and resolves messages with the player's client locale from
 * {@link ServerPlayer#clientInformation()}. The resolved text is sent as a
 * literal component, so a vanilla client still sees readable chat: Chinese,
 * German, or French when the client locale matches those languages, otherwise
 * English.
 */
public final class HomesLang {
	public static final String DEFAULT_LANGUAGE = "en_us";
	public static final String CHINESE_LANGUAGE = "zh_cn";
	public static final String GERMAN_LANGUAGE = "de_de";
	public static final String FRENCH_LANGUAGE = "fr_fr";

	private static final String[] BUNDLED_LANGUAGES = {
		DEFAULT_LANGUAGE, CHINESE_LANGUAGE, GERMAN_LANGUAGE, FRENCH_LANGUAGE
	};
	private static final Map<String, Map<String, String>> LANGUAGES = new ConcurrentHashMap<>();
	private static volatile boolean loaded;

	private HomesLang() {
	}

	public static synchronized void load() {
		if (loaded) {
			return;
		}
		for (String language : BUNDLED_LANGUAGES) {
			LANGUAGES.put(language, readLanguage(language));
		}
		loaded = true;
	}

	public static String languageOf(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return DEFAULT_LANGUAGE;
		}
		return normalize(player.clientInformation().language());
	}

	public static String languageOf(ServerPlayer player) {
		if (player == null) {
			return DEFAULT_LANGUAGE;
		}
		return normalize(player.clientInformation().language());
	}

	public static MutableComponent component(CommandSourceStack source, String key, Object... args) {
		return Component.literal(translate(languageOf(source), key, args));
	}

	public static MutableComponent component(String language, String key, Object... args) {
		return Component.literal(translate(language, key, args));
	}

	public static String translate(CommandSourceStack source, String key, Object... args) {
		return translate(languageOf(source), key, args);
	}

	public static String translate(String language, String key, Object... args) {
		load();
		String pattern = lookup(normalize(language), key);
		if (args == null || args.length == 0) {
			return pattern;
		}
		try {
			return String.format(Locale.ROOT, pattern, args);
		} catch (RuntimeException e) {
			SethomeConfig.LOGGER.warn("Could not format translation {} for {}", key, language, e);
			return pattern;
		}
	}

	public static String dimensionName(CommandSourceStack source, String dimId) {
		return dimensionName(languageOf(source), dimId);
	}

	public static String dimensionName(String language, String dimId) {
		return switch (dimId) {
			case "minecraft:overworld" -> translate(language, "sethome.dimension.overworld");
			case "minecraft:the_nether" -> translate(language, "sethome.dimension.nether");
			case "minecraft:the_end" -> translate(language, "sethome.dimension.the_end");
			default -> dimId;
		};
	}

	public static Set<String> keys(String language) {
		load();
		Map<String, String> table = LANGUAGES.get(normalize(language));
		return table == null ? Set.of() : Collections.unmodifiableSet(table.keySet());
	}

	public static boolean has(String language, String key) {
		load();
		Map<String, String> table = LANGUAGES.get(normalize(language));
		return table != null && table.containsKey(key);
	}

	static String normalize(String language) {
		load();
		if (language == null || language.isBlank()) {
			return DEFAULT_LANGUAGE;
		}
		String normalized = language.trim().toLowerCase(Locale.ROOT).replace('-', '_');
		if (LANGUAGES.containsKey(normalized)) {
			return normalized;
		}
		if ("zh".equals(normalized) || "zh_hans".equals(normalized) || "zh_sg".equals(normalized)) {
			return CHINESE_LANGUAGE;
		}
		if ("de".equals(normalized) || normalized.startsWith("de_")) {
			return GERMAN_LANGUAGE;
		}
		if ("fr".equals(normalized) || normalized.startsWith("fr_")) {
			return FRENCH_LANGUAGE;
		}
		return DEFAULT_LANGUAGE;
	}

	private static String lookup(String language, String key) {
		Map<String, String> table = LANGUAGES.get(language);
		if (table != null) {
			String value = table.get(key);
			if (value != null) {
				return value;
			}
		}
		Map<String, String> english = LANGUAGES.get(DEFAULT_LANGUAGE);
		if (english != null) {
			String fallback = english.get(key);
			if (fallback != null) {
				return fallback;
			}
		}
		if (Language.getInstance().has(key)) {
			return Language.getInstance().getOrDefault(key);
		}
		return key;
	}

	private static Map<String, String> readLanguage(String language) {
		String path = "/assets/sethome/lang/" + language + ".json";
		try (InputStream stream = HomesLang.class.getResourceAsStream(path)) {
			if (stream == null) {
				SethomeConfig.LOGGER.error("Missing Homes+ language file {}", path);
				return Map.of();
			}
			JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
			Map<String, String> table = new LinkedHashMap<>();
			for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
				if (entry.getValue().isJsonPrimitive()) {
					table.put(entry.getKey(), entry.getValue().getAsString());
				}
			}
			return Collections.unmodifiableMap(table);
		} catch (IOException | RuntimeException e) {
			SethomeConfig.LOGGER.error("Could not read Homes+ language file {}", path, e);
			return Map.of();
		}
	}
}
