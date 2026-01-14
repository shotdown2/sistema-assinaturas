package com.streaming.assinaturas.domain.port.out;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Port de saída para distributed lock.
 * Usado para garantir exclusividade em operações críticas distribuídas.
 */
public interface DistributedLockPort {

    /**
     * Executa uma ação com lock distribuído.
     *
     * @param lockKey Chave do lock
     * @param waitTime Tempo máximo de espera para obter o lock
     * @param leaseTime Tempo máximo que o lock será mantido
     * @param action Ação a ser executada com o lock
     * @return true se conseguiu obter o lock e executar a ação, false caso contrário
     */
    boolean executeWithLock(
        String lockKey,
        Duration waitTime,
        Duration leaseTime,
        Runnable action
    );

    /**
     * Executa uma ação com lock distribuído e retorna um resultado.
     *
     * @param lockKey Chave do lock
     * @param waitTime Tempo máximo de espera para obter o lock
     * @param leaseTime Tempo máximo que o lock será mantido
     * @param action Ação a ser executada com o lock
     * @return Resultado da ação ou null se não conseguiu obter o lock
     */
    <T> T executeWithLock(
        String lockKey,
        Duration waitTime,
        Duration leaseTime,
        Supplier<T> action
    );

    /**
     * Tenta obter um lock.
     *
     * @param lockKey Chave do lock
     * @param waitTime Tempo máximo de espera
     * @param leaseTime Tempo máximo que o lock será mantido
     * @return true se conseguiu obter o lock, false caso contrário
     */
    boolean tryLock(String lockKey, Duration waitTime, Duration leaseTime);

    /**
     * Libera um lock.
     *
     * @param lockKey Chave do lock
     */
    void unlock(String lockKey);
}
