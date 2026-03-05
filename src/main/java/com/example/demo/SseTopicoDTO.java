package com.example.demo;

import java.time.LocalDateTime;

public class SseTopicoDTO {

	private String topico;
	private String chave;
	private LocalDateTime dataRegistro;
	private String payload; // JSON em formato String

	public SseTopicoDTO() {
	}

	public SseTopicoDTO(String topico, String chave, LocalDateTime dataRegistro, String payload) {
		this.topico = topico;
		this.chave = chave;
		this.dataRegistro = dataRegistro;
		this.payload = payload;
	}

	public String getTopico() {
		return topico;
	}

	public void setTopico(String topico) {
		this.topico = topico;
	}

	public String getChave() {
		return chave;
	}

	public void setChave(String chave) {
		this.chave = chave;
	}

	public LocalDateTime getDataRegistro() {
		return dataRegistro;
	}

	public void setDataRegistro(LocalDateTime dataRegistro) {
		this.dataRegistro = dataRegistro;
	}

	public String getPayload() {
		return payload;
	}

	public void setPayload(String payload) {
		this.payload = payload;
	}
}