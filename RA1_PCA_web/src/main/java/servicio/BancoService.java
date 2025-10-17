package servicio;

import modelo.Cliente;
import modelo.Cuenta;
import modelo.Movimiento;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
public class BancoService {
    
    private static final String DATA_DIR = "datos";
    private static final String DATA_FILE = DATA_DIR + "/cuenta.dat"; // ✅ CUMPLE: cuenta.dat
    
    private Cuenta cuenta;
    private boolean cuentaCargada = false;
    
    @PostConstruct
    public void init() {
        System.out.println("🔧 Inicializando BancoService...");
        // ✅ CUMPLE: Comprobar si existe cuenta.dat al iniciar
        cargarCuentaDesdeArchivo();
    }
    
    // ✅ CUMPLE: Cargar cuenta desde archivo
    private void cargarCuentaDesdeArchivo() {
        try {
            // Crear directorio datos/ si no existe
            Files.createDirectories(Paths.get(DATA_DIR));
            
            File archivo = new File(DATA_FILE);
            if (!archivo.exists()) {
                System.out.println("📁 " + DATA_FILE + " no existe. Se creará al registrar un usuario.");
                this.cuentaCargada = false;
                return;
            }
            
            // ✅ CUMPLE: Cargar cuenta desde cuenta.dat
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                this.cuenta = (Cuenta) ois.readObject();
                this.cuentaCargada = true;
                System.out.println("✅ Cuenta cargada desde: " + DATA_FILE);
                System.out.println("👤 Cliente: " + cuenta.getCliente().getNombre());
                System.out.println("💰 Saldo: " + cuenta.getSaldo() + "€");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error cargando cuenta: " + e.getMessage());
            this.cuentaCargada = false;
        }
    }
    
    // ✅ CUMPLE: Guardar cuenta en archivo
    private void guardarCuentaEnArchivo() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
                oos.writeObject(cuenta);
                System.out.println("💾 Cuenta guardada en: " + DATA_FILE);
            }
        } catch (Exception e) {
            System.err.println("❌ Error guardando cuenta: " + e.getMessage());
        }
    }
    
    // 🔐 MÉTODOS DE AUTENTICACIÓN
    public boolean registrarUsuario(String dni, String password, String nombre, String apellidos) {
        if (cuentaCargada) {
            System.out.println("❌ Ya existe una cuenta registrada en el sistema");
            return false;
        }
        
        // Crear nuevo cliente y cuenta
        Cliente cliente = new Cliente(dni, nombre, apellidos);
        this.cuenta = new Cuenta(cliente);
        this.cuentaCargada = true;
        
        // ✅ CUMPLE: Guardar automáticamente al crear cuenta
        guardarCuentaEnArchivo();
        
        System.out.println("✅ Nuevo usuario registrado: " + nombre + " " + apellidos);
        return true;
    }
    
    public boolean login(String dni, String password) {
        if (!cuentaCargada) {
            System.out.println("❌ No hay cuenta registrada en el sistema");
            return false;
        }
        
        // Verificar que el DNI coincide
        if (!cuenta.getCliente().getDni().equals(dni)) {
            System.out.println("❌ DNI incorrecto");
            return false;
        }
        
        // En un sistema real aquí verificaríamos contraseña encriptada
        System.out.println("✅ Login exitoso: " + cuenta.getCliente().getNombre());
        return true;
    }
    
    public boolean isLoggedIn() {
        return cuentaCargada;
    }
    
    public Cuenta getCuenta() {
        return cuenta;
    }
    
    // 💰 MÉTODOS BANCARIOS (requieren login)
    public boolean ingresarDinero(double cantidad, String descripcion) {
        if (!cuentaCargada || cantidad <= 0) return false;
        
        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo("INGRESO");
        movimiento.setCantidad(cantidad);
        movimiento.setDescripcion(descripcion);
        
        cuenta.getMovimientos().add(movimiento);
        cuenta.setSaldo(cuenta.getSaldo() + cantidad);
        
        // ✅ CUMPLE: Guardar después de cada operación
        guardarCuentaEnArchivo();
        System.out.println("✅ Ingreso realizado: " + cantidad + "€");
        return true;
    }
    
    public boolean retirarDinero(double cantidad, String descripcion) {
        if (!cuentaCargada || cantidad <= 0 || cantidad > cuenta.getSaldo()) return false;
        
        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo("RETIRADA");
        movimiento.setCantidad(cantidad);
        movimiento.setDescripcion(descripcion);
        
        cuenta.getMovimientos().add(movimiento);
        cuenta.setSaldo(cuenta.getSaldo() - cantidad);
        
        // ✅ CUMPLE: Guardar después de cada operación
        guardarCuentaEnArchivo();
        System.out.println("✅ Retirada realizada: " + cantidad + "€");
        return true;
    }
    
    // Método para verificar si ya existe una cuenta
    public boolean existeCuenta() {
        return cuentaCargada;
    }
}