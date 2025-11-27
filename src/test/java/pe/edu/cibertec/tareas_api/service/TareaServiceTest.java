package pe.edu.cibertec.tareas_api.service;

import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;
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
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private Tarea tarea;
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

        tarea = new Tarea();
        tarea.setId(1L);
        tarea.setTitulo("Diseñar base de datos");
        tarea.setDescripcion("Crear diagrama ER y definir tablas");
        tarea.setEstado("EN_PROGRESO");
        tarea.setPrioridad("ALTA");
        tarea.setProyecto(proyecto);
        tarea.setActivo(true);
    }

    @Test
    void listarTodos() {
        // Arrange
        List<Tarea> tareas = Arrays.asList(tarea);
        when(tareaRepository.findAll()).thenReturn(tareas);

        // Act
        List<Tarea> resultado = tareaService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tareaRepository, times(1)).findAll();
    }

    @Test
    void crear_Exitoso() {
        // Arrange
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(tareaRepository.save(any(Tarea.class))).thenReturn(tarea);

        // Act
        Tarea resultado = tareaService.crear(tarea);

        // Assert
        assertNotNull(resultado);
        assertEquals("Diseñar base de datos", resultado.getTitulo());
        assertEquals("EN_PROGRESO", resultado.getEstado());
        assertEquals("ALTA", resultado.getPrioridad());
        verify(proyectoRepository, times(1)).findById(1L);
        verify(tareaRepository, times(1)).save(tarea);
    }

    @Test
    void crear_EstadoInvalido() {
        // Arrange
        tarea.setEstado("ESTADO_INVALIDO");

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            tareaService.crear(tarea);
        });
    }
}