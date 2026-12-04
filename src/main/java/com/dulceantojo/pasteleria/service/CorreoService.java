package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Usuario;

public interface CorreoService {

    void enviarCorreoActivacion(Usuario usuario);
}
