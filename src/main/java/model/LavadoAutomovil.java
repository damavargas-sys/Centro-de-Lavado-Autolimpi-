package model;

import exception.ValidacionNegocioException;

public class LavadoAutomovil extends ServicioLavado {
    private String tamanoAuto;
    private boolean incluyeAspirado;

    public LavadoAutomovil() {
    }

    public LavadoAutomovil(String codigoOrden, Cliente cliente, String patente, String tipoLavado,
                           String tamanoAuto, boolean incluyeAspirado) throws ValidacionNegocioException {
        super(codigoOrden, cliente, patente, tipoLavado);
        setTamanoAuto(tamanoAuto);
        this.incluyeAspirado = incluyeAspirado;
    }

    @Override
    public int calcularCostoTotal() {
        int total = 8000;
        if (getTipoLavado().equals("Full")) {
            total = total + 2000;
        }
        if (incluyeAspirado) {
            total = total + 1500;
        }
        return total;
    }

    @Override
    public String getTipoServicio() {
        return "AUTOMOVIL";
    }

    public String getTamanoAuto() { return tamanoAuto; }

    public void setTamanoAuto(String tamanoAuto) throws ValidacionNegocioException {
        if (tamanoAuto == null || (!tamanoAuto.equals("Compacto") && !tamanoAuto.equals("Sedán"))) {
            throw new ValidacionNegocioException("El tamaño debe ser Compacto o Sedán.");
        }
        this.tamanoAuto = tamanoAuto;
    }

    public boolean isIncluyeAspirado() { return incluyeAspirado; }

    public void setIncluyeAspirado(boolean incluyeAspirado) { this.incluyeAspirado = incluyeAspirado; }
}
