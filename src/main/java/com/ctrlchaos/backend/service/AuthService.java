package com.ctrlchaos.backend.service;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Usuario;
import com.ctrlchaos.backend.entity.Rol;
import com.ctrlchaos.backend.entity.Comuna;
import com.ctrlchaos.backend.repository.UsuarioRepository;
import com.ctrlchaos.backend.repository.RolRepository;
import com.ctrlchaos.backend.repository.ComunaRepository;
import com.ctrlchaos.backend.dto.LoginRequest;
import com.ctrlchaos.backend.dto.RegistroRequest;
import com.ctrlchaos.backend.dto.TokenDTO;
import com.ctrlchaos.backend.security.JwtService;
import com.ctrlchaos.backend.service.RefreshTokenService.Sesion;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ComunaRepository comunaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public ResultadoAuth registrar(RegistroRequest request) {

        String correo = request.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        validarContrasena(request.getContrasena());

        Rol rol = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Rol USUARIO no configurado"));

        Usuario usuario = new Usuario();

        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setCorreo(correo);

        usuario.setContrasena(
                passwordEncoder.encode(
                        request.getContrasena()));

        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());
        usuario.setActivo(true);
        usuario.setRol(rol);

        if (request.getComunaId() != null) {

            Comuna comuna = comunaRepository
                    .findById(request.getComunaId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Comuna no encontrada"));

            usuario.setComuna(comuna);
        }

        Usuario usuarioGuardado =
                usuarioRepository.save(usuario);

        return crearSesion(usuarioGuardado.getId());
    }

    @Transactional
    public ResultadoAuth login(LoginRequest request) {

        String correo = request.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        String contrasena = request.getContrasena();

        if (contrasena.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw credencialesInvalidas();
        }

        Usuario usuario = usuarioRepository
                .findByCorreo(correo)
                .orElseThrow(this::credencialesInvalidas);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {

            throw credencialesInvalidas();
        }

        if (!passwordEncoder.matches(
                contrasena, usuario.getContrasena())) {

            throw credencialesInvalidas();
        }

        return crearSesion(usuario.getId());
    }

    @Transactional
    public ResultadoAuth renovar(String refreshToken) {

        Sesion sesion =
                refreshTokenService.renovar(refreshToken);

        return generarRespuesta(sesion);
    }

    @Transactional
    public void cerrarSesion(String refreshToken) {

        refreshTokenService.revocar(refreshToken);
    }

    private ResultadoAuth crearSesion(Integer usuarioId) {

        Sesion sesion =
                refreshTokenService.emitir(usuarioId);

        return generarRespuesta(sesion);
    }

    private ResultadoAuth generarRespuesta(Sesion sesion) {

        Integer usuarioId = sesion.usuarioId();

        TokenDTO respuesta = new TokenDTO(
                jwtService.generarToken(usuarioId),
                "Bearer",
                jwtService.obtenerExpiracion(),
                usuarioService.buscarPorId(usuarioId)
        );

        return new ResultadoAuth(respuesta, sesion);
    }

    private void validarContrasena(String contrasena) {

        if (contrasena.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contrasena no puede superar los 72 bytes");
        }
    }

    private ResponseStatusException credencialesInvalidas() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Correo o contrasena incorrectos");
    }

    public record ResultadoAuth(
            TokenDTO respuesta,
            Sesion sesion
    ) {
    }
}