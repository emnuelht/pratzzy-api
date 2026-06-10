package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Exception.TooManyAttemptsException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serviço de rate limiting para proteger endpoints sensíveis
 * Previne ataques de brute force
 */
@Service
public class RateLimitService {

    // Armazena tentativas: chave = identificador (email/IP), valor = dados da
    // tentativa
    private final Map<String, AttemptRecord> attempts = new ConcurrentHashMap<>();

    // Configurações
    private static final int MAX_LOGIN_ATTEMPTS = 5; // Máximo de tentativas de login
    private static final int MAX_CODE_ATTEMPTS = 3; // Máximo de tentativas de validação de código
    private static final Duration LOCKOUT_DURATION = Duration.ofMinutes(15); // Duração do bloqueio
    private static final Duration CLEANUP_THRESHOLD = Duration.ofHours(1); // Tempo para limpeza de entradas antigas

    /**
     * Verifica e registra tentativa de login
     * 
     * @param identifier Email ou IP do usuário
     * @throws TooManyAttemptsException se exceder o limite
     */
    public void checkLoginAttempt(String identifier) {
        checkAttempt(identifier, MAX_LOGIN_ATTEMPTS, "login");
    }

    /**
     * Verifica e registra tentativa de validação de código
     * 
     * @param identifier ID do usuário
     * @throws TooManyAttemptsException se exceder o limite
     */
    public void checkCodeValidationAttempt(String identifier) {
        checkAttempt(identifier, MAX_CODE_ATTEMPTS, "code_validation");
    }

    /**
     * Reseta as tentativas após sucesso
     */
    public void resetAttempts(String identifier) {
        attempts.remove(identifier);
    }

    /**
     * Verifica se o usuário está bloqueado
     */
    public boolean isBlocked(String identifier) {
        AttemptRecord record = attempts.get(identifier);
        if (record == null) {
            return false;
        }

        // Verifica se ainda está no período de bloqueio
        if (record.isLocked()
                && Duration.between(record.getLastAttempt(), LocalDateTime.now()).compareTo(LOCKOUT_DURATION) < 0) {
            return true;
        }

        // Se passou o período de bloqueio, reseta
        if (Duration.between(record.getLastAttempt(), LocalDateTime.now()).compareTo(LOCKOUT_DURATION) >= 0) {
            attempts.remove(identifier);
        }

        return false;
    }

    /**
     * Método interno para verificar tentativas
     */
    private void checkAttempt(String identifier, int maxAttempts, String type) {
        cleanupOldEntries();

        // computeIfAbsent: se não existir a chave, cria um novo AttemptRecord
        AttemptRecord record = attempts.computeIfAbsent(identifier, k -> new AttemptRecord());

        // Verifica se está bloqueado
        if (record.isLocked()) {
            Duration timeSinceLock = Duration.between(record.getLastAttempt(), LocalDateTime.now());
            if (timeSinceLock.compareTo(LOCKOUT_DURATION) < 0) {
                long minutesRemaining = LOCKOUT_DURATION.minus(timeSinceLock).toMinutes();
                throw new TooManyAttemptsException(
                        String.format("Muitas tentativas. Tente novamente em %d minutos.", minutesRemaining));
            } else {
                // Período de bloqueio expirou
                record.reset();
            }
        }

        // Incrementa contador
        record.increment();

        // Verifica se excedeu o limite
        if (record.getCount() >= maxAttempts) {
            record.lock();
            throw new TooManyAttemptsException(
                    String.format("Muitas tentativas de %s. Tente novamente em %d minutos.",
                            type, LOCKOUT_DURATION.toMinutes()));
        }
    }

    /**
     * Remove entradas antigas para evitar vazamento de memória
     */
    private void cleanupOldEntries() {
        attempts.entrySet().removeIf(entry -> {
            Duration age = Duration.between(entry.getValue().getLastAttempt(), LocalDateTime.now());
            return age.compareTo(CLEANUP_THRESHOLD) > 0;
        });
    }

    /**
     * Classe interna para armazenar dados de tentativas
     */
    private static class AttemptRecord {
        private int count = 0;
        private LocalDateTime lastAttempt = LocalDateTime.now();
        private boolean locked = false;

        public void increment() {
            count++;
            lastAttempt = LocalDateTime.now();
        }

        public void lock() {
            locked = true;
        }

        public void reset() {
            count = 0;
            locked = false;
            lastAttempt = LocalDateTime.now();
        }

        public int getCount() {
            return count;
        }

        public LocalDateTime getLastAttempt() {
            return lastAttempt;
        }

        public boolean isLocked() {
            return locked;
        }
    }
}
