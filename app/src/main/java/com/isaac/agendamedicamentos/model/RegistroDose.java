package com.isaac.agendamedicamentos.model;

import java.io.Serializable;

public class RegistroDose implements Serializable {
    private Long id;
    private Long medicamentoId;
    private String nomeMedicamento;
    private String dataHora;
    private Double latitude;
    private Double longitude;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMedicamentoId() { return medicamentoId; }
    public void setMedicamentoId(Long medicamentoId) { this.medicamentoId = medicamentoId; }
    public String getNomeMedicamento() { return nomeMedicamento; }
    public void setNomeMedicamento(String nomeMedicamento) { this.nomeMedicamento = nomeMedicamento; }
    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    @Override
    public String toString() {
        String txt = dataHora + " - " + nomeMedicamento;
        if (latitude != null && longitude != null) {
            txt += "\nLocal: " + latitude + ", " + longitude;
        }
        return txt;
    }
}
