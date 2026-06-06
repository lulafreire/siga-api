package br.com.siga.controller;

import br.com.siga.dto.BackupResponse;
import br.com.siga.service.BackupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/backup")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @PostMapping
    public ResponseEntity<BackupResponse> criar() {
        return ResponseEntity.status(HttpStatus.CREATED).body(backupService.criarBackupLocal());
    }

    @GetMapping
    public ResponseEntity<List<BackupResponse>> listar() {
        return ResponseEntity.ok(backupService.listarBackupsLocais());
    }

    @PostMapping("/restaurar/{arquivo}")
    public ResponseEntity<BackupResponse> restaurar(@PathVariable String arquivo) {
        return ResponseEntity.ok(backupService.restaurarBackup(arquivo));
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> info() {
        return ResponseEntity.ok(Map.of(
                "mensagem", "Backups locais disponíveis. Integração com nuvem pode ser adicionada futuramente.",
                "formato", "Cópia do arquivo SQLite em ./data/backups/"
        ));
    }
}
