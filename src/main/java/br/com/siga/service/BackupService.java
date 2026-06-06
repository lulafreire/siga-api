package br.com.siga.service;

import br.com.siga.config.SigaProperties;
import br.com.siga.dto.BackupResponse;
import br.com.siga.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Gerencia backups locais do banco SQLite.
 * A cópia para nuvem pode ser integrada futuramente (S3, Google Drive, etc.).
 */
@Service
public class BackupService {

    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final SigaProperties sigaProperties;

    public BackupService(SigaProperties sigaProperties) {
        this.sigaProperties = sigaProperties;
    }

    public BackupResponse criarBackupLocal() {
        if (!sigaProperties.getBackup().isEnabled()) {
            throw new BusinessException("Backup desabilitado", HttpStatus.SERVICE_UNAVAILABLE);
        }

        Path databasePath = Path.of(sigaProperties.getDatabase().getPath());
        if (!Files.exists(databasePath)) {
            throw new BusinessException("Banco de dados não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            Path backupDir = Path.of(sigaProperties.getBackup().getDirectory());
            Files.createDirectories(backupDir);

            String fileName = "siga_" + LocalDateTime.now().format(FILE_FORMAT) + ".db";
            Path backupPath = backupDir.resolve(fileName);

            Files.copy(databasePath, backupPath, StandardCopyOption.REPLACE_EXISTING);
            limparBackupsAntigos(backupDir);

            return new BackupResponse(
                    fileName,
                    backupPath.toAbsolutePath().toString(),
                    Files.size(backupPath),
                    LocalDateTime.now()
            );
        } catch (IOException ex) {
            throw new BusinessException("Falha ao criar backup: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public List<BackupResponse> listarBackupsLocais() {
        Path backupDir = Path.of(sigaProperties.getBackup().getDirectory());

        if (!Files.exists(backupDir)) {
            return List.of();
        }

        try (Stream<Path> files = Files.list(backupDir)) {
            return files
                    .filter(path -> path.toString().endsWith(".db"))
                    .map(this::toBackupResponse)
                    .sorted(Comparator.comparing(BackupResponse::criadoEm).reversed())
                    .toList();
        } catch (IOException ex) {
            throw new BusinessException("Falha ao listar backups", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public BackupResponse restaurarBackup(String arquivo) {
        Path backupDir = Path.of(sigaProperties.getBackup().getDirectory());
        Path backupPath = backupDir.resolve(arquivo).normalize();

        if (!backupPath.startsWith(backupDir.normalize()) || !Files.exists(backupPath)) {
            throw new BusinessException("Backup não encontrado", HttpStatus.NOT_FOUND);
        }

        Path databasePath = Path.of(sigaProperties.getDatabase().getPath());

        try {
            Files.createDirectories(databasePath.getParent());
            Files.copy(backupPath, databasePath, StandardCopyOption.REPLACE_EXISTING);

            return toBackupResponse(backupPath);
        } catch (IOException ex) {
            throw new BusinessException("Falha ao restaurar backup", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void limparBackupsAntigos(Path backupDir) throws IOException {
        int maxBackups = sigaProperties.getBackup().getMaxLocalBackups();

        try (Stream<Path> files = Files.list(backupDir)) {
            List<Path> backups = files
                    .filter(path -> path.toString().endsWith(".db"))
                    .sorted(Comparator.comparing(this::getLastModified).reversed())
                    .toList();

            for (int i = maxBackups; i < backups.size(); i++) {
                Files.deleteIfExists(backups.get(i));
            }
        }
    }

    private BackupResponse toBackupResponse(Path path) {
        try {
            return new BackupResponse(
                    path.getFileName().toString(),
                    path.toAbsolutePath().toString(),
                    Files.size(path),
                    LocalDateTime.ofInstant(
                            Files.getLastModifiedTime(path).toInstant(),
                            java.time.ZoneId.systemDefault()
                    )
            );
        } catch (IOException ex) {
            throw new BusinessException("Falha ao ler backup", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private java.time.Instant getLastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (IOException ex) {
            return java.time.Instant.EPOCH;
        }
    }
}
