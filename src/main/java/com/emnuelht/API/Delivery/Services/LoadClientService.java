package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.SHA256Util;
import com.emnuelht.API.Delivery.Custom.CustomClientDetails;
import com.emnuelht.API.Delivery.Entity.ClientEntity;
import com.emnuelht.API.Delivery.Repository.ClientRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class LoadClientService implements UserDetailsService {
    // Repository
    private final ClientRepository clientRepository;
    // Util
    private final SHA256Util sha256Util;

    private static final Logger logger = LoggerFactory.getLogger(LoadClientService.class);

    public LoadClientService(
            ClientRepository clientRepository,
            SHA256Util sha256Util
    ) {
        this.clientRepository = clientRepository;
        this.sha256Util = sha256Util;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
        String emailHash = "[NECO]";
        try {
            emailHash = sha256Util.generateHash(email);
        } catch (Exception e) {
            logger.warn("Falha ao gerar hash do email para autenticação de cliente: {}", e.getMessage());
        }
        ClientEntity client = clientRepository.findByEmailHash(emailHash)
                .orElseThrow(() -> new UsernameNotFoundException("Cliente não encontrado com o email: " + email));
        return new CustomClientDetails(client);
    }
}
