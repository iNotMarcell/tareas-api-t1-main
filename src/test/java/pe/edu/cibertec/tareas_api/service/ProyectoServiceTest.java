package pe.edu.cibertec.tareas_api.service;

import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private Proyecto proyecto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Juan Pérez");
        usuario.setEmail("juan.perez@example.com");
        usuario.setRol("ADMIN");
        usuario.setActivo(true);

        proyecto = new Proyecto();
        proyecto.setId(1L);
        proyecto.setNombre("Sistema de Gestión");
        proyecto.setDescripcion("Sistema para gestión de tareas");
        proyecto.setFechaInicio(LocalDate.of(2025, 1, 15));
        proyecto.setFechaFin(LocalDate.of(2025, 6, 30));
        proyecto.setUsuario(usuario);
        proyecto.setActivo(true);
    }

    @Test
    void listarTodos() {
        // Arrange
        List<Proyecto> proyectos = Arrays.asList(proyecto);
        when(proyectoRepository.findAll()).thenReturn(proyectos);

        // Act
        List<Proyecto> resultado = proyectoService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(proyectoRepository, times(1)).findAll();
    }

    @Test
    void buscarPorId_Exitoso() {
        // Arrange
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));

        // Act
        Optional<Proyecto> resultado = proyectoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Sistema de Gestión", resultado.get().getNombre());
        verify(proyectoRepository, times(1)).findById(1L);
    }

    @Test
    void crear_Exitoso() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(proyectoRepository.save(any(Proyecto.class))).thenReturn(proyecto);

        // Act
        Proyecto resultado = proyectoService.crear(proyecto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Sistema de Gestión", resultado.getNombre());
        assertEquals("Sistema para gestión de tareas", resultado.getDescripcion());
        verify(usuarioRepository, times(1)).findById(1L);
        verify(proyectoRepository, times(1)).save(proyecto);
    }

    @Test
    void crear_FechaInvalida() {
        // Arrange
        proyecto.setFechaInicio(LocalDate.of(2025, 6, 30));
        proyecto.setFechaFin(LocalDate.of(2025, 1, 15));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            proyectoService.crear(proyecto);
        });
    }
}