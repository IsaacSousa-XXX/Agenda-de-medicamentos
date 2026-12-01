package com.isaac.agendamedicamentos.model;

import java.io.Serializable;

public class Horario implements Serializable {
    private Long id;
    private Long medicamentoId;
    private int hora;
    private int minuto;
    private int ativo; // 1 ativo, 0 inativo

    public Horario() {}

    public Horario(Long id, Long medicamentoId, int hora, int minuto, int ativo) {
        this.id = id;
        this.medicamentoId = medicamentoId;
        this.hora = hora;
        this.minuto = minuto;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMedicamentoId() { return medicamentoId; }
    public void setMedicamentoId(Long medicamentoId) { this.medicamentoId = medicamentoId; }
    public int getHora() { return hora; }
    public void setHora(int hora) { this.hora = hora; }
    public int getMinuto() { return minuto; }
    public void setMinuto(int minuto) { this.minuto = minuto; }
    public int getAtivo() { return ativo; }
    public void setAtivo(int ativo) { this.ativo = ativo; }

    public String getHoraFormatada() {
        return String.format("%02d:%02d", hora, minuto);
    }
}
