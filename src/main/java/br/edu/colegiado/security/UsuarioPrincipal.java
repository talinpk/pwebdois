package br.edu.colegiado.security;

import br.edu.colegiado.domain.enums.Perfil;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * UserDetails unificado para Aluno ou Professor (RBAC).
 */
public class UsuarioPrincipal implements UserDetails {

    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;
    private final Long entityId;
    private final String tipo; // "ALUNO" ou "PROFESSOR"

    public UsuarioPrincipal(String username, String password, Collection<Perfil> perfis, Long entityId, String tipo) {
        this.username = username;
        this.password = password;
        this.authorities = perfis.stream()
                .map(p -> new SimpleGrantedAuthority(p.name()))
                .collect(Collectors.toList());
        this.entityId = entityId;
        this.tipo = tipo;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getTipo() {
        return tipo;
    }

    public boolean isAluno() {
        return "ALUNO".equals(tipo);
    }

    public boolean isProfessor() {
        return "PROFESSOR".equals(tipo);
    }
}
