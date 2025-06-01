package org.example;

import java.sql.*;
import java.util.*;

public class Babel {
	private static Language lang = Language.EN;
	private static HashMap<String, String> map;
	private static final Locale enLoc = new Locale("en", "UK");
	private static final Locale svLoc = new Locale("sv", "SE");
	public enum Language {
		EN, SV;

		public Language other() {
			return switch (this) {
				case EN -> SV;
				case SV -> EN;
			};
		}

		public String toString() {
			return switch (this) {
				case EN -> "English";
				case SV -> "Svenska";
			};
		}
	}

	private Babel() {}

	public static void initialize(Connection conn) throws SQLException {
		ResultSet rs = conn
			.createStatement()
			.executeQuery("SELECT * FROM translations");
		try {
			map = new HashMap<>(69);
			while (rs.next())
				map.put(rs.getString("en_name"), rs.getString("sv_name"));
		} finally {
			rs.close();
		}
	}

	public static Language language() {
		return lang;
	}

	public static Locale locale() {
		return lang == Language.SV ? svLoc : enLoc;
	}

	public static void toggle() {
		lang = lang.other();
	}

	public static String $(String fmt, Object... args) {

		if (map == null) {
			throw new IllegalStateException("Babel not initialized. Call Babel.initialize(conn) first.");
		}
		if (!map.containsKey(fmt))
			System.err.printf("Missing translation for ‘%s’.\n", fmt);
		if (lang == Language.SV)
			fmt = map.getOrDefault(fmt, fmt);
		return String.format(lang == Language.SV ? svLoc : enLoc, fmt, args);
	}
}