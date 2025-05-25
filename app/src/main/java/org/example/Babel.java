package org.example;

import java.sql.*;
import java.util.*;

public class Babel {
	private static Language lang = Language.EN;
	private static HashMap<String, String> map;
	private static final Locale enLoc = Locale.of("en", "UK");
	private static final Locale svLoc = Locale.of("sv", "SE");

	public enum Language {
		EN,
		SV,
	}

	private Babel() {}

	public static void initialize(Connection conn) throws SQLException {
		ResultSet rs = conn
			.createStatement()
			.executeQuery("SELECT * FROM translations");
		try {
			Babel.map = new HashMap<>(69);
			while (rs.next())
				Babel.map.put(rs.getString("en_name"), rs.getString("sv_name"));
		} finally {
			rs.close();
		}
	}

	public static Language language() {
		return Babel.lang;
	}

	public static void toggle() {
		Babel.lang = Babel.lang == Language.EN
			? Language.SV : Language.EN;
	}

	public static String $(String fmt, Object... args) {
		if (Babel.lang == Language.SV)
			fmt = map.getOrDefault(fmt, fmt);
		return String.format(
			Babel.lang == Language.SV ? Babel.svLoc : Babel.enLoc,
			fmt, args);
	}
}