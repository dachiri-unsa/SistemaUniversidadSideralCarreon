package servlet;
/**
 * Clase para respuestas de API estandarizadas
 */
class RespuestaAPI {
    private boolean exito;
    private String mensaje;
    private Object datos;
    
    public RespuestaAPI(boolean exito, String mensaje, Object datos) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.datos = datos;
    }
    
    // Getters
    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public Object getDatos() { return datos; }
}