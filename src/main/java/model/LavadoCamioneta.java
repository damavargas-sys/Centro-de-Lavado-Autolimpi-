package model;

import exception.ValidacionNegocioException;

public class LavadoCamioneta extends ServicioLavado {
    private String tipoCarroceria;
    private boolean limpiezaPickup;

    public LavadoCamioneta() {
    }

    public LavadoCamioneta(String codigoOrden, Cliente cliente, String patente, String tipoLavado,
                           String tipoCarroceria, boolean limpiezaPickup) throws ValidacionNegocioException {
        super(codigoOrden, cliente, patente, tipoLavado);
        setTipoCarroceria(tipoCarroceria);
        this.limpiezaPickup = limpiezaPickup;
    }

    @Override
    public int calcularCostoTotal() {
        int total = 12000;
        if (getTipoLavado().equals("Full")) {
            total = total + 3000;
        }
        if (limpiezaPickup) {
            total = total + 2500;
        }
        return total;
    }

    @Override
    public String getTipoServicio() {
        return "CAMIONETA";
    }

    public String getTipoCarroceria() { return tipoCarroceria; }

    public void setTipoCarroceria(String tipoCarroceria) throws ValidacionNegocioException {
        if (tipoCarroceria == null || (!tipoCarroceria.equals("SUV") && !tipoCarroceria.equals("Pick-Up"))) {
            throw new ValidacionNegocioException("La carrocería debe ser SUV o Pick-Up.");
        }
        this.tipoCarroceria = tipoCarroceria;
    }

    public boolean isLimpiezaPickup() { return limpiezaPickup; }

    public void setLimpiezaPickup(boolean limpiezaPickup) { this.limpiezaPickup = limpiezaPickup; }
}
