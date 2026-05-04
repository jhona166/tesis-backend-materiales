package org.example.dto;

import java.time.LocalDateTime;

public class IaInteraccionDto {

    private Integer id;
    private String usuario;
    private String rol;
    private String modulo;
    private String tipo;
    private Integer tiempoAsistenteMs;
    private Integer tiempoPreguntasMs;
    private Integer tiempoOpenalexMs;
    private Integer cantidadPreguntas;
    private Integer cantidadResultados;
    private String detalle;
    private LocalDateTime fechaHora;
    private String promptConsulta;



    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getTiempoAsistenteMs() {
        return tiempoAsistenteMs;
    }

    public void setTiempoAsistenteMs(Integer tiempoAsistenteMs) {
        this.tiempoAsistenteMs = tiempoAsistenteMs;
    }

    public Integer getTiempoPreguntasMs() {
        return tiempoPreguntasMs;
    }

    public void setTiempoPreguntasMs(Integer tiempoPreguntasMs) {
        this.tiempoPreguntasMs = tiempoPreguntasMs;
    }

    public Integer getTiempoOpenalexMs() {
        return tiempoOpenalexMs;
    }

    public void setTiempoOpenalexMs(Integer tiempoOpenalexMs) {
        this.tiempoOpenalexMs = tiempoOpenalexMs;
    }

    public Integer getCantidadPreguntas() {
        return cantidadPreguntas;
    }

    public void setCantidadPreguntas(Integer cantidadPreguntas) {
        this.cantidadPreguntas = cantidadPreguntas;
    }

    public Integer getCantidadResultados() {
        return cantidadResultados;
    }

    public void setCantidadResultados(Integer cantidadResultados) {
        this.cantidadResultados = cantidadResultados;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }


    public String getPromptConsulta() {
        return promptConsulta;
    }

    public void setPromptConsulta(String promptConsulta) {
        this.promptConsulta = promptConsulta;
    }
}