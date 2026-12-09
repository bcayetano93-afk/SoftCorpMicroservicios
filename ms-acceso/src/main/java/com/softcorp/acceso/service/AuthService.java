package com.softcorp.acceso.service;

import com.softcorp.acceso.auditoria.AuditoriaService;
import com.softcorp.acceso.dto.AuthResponseDTO;
import com.softcorp.acceso.dto.LoginRequestDTO;
import com.softcorp.acceso.dto.ModuloDTO;
import com.softcorp.acceso.dto.PerfilResponseDTO;
import com.softcorp.acceso.dto.PersonaRequest;
import com.softcorp.acceso.dto.RegisterRequestDTO;
import com.softcorp.acceso.model.Persona;
import com.softcorp.acceso.model.Rol;
import com.softcorp.acceso.model.Usuario;
import com.softcorp.acceso.repository.ModuloRepository;
import com.softcorp.acceso.repository.PersonaRepository;
import com.softcorp.acceso.repository.RolRepository;
import com.softcorp.acceso.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final ModuloRepository moduloRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditoriaService auditoriaService;

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String username = request.getUsername().trim().toLowerCase();
        if (usuarioRepository.existsByUsername(username))
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");

        PersonaRequest personaDTO = request.getPersona();
        if (personaRepository.existsByNumDocumento(personaDTO.getNumDocumento()))
            throw new IllegalArgumentException("Ya existe una persona con ese número de documento");

        Rol rol = rolRepository.findByCodigo(request.getCodigoRol().trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Rol no válido. Use JEFE, TECNICO o SISTEMAS"));

        Persona persona = personaRepository.save(PersonaRequest.toEntity(personaDTO));

        Usuario usuario = Usuario.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .persona(persona)
                .rol(rol)
                .build();
        usuario = usuarioRepository.save(usuario);

        // Ambos eventos quedan correlacionados con el mismo id_interaccion generado por AuditoriaInterceptor
        auditoriaService.registrarCreacion("public", "persona", persona.getIdPersona().toString(), "Acceso");
        auditoriaService.registrarCreacion("public", "usuario", usuario.getId().toString(), "Acceso");

        return crearRespuesta(usuario);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByUsername(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash()))
            throw new BadCredentialsException("Usuario o contraseña incorrectos");

        return crearRespuesta(usuario);
    }

    public PerfilResponseDTO perfil(Usuario usuario) {
        Persona persona = usuario.getPersona();
        return PerfilResponseDTO.builder()
                .username(usuario.getUsername())
                .nombres(persona.getNombres())
                .apellidos(persona.getApellidoPaterno() + " " + persona.getApellidoMaterno())
                .rol(usuario.getRol().getCodigo())
                .rolDescripcion(usuario.getRol().getDescripcion())
                .modulos(modulosDelRol(usuario.getRol()))
                .build();
    }

    private AuthResponseDTO crearRespuesta(Usuario usuario) {
        String token = jwtUtil.generateToken(usuario, modulosDelRol(usuario.getRol()));
        return AuthResponseDTO.builder().token(token).build();
    }

    private List<ModuloDTO> modulosDelRol(Rol rol) {
        return moduloRepository.findByRolId(rol.getIdRol()).stream()
                .map(ModuloDTO::fromEntity)
                .toList();
    }
}
