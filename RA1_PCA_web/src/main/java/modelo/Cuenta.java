package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cuenta implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Cliente cliente;
    private List<Movimiento> movimientos;
    private double saldo;

    public Cuenta() {
        this.movimientos = new ArrayList<>();
        this.saldo = 0.0;
    }

    public Cuenta(Cliente cliente) {
        this.cliente = cliente;
        this.movimientos = new ArrayList<>();
        this.saldo = 0.0;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<Movimiento> getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(List<Movimiento> movimientos) {
        this.movimientos = movimientos;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    // MÉTODO AÑADIDO - Esto es lo que faltaba
    public void agregarMovimiento(Movimiento movimiento) {
        if (this.movimientos == null) {
            this.movimientos = new ArrayList<>();
        }
        this.movimientos.add(movimiento);
    }

    @Override
    public String toString() {
        return "Cuenta{" +
                "cliente=" + cliente +
                ", movimientos=" + movimientos +
                ", saldo=" + saldo +
                '}';
    }
}