package repositorio;

import java.util.List;
import java.util.Optional;

import modelo.*;;;


public interface IAlumnoRepository {
    
    
    /**
     * Guarda un nuevo alumno en el repositorio
     * @param alumno 
     * @return 
     */
    boolean guardar(Alumno alumno);
    
    /**
     * Actualiza un alumno existente en el repositorio
     * @param alumno 
     * @return 
     */
    boolean actualizar(Alumno alumno);
    
    /**
     * Elimina un alumno del repositorio por su código
     * @param codigoAlumno 
     * @return 
     */
    boolean eliminar(String codigoAlumno);
    
    /**
     * Busca un alumno por su código
     * @param codigoAlumno 
     * @return 
     */
    Optional<Alumno> buscarPorCodigo(String codigoAlumno);
    
    /**
     * Obtiene todos los alumnos del repositorio
     * @return 
     */
    List<Alumno> obtenerTodos();
    
    // Métodos de búsqueda avanzada
    
    /**
     * Busca alumnos por nombre o apellido (búsqueda parcial)
     * @param termino 
     * @return 
     */
    List<Alumno> buscarPorNombre(String termino);
    
    /**
     * Busca alumnos por DNI
     * @param dni 
     * @return 
     */
    Optional<Alumno> buscarPorDNI(String dni);
    
    /**
     * Busca alumnos por carrera
     * @param carrera 
     * @return 
     */
    List<Alumno> buscarPorCarrera(String carrera);
    
    /**
     * Busca alumnos por estado
     * @param estado 
     * @return 
     */
    List<Alumno> buscarPorEstado(String estado);
    
    /**
     * Busca alumnos por ciclo
     * @param ciclo 
     * @return 
     */
    List<Alumno> buscarPorCiclo(int ciclo);
    
    // Métodos de estadísticas y conteo
    
    /**
     * Cuenta 
     * @return 
     */
    int contarTotal();
    
    /**
     * Cuenta los alumnos activos
     * @return 
     */
    int contarPorEstado(String estado);
    
    /**
     * Obtiene alumnos en riesgo académico
     * @return 
     */
    List<Alumno> obtenerEnRiesgoAcademico();
    
    
    /**
     * Verifica si existe un alumno con el código dado
     * @param codigoAlumno 
     * @return 
     */
    boolean existe(String codigoAlumno);
    
    /**
     * Verifica si existe un alumno con el DNI dado
     * @param dni 
     * @return 
     */
    boolean existePorDNI(String dni);
    

    void limpiar();
    
    /**
     * Obtiene la fuente de datos actual
     * @return 
     */
    String obtenerFuenteDatos();
}