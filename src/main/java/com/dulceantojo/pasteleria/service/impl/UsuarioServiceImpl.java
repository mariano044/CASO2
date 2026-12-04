package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.dto.RegistroForm;
import com.dulceantojo.pasteleria.dto.UsuarioEdicionForm;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.repository.RolRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.service.CorreoService;
import com.dulceantojo.pasteleria.service.UsuarioService;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final String ROL_CLIENTE = "CLIENTE";
    private static final int LONGITUD_MINIMA_CLAVE = 8;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder codificadorClave;
    private final CorreoService correoService;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PasswordEncoder codificadorClave,
                              CorreoService correoService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.codificadorClave = codificadorClave;
        this.correoService = correoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll(Sort.by("username"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll(Sort.by("nombre"));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Override
    public UsuarioEdicionForm construirFormularioEdicion(Usuario usuario) {
        UsuarioEdicionForm formulario = new UsuarioEdicionForm();
        formulario.setIdUsuario(usuario.getIdUsuario());
        formulario.setUsername(usuario.getUsername());
        formulario.setNombre(usuario.getNombre());
        formulario.setApellidos(usuario.getApellidos());
        formulario.setCorreo(usuario.getCorreo());
        formulario.setActivo(usuario.isActivo());
        usuario.getRoles().forEach(rol -> formulario.getIdsRoles().add(rol.getIdRol()));
        return formulario;
    }

    @Override
    @Transactional
    public void actualizar(UsuarioEdicionForm formulario) {
        Usuario usuario = usuarioRepository.findById(formulario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));
        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(formulario.getCorreo(), usuario.getIdUsuario())) {
            throw new ReglaNegocioException("Ese correo ya pertenece a otro usuario.");
        }
        if (formulario.getIdsRoles() == null || formulario.getIdsRoles().isEmpty()) {
            throw new ReglaNegocioException("Debe asignar al menos un rol.");
        }
        String nuevaClave = formulario.getNuevaPassword();
        if (nuevaClave != null && !nuevaClave.isBlank()) {
            if (nuevaClave.length() < LONGITUD_MINIMA_CLAVE) {
                throw new ReglaNegocioException("La nueva contraseña debe tener al menos 8 caracteres.");
            }
            usuario.setPassword(codificadorClave.encode(nuevaClave));
        }
        Set<Rol> roles = new HashSet<>(rolRepository.findAllById(formulario.getIdsRoles()));
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setCorreo(formulario.getCorreo());
        usuario.setActivo(formulario.isActivo());
        usuario.setRoles(roles);
        usuarioRepository.saveAndFlush(usuario);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer idUsuario, String usernameActual) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));
        if (usuario.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta.");
        }
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer idUsuario, String usernameActual) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));
        if (usuario.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puede eliminar su propia cuenta.");
        }
        usuarioRepository.delete(usuario);
        usuarioRepository.flush();
    }

    @Override
    @Transactional
    public void registrar(RegistroForm formulario) {
        if (usuarioRepository.existsByUsername(formulario.getUsername())) {
            throw new ReglaNegocioException("El nombre de usuario ya está en uso.");
        }
        if (usuarioRepository.existsByCorreo(formulario.getCorreo())) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo.");
        }
        Rol rolCliente = rolRepository.findByNombre(ROL_CLIENTE)
                .orElseThrow(() -> new ReglaNegocioException("El rol CLIENTE no está configurado."));

        Usuario usuario = new Usuario();
        usuario.setUsername(formulario.getUsername());
        usuario.setPassword(codificadorClave.encode(formulario.getPassword()));
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setCorreo(formulario.getCorreo());
        usuario.setActivo(false);
        usuario.setTokenActivacion(UUID.randomUUID().toString().replace("-", ""));
        usuario.getRoles().add(rolCliente);
        usuarioRepository.saveAndFlush(usuario);

        // Si el correo falla se lanza ReglaNegocioException y todo el registro se revierte.
        correoService.enviarCorreoActivacion(usuario);
    }

    @Override
    @Transactional
    public void activarCuenta(String token) {
        Usuario usuario = usuarioRepository.findByTokenActivacion(token)
                .orElseThrow(() -> new ReglaNegocioException("El enlace de activación no es válido o ya fue usado."));
        usuario.setActivo(true);
        usuario.setTokenActivacion(null);
        usuarioRepository.save(usuario);
    }
}
