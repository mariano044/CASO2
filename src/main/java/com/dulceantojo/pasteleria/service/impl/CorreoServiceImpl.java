package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.CorreoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoServiceImpl implements CorreoService {

    private static final Logger REGISTRO = LoggerFactory.getLogger(CorreoServiceImpl.class);

    private final JavaMailSender enviadorCorreo;
    private final String urlBase;
    private final String remitente;

    public CorreoServiceImpl(JavaMailSender enviadorCorreo,
                             @Value("${app.url-base}") String urlBase,
                             @Value("${app.correo.remitente}") String remitente) {
        this.enviadorCorreo = enviadorCorreo;
        this.urlBase = urlBase;
        this.remitente = remitente;
    }

    @Override
    public void enviarCorreoActivacion(Usuario usuario) {
        String enlace = urlBase + "/registro/activar?token=" + usuario.getTokenActivacion();

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(usuario.getCorreo());
        mensaje.setSubject("Active su cuenta en Dulce Antojo");
        mensaje.setText("Hola " + usuario.getNombre() + ",\n\n"
                + "Gracias por registrarse en Dulce Antojo. Para activar su cuenta abra el siguiente enlace:\n\n"
                + enlace + "\n\n"
                + "Si usted no solicitó este registro, ignore este mensaje.");
        try {
            enviadorCorreo.send(mensaje);
        } catch (MailException e) {
            REGISTRO.error("No se pudo enviar el correo de activación a {}", usuario.getCorreo(), e);
            throw new ReglaNegocioException(
                    "No se pudo enviar el correo de activación. Verifique la configuración SMTP e intente de nuevo.");
        }
    }
}
