package org.example;

import java.sql.*;
import java.util.*;

public class Babel {
	private Language lang;
	private HashMap<String, String> map;
	private Locale enLoc = new Locale("en", "UK");
	private Locale svLoc = new Locale("sv", "SE");
	private static Babel me = null;

	public enum Language {
		EN,
		SV,
	}

	private Babel(Language lang) {
		this.lang = lang;
	}

	public static Babel getInstance() {
		if (Babel.me == null)
			Babel.me = new Babel(Language.EN);
		return Babel.me;
	}

public void initialize(Connection conn) {
    try {
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM translations");
        try {
            this.map = new HashMap<>(69);
            while (rs.next())
                this.map.put(rs.getString("en_name"), rs.getString("sv_name"));
        } finally {
            rs.close();
        }
    } catch (SQLException e) {
        System.err.println("Error initializing Babel: " + e.getMessage());
        e.printStackTrace();
    } catch (Exception e) {
        System.err.println("Unexpected error in Babel.initialize: " + e.getMessage());
        e.printStackTrace();
    }
}

	public Language getLanguage() {
		return this.lang;
	}

	public void toggleLanguage() {
		this.lang = this.lang == Language.EN ? Language.SV : Language.EN;
	}

	public String T(String fmt, Object... args) {
		if (this.lang == Language.SV)
			fmt = map.getOrDefault(fmt, fmt);
		return String.format(this.lang == Language.SV ? this.svLoc : this.enLoc,
			fmt, args);
	}
}