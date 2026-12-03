package com.punchylegacy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple JSON config stored in config/punchy_legacy.json.
 * Every multiplier: 0 = off, 1 = default strength, 2 = double.
 */
public class PunchyConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static PunchyConfig instance = new PunchyConfig();

	public boolean enabled = true;

	/** Global multiplier applied on top of everything. */
	public float intensity = 1.0f;

	public float attack = 1.0f;
	public float walk = 1.0f;
	public float sprint = 1.0f;
	public float idle = 1.0f;
	public float look = 1.0f;
	public float air = 1.0f;
	public float equip = 1.0f;
	public float climb = 1.0f;
	public float swim = 1.0f;

	/** How much of the vanilla swing animation stays (0 = fully replaced by the punch). */
	public float vanillaSwingScale = 0.35f;

	public static PunchyConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("punchy_legacy.json");
	}

	public static void load() {
		Path p = path();
		if (Files.exists(p)) {
			try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
				PunchyConfig loaded = GSON.fromJson(r, PunchyConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (Exception e) {
				System.err.println("[Punchy Legacy] Could not read config, using defaults: " + e);
			}
		}
		save();
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
			GSON.toJson(instance, w);
		} catch (IOException e) {
			System.err.println("[Punchy Legacy] Could not write config: " + e);
		}
	}
}
