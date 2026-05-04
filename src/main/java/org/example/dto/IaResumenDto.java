package org.example.dto;

public class IaResumenDto {

    private Integer totalInteracciones;
    private Double promedioAsistenteMs;
    private Double promedioPreguntasMs;
    private Double promedioOpenalexMs;
    private Double promedioCantidadPreguntas;
    private Double promedioResultadosOpenalex;

    public Integer getTotalInteracciones() {
        return totalInteracciones;
    }

    public void setTotalInteracciones(Integer totalInteracciones) {
        this.totalInteracciones = totalInteracciones;
    }

    public Double getPromedioAsistenteMs() {
        return promedioAsistenteMs;
    }

    public void setPromedioAsistenteMs(Double promedioAsistenteMs) {
        this.promedioAsistenteMs = promedioAsistenteMs;
    }

    public Double getPromedioPreguntasMs() {
        return promedioPreguntasMs;
    }

    public void setPromedioPreguntasMs(Double promedioPreguntasMs) {
        this.promedioPreguntasMs = promedioPreguntasMs;
    }

    public Double getPromedioOpenalexMs() {
        return promedioOpenalexMs;
    }

    public void setPromedioOpenalexMs(Double promedioOpenalexMs) {
        this.promedioOpenalexMs = promedioOpenalexMs;
    }

    public Double getPromedioCantidadPreguntas() {
        return promedioCantidadPreguntas;
    }

    public void setPromedioCantidadPreguntas(Double promedioCantidadPreguntas) {
        this.promedioCantidadPreguntas = promedioCantidadPreguntas;
    }

    public Double getPromedioResultadosOpenalex() {
        return promedioResultadosOpenalex;
    }

    public void setPromedioResultadosOpenalex(Double promedioResultadosOpenalex) {
        this.promedioResultadosOpenalex = promedioResultadosOpenalex;
    }
}