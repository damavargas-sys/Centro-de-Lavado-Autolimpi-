package model;

import exception.ValidacionNegocioException;
import java.time.LocalDate;

public abstract class ServicioLavado implements AplicableCera {
    private String codigoOrden;
    private Cliente cliente;
    private String patente;
    private LocalDate fechaIngreso;
    private String tipoLavado;
    private String estado;
    private boolean ceraAplicada;


    public ServicioLavado() {
    }


    public ServicioLavado(String codigoOrden, Cliente cliente, String patente, String tipoLavado) throws ValidacionNegocioException {
        setCodigoOrden(codigoOrden);
        setCliente(cliente);
        setPatente(patente);
        this.fechaIngreso = LocalDate.now();
        setTipoLavado(tipoLavado);
        this.estado = "En espera";
        this.ceraAplicada = false;
    }


    public abstract int calcularCostoTotal();
    public abstract String getTipoServicio();

    @Override
    public void aplicarCera() { this.ceraAplicada = true; }

    @Override
    public boolean isCeraAplicada() { return ceraAplicada; }

    public void setCeraAplicada(boolean ceraAplicada) { this.ceraAplicada = ceraAplicada; }

    public String getCodigoOrden() { return codigoOrden; }

    public void setCodigoOrden(String codigoOrden) throws ValidacionNegocioException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new ValidacionNegocioException("El código de orden es obligatorio.");
        }
        String cod = codigoOrden.trim().toUpperCase();
        if (cod.length() != 7 || !cod.startsWith("LAV-")) {
            throw new ValidacionNegocioException("El código debe tener formato LAV-000 (Ej: LAV-015).");
        }
        for (int i = 4; i < 7; i++) {
            if (!Character.isDigit(cod.charAt(i))) {
                throw new ValidacionNegocioException("Los últimos 3 caracteres deben ser números.");
            }
        }
        this.codigoOrden = cod;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) throws ValidacionNegocioException {
        if (cliente == null) {
            throw new ValidacionNegocioException("Debe seleccionar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getPatente() { return patente; }

    public void setPatente(String patente) throws ValidacionNegocioException {
        if (patente == null || patente.trim().isEmpty()) {
            throw new ValidacionNegocioException("La patente es obligatoria.");
        }
        this.patente = patente.trim().toUpperCase();
    }

    public LocalDate getFechaIngreso() { return fechaIngreso; }

    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public String getTipoLavado() { return tipoLavado; }

    public void setTipoLavado(String tipoLavado) throws ValidacionNegocioException {
        if (tipoLavado == null || (!tipoLavado.equals("Básico") && !tipoLavado.equals("Full"))) {
            throw new ValidacionNegocioException("El tipo de lavado debe ser Básico o Full.");
        }
        this.tipoLavado = tipoLavado;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws ValidacionNegocioException {
        if (estado == null || (!estado.equals("En espera") && !estado.equals("Lavando") &&
                !estado.equals("Secando") && !estado.equals("Entregado"))) {
            throw new ValidacionNegocioException("Estado inválido.");
        }
        this.estado = estado;
    }


    public String getNombreClienteTabla() {
        if (cliente == null) return "";
        return cliente.getNombreCompleto() + " (" + cliente.getRut() + ")";
    }

    public int getCostoTotalTabla() {
        return calcularCostoTotal();
    }
}

