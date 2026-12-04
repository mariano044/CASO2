package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.dto.RegistroForm;
import com.dulceantojo.pasteleria.dto.UsuarioEdicionForm;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {

    List<Usuario> listarTodos();

    List<Rol> listarRoles();

    Optional<Usuario> buscarPorId(Integer idUsuario);

    UsuarioEdicionForm construirFormularioEdicion(Usuario usuario);

    void actualizar(UsuarioEdicionForm formulario);

    void cambiarEstado(Integer idUsuario, String usernameActual);

    void eliminar(Integer idUsuario, String usernameActual);

    void registrar(RegistroForm formulario);

    void activarCuenta(String token);
}
