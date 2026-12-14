package model;

import exception.ValidacionNegocioException;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String rut, String nombreCompleto, String telefono) throws ValidacionNegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionNegocioException("El RUT es obligatorio.");
        }
        String r = rut.trim().toUpperCase();
        if (r.length() < 11 || r.length() > 12 || !r.contains("-") || !r.contains(".")) {
            throw new ValidacionNegocioException("RUT inválido. Use el formato 12.345.678-9");
        }
        this.rut = r;
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionNegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || telefono.trim().length() != 9) {
            throw new ValidacionNegocioException("El teléfono debe tener exactamente 9 dígitos.");
        }
        String tel = telefono.trim();
        for (int i = 0; i < tel.length(); i++) {
            if (!Character.isDigit(tel.charAt(i))) {
                throw new ValidacionNegocioException("El teléfono solo puede contener números.");
            }
        }
        this.telefono = tel;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

