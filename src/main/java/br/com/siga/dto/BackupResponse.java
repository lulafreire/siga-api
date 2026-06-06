package br.com.siga.dto;

import java.time.LocalDateTime;

public record BackupResponse(
        String arquivo,
        String caminho,
        long tamanhoBytes,
        LocalDateTime criadoEm
) {
}
