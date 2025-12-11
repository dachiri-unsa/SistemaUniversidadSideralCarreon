// Configuración de la API
const API_URL = 'http://localhost:8080/SistemaGestionAlumnos/api/alumnos';

let alumnoEnEdicion = null;
let todosLosAlumnos = [];

// ==================== INICIALIZACIÓN ====================

document.addEventListener('DOMContentLoaded', function() {
    console.log('Sistema de Gestión de Alumnos inicializado');
    cargarEstadisticas();
    cargarAlumnos();
});

// ==================== NAVEGACIÓN ====================

function mostrarSeccion(seccion) {
    // Ocultar todas las secciones
    document.querySelectorAll('.content-section').forEach(s => {
        s.classList.remove('active');
    });
    
    // Mostrar la sección seleccionada
    if (seccion === 'dashboard') {
        document.getElementById('dashboard-section').classList.add('active');
        cargarEstadisticas();
    } else if (seccion === 'lista') {
        document.getElementById('lista-section').classList.add('active');
        cargarAlumnos();
    }
    
    // Actualizar menú activo
    document.querySelectorAll('.menu-item').forEach(item => {
        item.classList.remove('active');
    });
    event.target.closest('.menu-item')?.classList.add('active');
}

// ==================== ESTADÍSTICAS ====================

async function cargarEstadisticas() {
    try {
        const response = await fetch(`${API_URL}/estadisticas`);
        const data = await response.json();
        
        if (data.exito) {
            const stats = data.datos;
            document.getElementById('stat-total').textContent = stats.total || 0;
            document.getElementById('stat-activos').textContent = stats.activos || 0;
            document.getElementById('stat-riesgo').textContent = stats.enRiesgo || 0;
        }
    } catch (error) {
        console.error('Error al cargar estadísticas:', error);
        mostrarNotificacion('Error al cargar estadísticas', 'error');
    }
}

// ==================== CRUD DE ALUMNOS ====================

async function cargarAlumnos() {
    try {
        const tbody = document.getElementById('tabla-body');
        tbody.innerHTML = '<tr><td colspan="8" class="loading">Cargando datos...</td></tr>';
        
        const response = await fetch(API_URL);
        const data = await response.json();
        
        if (data.exito) {
            todosLosAlumnos = data.datos || [];
            mostrarAlumnos(todosLosAlumnos);
        } else {
            tbody.innerHTML = `<tr><td colspan="8" class="loading">${data.mensaje}</td></tr>`;
        }
    } catch (error) {
        console.error('Error al cargar alumnos:', error);
        document.getElementById('tabla-body').innerHTML = 
            '<tr><td colspan="8" class="loading">Error al cargar datos. Verifique que el servidor esté activo.</td></tr>';
        mostrarNotificacion('Error de conexión con el servidor', 'error');
    }
}

function mostrarAlumnos(alumnos) {
    const tbody = document.getElementById('tabla-body');
    
    if (!alumnos || alumnos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="loading">No hay alumnos registrados</td></tr>';
        return;
    }
    
    tbody.innerHTML = alumnos.map(alumno => `
        <tr>
            <td>${alumno.codigoAlumno}</td>
            <td>${alumno.nombre} ${alumno.apellido}</td>
            <td>${alumno.dni}</td>
            <td>${alumno.carrera}</td>
            <td>${alumno.ciclo}</td>
            <td>${alumno.promedio.toFixed(2)}</td>
            <td><span class="estado-badge estado-${alumno.estado.toLowerCase()}">${alumno.estado}</span></td>
            <td>
                <div class="acciones-btn">
                    <button class="btn-icon btn-editar" onclick="editarAlumno('${alumno.codigoAlumno}')" title="Editar">
                        ✏️
                    </button>
                    <button class="btn-icon btn-eliminar" onclick="confirmarEliminar('${alumno.codigoAlumno}', '${alumno.nombre} ${alumno.apellido}')" title="Eliminar">
                        🗑️
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// ==================== BÚSQUEDA ====================

function buscarAlumno() {
    const termino = document.getElementById('buscar-input').value.toLowerCase().trim();
    
    if (termino === '') {
        mostrarAlumnos(todosLosAlumnos);
        return;
    }
    
    const resultados = todosLosAlumnos.filter(alumno => {
        return alumno.codigoAlumno.toLowerCase().includes(termino) ||
               alumno.nombre.toLowerCase().includes(termino) ||
               alumno.apellido.toLowerCase().includes(termino) ||
               alumno.dni.includes(termino) ||
               (alumno.nombre + ' ' + alumno.apellido).toLowerCase().includes(termino);
    });
    
    mostrarAlumnos(resultados);
}

// ==================== MODAL ====================

function mostrarFormularioAgregar() {
    alumnoEnEdicion = null;
    document.getElementById('modal-title').textContent = 'Agregar Nuevo Alumno';
    document.getElementById('form-alumno').reset();
    document.getElementById('codigo').readOnly = false;
    document.getElementById('estado').value = 'Activo';
    
    // Generar código automático
    generarCodigoAutomatico();
    
    document.getElementById('modal-alumno').classList.add('show');
}

async function editarAlumno(codigo) {
    try {
        const response = await fetch(`${API_URL}/buscar?tipo=codigo&valor=${codigo}`);
        const data = await response.json();
        
        if (data.exito) {
            alumnoEnEdicion = data.datos;
            document.getElementById('modal-title').textContent = 'Editar Alumno';
            
            // Llenar el formulario
            document.getElementById('codigo').value = alumnoEnEdicion.codigoAlumno;
            document.getElementById('codigo').readOnly = true;
            document.getElementById('nombre').value = alumnoEnEdicion.nombre;
            document.getElementById('apellido').value = alumnoEnEdicion.apellido;
            document.getElementById('dni').value = alumnoEnEdicion.dni;
            document.getElementById('email').value = alumnoEnEdicion.email;
            document.getElementById('telefono').value = alumnoEnEdicion.telefono || '';
            document.getElementById('fechaNacimiento').value = alumnoEnEdicion.fechaNacimiento || '';
            document.getElementById('fechaIngreso').value = alumnoEnEdicion.fechaIngreso || '';
            document.getElementById('direccion').value = alumnoEnEdicion.direccion || '';
            document.getElementById('carrera').value = alumnoEnEdicion.carrera;
            document.getElementById('ciclo').value = alumnoEnEdicion.ciclo;
            document.getElementById('promedio').value = alumnoEnEdicion.promedio;
            document.getElementById('estado').value = alumnoEnEdicion.estado;
            
            document.getElementById('modal-alumno').classList.add('show');
        } else {
            mostrarNotificacion('No se pudo cargar el alumno', 'error');
        }
    } catch (error) {
        console.error('Error al cargar alumno:', error);
        mostrarNotificacion('Error al cargar datos del alumno', 'error');
    }
}

function cerrarModal() {
    document.getElementById('modal-alumno').classList.remove('show');
    alumnoEnEdicion = null;
}

// ==================== GUARDAR ALUMNO ====================

async function guardarAlumno(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const datos = Object.fromEntries(formData.entries());
    
    // Botón de guardar
    const btnGuardar = document.getElementById('btn-guardar');
    btnGuardar.disabled = true;
    btnGuardar.textContent = 'Guardando...';
    
    try {
        let response;
        
        if (alumnoEnEdicion) {
            // Actualizar
            const params = new URLSearchParams(datos);
            params.append('creditos', alumnoEnEdicion.creditosAcumulados || 0);
            
            response = await fetch(`${API_URL}/${datos.codigo}?${params.toString()}`, {
                method: 'PUT'
            });
        } else {
            // Crear nuevo
            const params = new URLSearchParams(datos);
            
            response = await fetch(`${API_URL}?${params.toString()}`, {
                method: 'POST'
            });
        }
        
        const data = await response.json();
        
        if (data.exito) {
            mostrarNotificacion(data.mensaje, 'exito');
            cerrarModal();
            cargarAlumnos();
            cargarEstadisticas();
        } else {
            mostrarNotificacion(data.mensaje, 'error');
        }
        
    } catch (error) {
        console.error('Error al guardar alumno:', error);
        mostrarNotificacion('Error al conectar con el servidor', 'error');
    } finally {
        btnGuardar.disabled = false;
        btnGuardar.textContent = 'Guardar Alumno';
    }
}

// ==================== ELIMINAR ALUMNO ====================

function confirmarEliminar(codigo, nombre) {
    if (confirm(`¿Está seguro de eliminar al alumno ${nombre}?\n\nCódigo: ${codigo}\n\nEsta acción no se puede deshacer.`)) {
        eliminarAlumno(codigo);
    }
}

async function eliminarAlumno(codigo) {
    try {
        const response = await fetch(`${API_URL}/${codigo}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.exito) {
            mostrarNotificacion(data.mensaje, 'exito');
            cargarAlumnos();
            cargarEstadisticas();
        } else {
            mostrarNotificacion(data.mensaje, 'error');
        }
        
    } catch (error) {
        console.error('Error al eliminar alumno:', error);
        mostrarNotificacion('Error al eliminar alumno', 'error');
    }
}

// ==================== UTILIDADES ====================

function generarCodigoAutomatico() {
    const anio = new Date().getFullYear();
    const numeroAleatorio = Math.floor(Math.random() * 1000).toString().padStart(3, '0');
    document.getElementById('codigo').value = `${anio}${numeroAleatorio}`;
}

function mostrarNotificacion(mensaje, tipo) {
    const notificacion = document.getElementById('notificacion');
    notificacion.textContent = mensaje;
    notificacion.className = `notificacion ${tipo} show`;
    
    setTimeout(() => {
        notificacion.classList.remove('show');
    }, 4000);
}

// Cerrar modal al hacer clic fuera
window.onclick = function(event) {
    const modal = document.getElementById('modal-alumno');
    if (event.target === modal) {
        cerrarModal();
    }
}