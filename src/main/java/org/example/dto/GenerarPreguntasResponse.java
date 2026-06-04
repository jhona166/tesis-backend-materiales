package org.example.dto;

import java.util.List;

public class GenerarPreguntasResponse {
    private List<PreguntaGeneradaDto> preguntas;
    private String raw;

    public List<PreguntaGeneradaDto> getPreguntas() { return preguntas; }
    public void setPreguntas(List<PreguntaGeneradaDto> preguntas) { this.preguntas = preguntas; }

    public String getRaw() { return raw; }
    public void setRaw(String raw) { this.raw = raw; }
}