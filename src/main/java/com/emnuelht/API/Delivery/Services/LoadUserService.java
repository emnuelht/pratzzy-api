package com.emnuelht.API.Delivery.Services;

import com.emnuelht.API.Delivery.Component.SHA256Util;
import com.emnuelht.API.Delivery.Custom.CustomUserDetails;
import com.emnuelht.API.Delivery.Entity.UserEntity;
import com.emnuelht.API.Delivery.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class LoadUserService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SHA256Util sha256Util;

    private static final Logger logger = LoggerFactory.getLogger(LoadUserService.class);

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String emailHash = "[NECO]";
        try {
            emailHash = sha256Util.generateHash(email);
        } catch (Exception e) {
            logger.warn("Falha ao gerar hash do email para autenticação: {}", e.getMessage());
        }
        UserEntity user = userRepository.findByEmailHash(emailHash)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com o email: " + email));
        return new CustomUserDetails(user);
    }
}
