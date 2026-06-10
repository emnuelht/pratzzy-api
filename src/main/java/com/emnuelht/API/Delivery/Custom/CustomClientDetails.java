package com.emnuelht.API.Delivery.Custom;

import com.emnuelht.API.Delivery.Entity.ClientEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomClientDetails implements UserDetails {
    private final ClientEntity clientEntity;

    public CustomClientDetails(ClientEntity clientEntity) {
        this.clientEntity = clientEntity;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(() -> "ROLE_USER");
    }

    @Override
    public String getPassword() {
        return clientEntity.getPassword();
    }

    @Override
    public String getUsername() {
        return clientEntity.getEmail();
    }

    public ClientEntity getClientsEntity() {
        return clientEntity;
    }
}
