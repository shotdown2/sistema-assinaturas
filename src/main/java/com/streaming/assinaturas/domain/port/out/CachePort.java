package com.streaming.assinaturas.domain.port.out;

import java.time.Duration;
import java.util.Optional;

/**
 * Port de saída para operações de cache.
 */
public interface CachePort {

    /**
     * Armazena um valor no cache com TTL padrão.
     *
     * @param key Chave do cache
     * @param value Valor a ser armazenado
     */
    void put(String key, Object value);

    /**
     * Armazena um valor no cache com TTL customizado.
     *
     * @param key Chave do cache
     * @param value Valor a ser armazenado
     * @param ttl Tempo de vida do cache
     */
    void put(String key, Object value, Duration ttl);

    /**
     * Recupera um valor do cache.
     *
     * @param key Chave do cache
     * @param type Tipo do objeto
     * @return Optional com o valor ou vazio se não encontrado
     */
    <T> Optional<T> get(String key, Class<T> type);

    /**
     * Remove um valor do cache.
     *
     * @param key Chave a ser removida
     */
    void evict(String key);

    /**
     * Remove todos os valores do cache com um prefixo.
     *
     * @param prefix Prefixo das chaves
     */
    void evictByPrefix(String prefix);

    /**
     * Verifica se uma chave existe no cache.
     *
     * @param key Chave a ser verificada
     * @return true se existe, false caso contrário
     */
    boolean exists(String key);

    /**
     * Limpa todo o cache.
     */
    void clear();
}
