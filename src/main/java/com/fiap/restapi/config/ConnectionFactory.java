package com.fiap.restapi.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionFactory {

    // ======= AJUSTE AQUI PARA O SEU AMBIENTE =======
    // Se seu Oracle usa SERVICE NAME use o formato com "/orcl"
    private static final String URL  = "jdbc:oracle:thin:@//oracle.fiap.com.br:1521/orcl";
    // Se usar SID, use em vez disso:
    // private static final String URL  = "jdbc:oracle:thin:@oracle.fiap.com.br:1521:orcl";

    private static final String USER = "RM555189";       // ex.: RM1234564
    private static final String PASS = "040506";    // ex.: 040506
    // ===============================================

    public static Connection getConnection() {
        if (URL == null || URL.isBlank()) {
            throw new RuntimeException("URL do Oracle não definida (ver ConnectionFactory).");
        }
        if (USER == null || USER.isBlank()) {
            throw new RuntimeException("Usuário do Oracle não definido (ver ConnectionFactory).");
        }
        if (PASS == null || PASS.isBlank()) {
            throw new RuntimeException("Senha do Oracle não definida (ver ConnectionFactory).");
        }

        try {
            Properties props = new Properties();
            props.setProperty("user", USER);
            props.setProperty("password", PASS);
            return DriverManager.getConnection(URL, props);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao abrir conexão Oracle: " + e.getMessage(), e);
        }
    }
}
