package com.streaming.assinaturas.infrastructure.scheduling;

import com.streaming.assinaturas.domain.model.Assinatura;
import com.streaming.assinaturas.domain.port.in.RenovarAssinaturaUseCase;
import com.streaming.assinaturas.domain.port.out.AssinaturaRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduler para renovação automática de assinaturas.
 * Executa diariamente às 3h da manhã.
 * Usa ShedLock para garantir que apenas uma instância execute em ambientes distribuídos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.scheduling.renovacao.enabled", havingValue = "true", matchIfMissing = true)
public class AssinaturaRenovacaoScheduler {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final RenovarAssinaturaUseCase renovarAssinaturaUseCase;

    @Scheduled(cron = "${app.scheduling.renovacao.cron:0 0 3 * * ?}")
    @SchedulerLock(name = "renovacaoAssinaturas", lockAtLeastFor = "5m", lockAtMostFor = "30m")
    public void renovarAssinaturasVencidas() {
        log.info("Iniciando processo de renovação automática de assinaturas");

        LocalDate hoje = LocalDate.now();
        List<Assinatura> assinaturasParaRenovar = assinaturaRepository.buscarAssinaturasParaRenovar(hoje);

        log.info("Encontradas {} assinaturas para renovar", assinaturasParaRenovar.size());

        int sucesso = 0;
        int falhas = 0;

        for (Assinatura assinatura : assinaturasParaRenovar) {
            try {
                log.info("Renovando assinatura: {}", assinatura.getId());

                var command = new RenovarAssinaturaUseCase.RenovarAssinaturaCommand(assinatura.getId());
                renovarAssinaturaUseCase.executar(command);

                sucesso++;
                log.info("Assinatura renovada com sucesso: {}", assinatura.getId());

            } catch (Exception e) {
                falhas++;
                log.error("Erro ao renovar assinatura {}: {}",
                    assinatura.getId(), e.getMessage(), e);
            }
        }

        log.info("Processo de renovação finalizado. Sucesso: {}, Falhas: {}", sucesso, falhas);
    }
}
