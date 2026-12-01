package com.isaac.agendamedicamentos.model;

import java.io.Serializable;

public class Medicamento implements Serializable {
    private Long id;
    private String nome;
    private String dose;
    private String forma;
    private String observacoes;
    private String fotoPath;
    private String audioPath;

    public Medicamento() {
    }

    public Medicamento(Long id, String nome, String dose, String forma, String observacoes, String fotoPath, String audioPath) {
        this.id = id;
        this.nome = nome;
        this.dose = dose;
        this.forma = forma;
        this.observacoes = observacoes;
        this.fotoPath = fotoPath;
        this.audioPath = audioPath;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDose() { return dose; }
    public void setDose(String dose) { this.dose = dose; }
    public String getForma() { return forma; }
    public void setForma(String forma) { this.forma = forma; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public String getFotoPath() { return fotoPath; }
    public void setFotoPath(String fotoPath) { this.fotoPath = fotoPath; }
    public String getAudioPath() { return audioPath; }
    public void setAudioPath(String audioPath) { this.audioPath = audioPath; }

    @Override
    public String toString() {
        String texto = nome;
        if (dose != null && !dose.trim().isEmpty()) {
            texto += " - " + dose;
        }
        if (forma != null && !forma.trim().isEmpty()) {
            texto += " (" + forma + ")";
        }
        return texto;
    }
}
