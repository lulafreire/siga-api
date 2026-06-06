package br.com.siga.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource(SigaProperties sigaProperties) throws IOException {
        Path databasePath = Path.of(sigaProperties.getDatabase().getPath()).toAbsolutePath().normalize();

        if (databasePath.getParent() != null) {
            Files.createDirectories(databasePath.getParent());
        }
        Files.createDirectories(Path.of(sigaProperties.getBackup().getDirectory()));

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:sqlite:" + databasePath);
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setMaximumPoolSize(1);
        return dataSource;
    }
}
