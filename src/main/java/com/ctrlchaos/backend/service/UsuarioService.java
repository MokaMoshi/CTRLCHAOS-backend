package com.ctrlchaos.backend.service;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Usuario;
import com.ctrlchaos.backend.entity.Comuna;
import com.ctrlchaos.backend.repository.UsuarioRepository;
import com.ctrlchaos.backend.repository.ComunaRepository;
import com.ctrlchaos.backend.dto.UsuarioDTO;
import com.ctrlchaos.backend.dto.UsuarioRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ComunaRepository comunaRepository;

    public List<UsuarioDTO> listar() {

        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public UsuarioDTO buscarPorId(Integer id) {

        return convertirDTO(obtenerUsuario(id));
    }

    public UsuarioDTO buscarPorCorreo(String correo) {

        Usuario usuario = usuarioRepository
                .findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));

        return convertirDTO(usuario);
    }

    @Transactional
    public UsuarioDTO actualizar(
            Integer id, UsuarioRequest request) {

        Usuario usuario = obtenerUsuario(id);

        String correo = request.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!usuario.getCorreo().equals(correo)
                && usuarioRepository.existsByCorreo(correo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya se encuentra registrado");
        }

        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCorreo(correo);
        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());

        if (request.getComunaId() != null) {
            usuario.setComuna(
                    obtenerComuna(request.getComunaId()));
        } else {
            usuario.setComuna(null);
        }

        return convertirDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Integer id) {

        Usuario usuario = obtenerUsuario(id);

        validarCuentaCliente(usuario);

        usuario.setActivo(false);

        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioDTO reactivar(Integer id) {

        Usuario usuario = obtenerUsuario(id);

        validarCuentaCliente(usuario);

        usuario.setActivo(true);

        return convertirDTO(usuarioRepository.save(usuario));
    }

    private void validarCuentaCliente(Usuario usuario) {

        if (!"USUARIO".equals(usuario.getRol().getNombre())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No se puede modificar el estado de una cuenta administrativa");
        }
    }

    private Usuario obtenerUsuario(Integer id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
    }

    private Comuna obtenerComuna(Integer id) {

        return comunaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comuna no encontrada"));
    }

    private UsuarioDTO convertirDTO(Usuario usuario) {

        Comuna comuna = usuario.getComuna();

        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                usuario.getActivo(),
                usuario.getRol().getId(),
                usuario.getRol().getNombre(),
                comuna != null ? comuna.getId() : null,
                comuna != null ? comuna.getNombre() : null,
                comuna != null ? comuna.getRegion().getId() : null,
                comuna != null ? comuna.getRegion().getNombre() : null
        );
    }
}