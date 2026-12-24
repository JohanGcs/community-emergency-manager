package Kernel;

import PersistenceLayer.SistemaEmergenciasStore;
import PersistenceLayer.UsuarioFileStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase SistemaEmergencias que gestiona incidentes, bitacoras y guias.
 */
public class SistemaEmergencias {

    // Atributos
    private Residente residenteActual;
    private Usuario usuarioActual;
    private List<Usuario> usuarios;
    private int contadorUsuarios;

    private Incidente[] incidentes;
    private int cantidadIncidentes;
    private int contadorIncidentes;

    private Guia[] guias;
    private int cantidadGuias;
    private int contadorBitacoras;

    // Constructor
    public SistemaEmergencias() {
        // Inicializa arreglos y contadores.
        this.incidentes = new Incidente[100];
        this.cantidadIncidentes = 0;
        this.contadorIncidentes = 0;
        this.guias = new Guia[20];
        this.cantidadGuias = 0;
        this.contadorBitacoras = 0;
        // Carga guias predefinidas.
        cargarGuiasIniciales();
        restaurarDesdePersistencia();
        cargarUsuarios();
    }

    public Residente registrarResidente(String nombre, String correo, String telefono) {
        try {
            Usuario usuario = registrarUsuario(nombre, correo, telefono, "", Usuario.ROL_RESIDENTE);
            return (Residente) usuario;
        } catch (ValidacionException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    /**
     * Registra un usuario nuevo y abre sesion con el.
     */
    public Usuario registrarUsuario(String nombre, String correo, String telefono, String password, String rol) throws ValidacionException {
        Usuario usuario = crearUsuario(nombre, correo, telefono, password, rol);
        iniciarSesionCon(usuario);
        return usuario;
    }

    /**
     * Registra un brigadista desde el panel del coordinador SIN cambiar la sesion actual.
     * (Antes el coordinador quedaba conectado como el brigadista recien creado.)
     */
    public Brigadista registrarBrigadista(String nombre, String correo, String telefono, String password) throws ValidacionException {
        return (Brigadista) crearUsuario(nombre, correo, telefono, password, Usuario.ROL_BRIGADISTA);
    }

    private Usuario crearUsuario(String nombre, String correo, String telefono, String password, String rol) throws ValidacionException {
        validarRol(rol);
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre es obligatorio.");
        }
        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException("El correo es obligatorio.");
        }
        String correoNormalizado = correo.trim();
        if (buscarUsuarioPorCorreo(correoNormalizado) != null) {
            throw new ValidacionException("Ya existe una cuenta con ese correo.");
        }

        int id = generarIdUsuario();
        String hash = Seguridad.hashPassword(password);
        String nombreLimpio = nombre.trim();
        String telefonoLimpio = telefono == null ? "" : telefono.trim();
        Usuario usuario;
        if (Usuario.ROL_RESIDENTE.equalsIgnoreCase(rol)) {
            usuario = new Residente(id, nombreLimpio, correoNormalizado, telefonoLimpio, hash);
        } else if (Usuario.ROL_BRIGADISTA.equalsIgnoreCase(rol)) {
            usuario = new Brigadista(id, nombreLimpio, correoNormalizado, telefonoLimpio, hash);
        } else {
            usuario = new Coordinador(id, nombreLimpio, correoNormalizado, telefonoLimpio, hash);
        }

        usuarios.add(usuario);
        guardarUsuarios();
        return usuario;
    }

    public Usuario login(String correo, String password) throws ValidacionException {
        Usuario usuario = buscarUsuarioPorCorreo(correo == null ? "" : correo.trim());
        if (usuario == null || !Seguridad.verificar(password, usuario.getPasswordHash())) {
            throw new ValidacionException("Correo o contraseña incorrectos.");
        }
        // Migra contrasenas antiguas guardadas en texto plano.
        if (!Seguridad.esHash(usuario.getPasswordHash())) {
            usuario.actualizarPasswordHash(Seguridad.hashPassword(password));
            guardarUsuarios();
        }
        iniciarSesionCon(usuario);
        return usuario;
    }

    private void iniciarSesionCon(Usuario usuario) {
        usuarioActual = usuario;
        if (usuario instanceof Residente) {
            residenteActual = (Residente) usuario;
            vincularIncidentesDeResidente(residenteActual);
        } else {
            residenteActual = null;
        }
    }

    /** Asocia al residente todos los incidentes que reporto (segun idReportante). */
    private void vincularIncidentesDeResidente(Residente residente) {
        residente.limpiarIncidentes();
        for (int i = 0; i < cantidadIncidentes; i++) {
            Incidente incidente = incidentes[i];
            if (incidente != null && incidente.getIdReportante() == residente.getId()) {
                residente.agregarIncidente(incidente);
            }
        }
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public Residente getResidenteActual() {
        return residenteActual;
    }

    public String getRolUsuarioActual() {
        return usuarioActual == null ? "" : usuarioActual.getRol();
    }

    public List<Brigadista> getBrigadistas() {
        List<Brigadista> resultado = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Brigadista) {
                resultado.add((Brigadista) usuario);
            }
        }
        return resultado;
    }

    public Brigadista buscarBrigadistaPorId(int id) {
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Brigadista && usuario.getId() == id) {
                return (Brigadista) usuario;
            }
        }
        return null;
    }

    public Brigadista cambiarDisponibilidadBrigadista(int id, boolean disponible) throws ValidacionException {
        Brigadista brigadista = buscarBrigadistaPorId(id);
        if (brigadista == null) {
            throw new ValidacionException("No se encontro brigadista con id " + id);
        }
        brigadista.cambiarDisponibilidad(disponible);
        guardarUsuarios();
        return brigadista;
    }

    public void persistirUsuarios() {
        guardarUsuarios();
    }

    public Incidente[] getIncidentes() {
        return incidentes;
    }

    public int getCantidadIncidentes() {
        return cantidadIncidentes;
    }

    public int getContadorIncidentes() {
        return contadorIncidentes;
    }

    public int getContadorBitacoras() {
        return contadorBitacoras;
    }

    public Incidente reportarIncidente(String tipo, String severidad, String prioridad, String ubicacion, String descripcion) throws ValidacionException {
        // Valida que exista un residente activo.
        if (residenteActual == null) {
            throw new ValidacionException("Debe iniciar sesión como residente para reportar.");
        }

        // Crea el incidente con estado inicial.
        contadorIncidentes = contadorIncidentes + 1;
        Incidente incidente = new Incidente(
                contadorIncidentes,
                tipo,
                severidad,
                prioridad,
                ubicacion,
                descripcion,
                Incidente.ESTADO_PENDIENTE,
                FechaUtil.ahora()
        );
        incidente.setIdReportante(residenteActual.getId());

        // Guarda el incidente en el arreglo principal (crece si se llena).
        if (cantidadIncidentes >= incidentes.length) {
            incidentes = java.util.Arrays.copyOf(incidentes, incidentes.length * 2);
        }
        incidentes[cantidadIncidentes] = incidente;
        cantidadIncidentes = cantidadIncidentes + 1;

        // Asocia el incidente al residente.
        residenteActual.agregarIncidente(incidente);
        guardarEstado();
        return incidente;
    }

    public Bitacora registrarBitacora(int idIncidente, String accion, String detalle) throws NoEncontradoException {
        // Busca el incidente y agrega una bitacora.
        Incidente incidente = buscarIncidentePorId(idIncidente);
        contadorBitacoras = contadorBitacoras + 1;
        Bitacora bitacora = new Bitacora(contadorBitacoras, accion, detalle, FechaUtil.ahora());
        incidente.agregarBitacora(bitacora);
        guardarEstado();
        return bitacora;
    }

    public void actualizarEstadoIncidente(int idIncidente, String nuevoEstado) throws NoEncontradoException {
        Incidente incidente = buscarIncidentePorId(idIncidente);
        incidente.actualizarEstado(nuevoEstado);
        guardarEstado();
    }

    public String listarIncidentes() {
        // Devuelve un listado con formato simple.
        if (cantidadIncidentes == 0) {
            return "Sin incidentes registrados.";
        }

        String salida = "";
        for (int i = 0; i < cantidadIncidentes; i++) {
            salida = salida + "- " + incidentes[i].resumen() + "\n";
        }
        return salida;
    }

    public String listarBitacoras(int idIncidente) throws NoEncontradoException {
        // Lista bitacoras de un incidente especifico.
        Incidente incidente = buscarIncidentePorId(idIncidente);
        if (incidente.getCantidadBitacoras() == 0) {
            return "Sin bitacoras registradas.";
        }

        String salida = "";
        for (int i = 0; i < incidente.getCantidadBitacoras(); i++) {
            salida = salida + "- " + incidente.getBitacoras()[i].resumen() + "\n";
        }
        return salida;
    }

    public String buscarGuiaPorTipo(String tipo) throws NoEncontradoException {
        // Busca una guia por tipo de emergencia.
        for (int i = 0; i < cantidadGuias; i++) {
            if (guias[i].getTipoEmergencia().equalsIgnoreCase(tipo)) {
                return guias[i].resumen();
            }
        }
        throw new NoEncontradoException("No se encontro guia para el tipo: " + tipo);
    }

    /** Devuelve las guias registradas. */
    public List<Guia> getGuias() {
        List<Guia> resultado = new ArrayList<>();
        for (int i = 0; i < cantidadGuias; i++) {
            resultado.add(guias[i]);
        }
        return resultado;
    }

    /** Devuelve los tipos de emergencia que tienen guia disponible. */
    public String[] getTiposConGuia() {
        String[] tipos = new String[cantidadGuias];
        for (int i = 0; i < cantidadGuias; i++) {
            tipos[i] = guias[i].getTipoEmergencia();
        }
        return tipos;
    }

    public Incidente obtenerIncidentePorId(int idIncidente) throws NoEncontradoException {
        return buscarIncidentePorId(idIncidente);
    }

    private Incidente buscarIncidentePorId(int idIncidente) throws NoEncontradoException {
        // Busca un incidente por identificador.
        for (int i = 0; i < cantidadIncidentes; i++) {
            if (incidentes[i].getId() == idIncidente) {
                return incidentes[i];
            }
        }
        throw new NoEncontradoException("No se encontro incidente con id: " + idIncidente);
    }

    private void cargarGuiasIniciales() {
        // Carga guias basicas predefinidas.
        // Cada linea del contenido es un paso de la guia.
        agregarGuia(new Guia(1, "incendio", "Incendio",
                "Mantenga la calma y active la alarma más cercana.\n"
                        + "Evacúe por las rutas señalizadas; no use ascensores.\n"
                        + "Si hay humo, desplácese agachado y cubra nariz y boca con un paño húmedo.\n"
                        + "Antes de abrir una puerta, tóquela: si está caliente, no la abra.\n"
                        + "Llame a emergencias (123) e informe la ubicación exacta.\n"
                        + "Diríjase al punto de encuentro y no regrese al edificio."));
        agregarGuia(new Guia(2, "caida", "Caída",
                "Verifique que la zona sea segura antes de acercarse.\n"
                        + "No mueva a la persona si sospecha lesión en cuello o espalda.\n"
                        + "Pregúntele qué le duele y observe si responde con claridad.\n"
                        + "Inmovilice la zona afectada con lo que tenga a mano.\n"
                        + "Abríguela y manténgala tranquila mientras llega la ayuda.\n"
                        + "Llame a emergencias si hay pérdida de conciencia, sangrado o deformidad."));
        agregarGuia(new Guia(3, "cortadura", "Cortadura",
                "Lávese las manos o use guantes antes de atender la herida.\n"
                        + "Presione la herida con una gasa o paño limpio durante varios minutos.\n"
                        + "Eleve la extremidad por encima del nivel del corazón si es posible.\n"
                        + "Cuando deje de sangrar, limpie con agua y jabón suave.\n"
                        + "Cubra con un vendaje limpio.\n"
                        + "Busque atención médica si la herida es profunda o no deja de sangrar."));
        agregarGuia(new Guia(4, "sismo", "Sismo",
                "Agáchese, cúbrase y sujétese bajo una mesa resistente.\n"
                        + "Aléjese de ventanas, espejos y objetos que puedan caer.\n"
                        + "No corra hacia las salidas mientras dure el movimiento.\n"
                        + "Al terminar, evacúe con calma siguiendo las rutas señaladas.\n"
                        + "Revise si hay heridos y preste primeros auxilios básicos.\n"
                        + "Esté atento a réplicas y siga las instrucciones de las autoridades."));
    }

    private void agregarGuia(Guia guia) {
        // Agrega una guia al arreglo si hay espacio.
        if (cantidadGuias < guias.length) {
            guias[cantidadGuias] = guia;
            cantidadGuias = cantidadGuias + 1;
        }
    }

    private void restaurarDesdePersistencia() {
        SistemaEmergenciasStore store = new SistemaEmergenciasStore();
        try {
            SistemaEmergenciasStore.EstadoSistema estado = store.cargar();
            if (estado == null) {
                return;
            }
            if (estado.getIncidentes() != null) {
                this.incidentes = estado.getIncidentes();
                this.cantidadIncidentes = estado.getCantidadIncidentes();
            }
            this.contadorIncidentes = estado.getContadorIncidentes();
            this.contadorBitacoras = estado.getContadorBitacoras();
            this.residenteActual = estado.getResidenteActual();
            // Datos antiguos: los incidentes no guardaban quien los reporto, pero el
            // archivo del residente si. Se recupera esa relacion.
            if (residenteActual != null) {
                for (int i = 0; i < residenteActual.getCantidadIncidentes(); i++) {
                    Incidente incidente = residenteActual.getIncidentes()[i];
                    if (incidente != null && incidente.getIdReportante() == 0) {
                        incidente.setIdReportante(residenteActual.getId());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo cargar la informacion guardada: " + e.getMessage());
        }
    }

    private void guardarEstado() {
        SistemaEmergenciasStore store = new SistemaEmergenciasStore();
        try {
            store.guardar(this);
        } catch (IOException e) {
            System.err.println("No se pudo guardar la informacion: " + e.getMessage());
        }
    }

    private void cargarUsuarios() {
        UsuarioFileStore store = new UsuarioFileStore();
        usuarios = new ArrayList<>();
        try {
            usuarios.addAll(store.cargar());
        } catch (IOException e) {
            System.err.println("No se pudo cargar usuarios: " + e.getMessage());
        }
        contadorUsuarios = 0;
        for (Usuario usuario : usuarios) {
            if (usuario.getId() > contadorUsuarios) {
                contadorUsuarios = usuario.getId();
            }
        }
    }

    private void guardarUsuarios() {
        UsuarioFileStore store = new UsuarioFileStore();
        try {
            store.guardar(usuarios);
        } catch (IOException e) {
            System.err.println("No se pudo guardar usuarios: " + e.getMessage());
        }
    }

    private Usuario buscarUsuarioPorCorreo(String correo) {
        for (Usuario usuario : usuarios) {
            if (usuario.getCorreo().equalsIgnoreCase(correo)) {
                return usuario;
            }
        }
        return null;
    }

    private int generarIdUsuario() {
        contadorUsuarios = contadorUsuarios + 1;
        return contadorUsuarios;
    }

    private void validarRol(String rol) throws ValidacionException {
        if (!Usuario.ROL_RESIDENTE.equalsIgnoreCase(rol)
                && !Usuario.ROL_BRIGADISTA.equalsIgnoreCase(rol)
                && !Usuario.ROL_COORDINADOR.equalsIgnoreCase(rol)) {
            throw new ValidacionException("Rol no valido.");
        }
    }
}
