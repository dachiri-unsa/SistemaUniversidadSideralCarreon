package servlet;

import controlador.AlumnoController;
import controlador.RespuestaOperacion;
import controlador.EstadisticasDTO;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.google.gson.Gson;

@WebServlet("/api/alumnos/*")
public class AlumnoServlet extends HttpServlet {
    
    private AlumnoController controller;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        super.init();
        controller = new AlumnoController();
        gson = new Gson();
        System.out.println("✓ AlumnoServlet inicializado correctamente");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                RespuestaOperacion resp = controller.obtenerTodos();
                enviarRespuesta(out, resp);
                
            } else if (pathInfo.equals("/estadisticas")) {
                EstadisticasDTO stats = controller.obtenerEstadisticas();
                out.print(gson.toJson(new RespuestaAPI(true, "Estadísticas obtenidas", stats)));
                
            } else if (pathInfo.equals("/riesgo")) {
                RespuestaOperacion resp = controller.obtenerAlumnosEnRiesgo();
                enviarRespuesta(out, resp);
                
            } else if (pathInfo.equals("/buscar")) {
                String tipo = request.getParameter("tipo");
                String valor = request.getParameter("valor");
                
                RespuestaOperacion resp = buscarAlumno(tipo, valor);
                enviarRespuesta(out, resp);
                
            } else {
                enviarError(out, response, 404, "Endpoint no encontrado");
            }
            
        } catch (Exception e) {
            enviarError(out, response, 500, "Error interno: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            String codigo = request.getParameter("codigo");
            String nombre = request.getParameter("nombre");
            String apellido = request.getParameter("apellido");
            String dni = request.getParameter("dni");
            String fechaNacimiento = request.getParameter("fechaNacimiento");
            String direccion = request.getParameter("direccion");
            String telefono = request.getParameter("telefono");
            String email = request.getParameter("email");
            String carrera = request.getParameter("carrera");
            String cicloStr = request.getParameter("ciclo");
            String promedioStr = request.getParameter("promedio");
            String fechaIngreso = request.getParameter("fechaIngreso");
            
            if (codigo == null || nombre == null || apellido == null || 
                dni == null || email == null || carrera == null) {
                enviarError(out, response, 400, "Faltan parámetros obligatorios");
                return;
            }
            
            int ciclo = cicloStr != null ? Integer.parseInt(cicloStr) : 1;
            double promedio = promedioStr != null ? Double.parseDouble(promedioStr) : 0.0;
            
            RespuestaOperacion resp = controller.crearAlumno(
                codigo, nombre, apellido, dni, fechaNacimiento,
                direccion, telefono, email, carrera, ciclo,
                promedio, fechaIngreso
            );
            
            if (resp.isExito()) {
                response.setStatus(HttpServletResponse.SC_CREATED);
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
            
            enviarRespuesta(out, resp);
            
        } catch (Exception e) {
            enviarError(out, response, 500, "Error al crear alumno: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                enviarError(out, response, 400, "Código de alumno requerido");
                return;
            }
            
            String codigo = pathInfo.substring(1);
            
            String nombre = request.getParameter("nombre");
            String apellido = request.getParameter("apellido");
            String dni = request.getParameter("dni");
            String fechaNacimiento = request.getParameter("fechaNacimiento");
            String direccion = request.getParameter("direccion");
            String telefono = request.getParameter("telefono");
            String email = request.getParameter("email");
            String carrera = request.getParameter("carrera");
            String cicloStr = request.getParameter("ciclo");
            String promedioStr = request.getParameter("promedio");
            String estado = request.getParameter("estado");
            String fechaIngreso = request.getParameter("fechaIngreso");
            String creditosStr = request.getParameter("creditos");
            
            int ciclo = Integer.parseInt(cicloStr);
            double promedio = Double.parseDouble(promedioStr);
            int creditos = creditosStr != null ? Integer.parseInt(creditosStr) : 0;
            
            RespuestaOperacion resp = controller.modificarAlumno(
                codigo, nombre, apellido, dni, fechaNacimiento,
                direccion, telefono, email, carrera, ciclo,
                promedio, estado, fechaIngreso, creditos
            );
            
            enviarRespuesta(out, resp);
            
        } catch (Exception e) {
            enviarError(out, response, 500, "Error al actualizar alumno: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        configurarCORS(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                enviarError(out, response, 400, "Código de alumno requerido");
                return;
            }
            
            String codigo = pathInfo.substring(1);
            
            RespuestaOperacion resp = controller.eliminarAlumno(codigo);
            
            enviarRespuesta(out, resp);
            
        } catch (Exception e) {
            enviarError(out, response, 500, "Error al eliminar alumno: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        configurarCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    private RespuestaOperacion buscarAlumno(String tipo, String valor) {
        if (tipo == null || valor == null) {
            return new RespuestaOperacion(false, "Tipo y valor son requeridos");
        }
        
        switch (tipo.toLowerCase()) {
            case "codigo":
                return controller.buscarPorCodigo(valor);
            case "nombre":
                return controller.buscarPorNombre(valor);
            case "dni":
                return controller.buscarPorDNI(valor);
            case "carrera":
                return controller.buscarPorCarrera(valor);
            case "estado":
                return controller.buscarPorEstado(valor);
            default:
                return new RespuestaOperacion(false, "Tipo de búsqueda no válido");
        }
    }
    
    private void configurarCORS(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Max-Age", "3600");
    }
    
    private void enviarRespuesta(PrintWriter out, RespuestaOperacion resp) {
        RespuestaAPI apiResp = new RespuestaAPI(
            resp.isExito(),
            resp.getMensaje(),
            resp.getDatos()
        );
        out.print(gson.toJson(apiResp));
    }
    
    private void enviarError(PrintWriter out, HttpServletResponse response, 
                            int statusCode, String mensaje) {
        response.setStatus(statusCode);
        RespuestaAPI apiResp = new RespuestaAPI(false, mensaje, null);
        out.print(gson.toJson(apiResp));
    }
}