package br.com.siga.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siga")
public class SigaProperties {

    private final Database database = new Database();
    private final Backup backup = new Backup();
    private final Jwt jwt = new Jwt();
    private final Admin admin = new Admin();

    public Database getDatabase() {
        return database;
    }

    public Backup getBackup() {
        return backup;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Admin getAdmin() {
        return admin;
    }

    public static class Database {
        private String path = "./data/siga.db";

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }

    public static class Backup {
        private boolean enabled = true;
        private String directory = "./data/backups";
        private int maxLocalBackups = 10;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getDirectory() {
            return directory;
        }

        public void setDirectory(String directory) {
            this.directory = directory;
        }

        public int getMaxLocalBackups() {
            return maxLocalBackups;
        }

        public void setMaxLocalBackups(int maxLocalBackups) {
            this.maxLocalBackups = maxLocalBackups;
        }
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }

    public static class Admin {
        private String email;
        private String password;
        private String nome;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }
    }
}
