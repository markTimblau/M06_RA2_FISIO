package com.fisiofino.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/****AQUESTA CLASSE DEFINEIX LA CONNEXIÓ I EL DATASOURCE */
public class Connexio {

    /************** S'HA D'IMPLEMENTAR TOT INCLOSES LES FUNCIONS
                  DEFINIDES A SOTA        ********************/

    private static HikariDataSource pool;

    public static void iniciaConnexio () throws IOException {
        Properties propietats = new Properties();
        InputStream recurs = Connexio.class.getResourceAsStream("/conn.properties");
        if (recurs == null) {
            throw new IOException("No s'ha trobat conn.properties als recursos de l'aplicació");
        }
        try (InputStreamReader lector = new InputStreamReader(recurs, StandardCharsets.UTF_8)) {
            propietats.load(lector);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(propietats.getProperty("DB_URL"));
        config.setUsername(propietats.getProperty("DB_USER"));
        config.setPassword(propietats.getProperty("DB_PASSWORD"));
        config.setMaximumPoolSize(
                Integer.parseInt(propietats.getProperty("DB_MAX_POOL", "5")));

        pool = new HikariDataSource(config);
    }

    public static Connection obtenirConnexio() throws SQLException {
        if (pool == null) {
            throw new IllegalStateException("Cal iniciar la connexió abans d'obtenir-ne una");
        }
        return pool.getConnection();
    }


    public static void tancaConnexio () {
        if (pool != null) {
            pool.close();
            pool = null;
        }
    }

}
