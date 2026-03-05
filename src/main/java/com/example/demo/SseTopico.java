package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@IdClass(SseTopicoId.class)
@Table(name = "tb_sse_topicos")
public class SseTopico {

	@Id
	@Column(name = "topico", nullable = false)
	private String topico;

	@Id
	@Column(name = "chave", nullable = false)
	private String chave;

	@Column(name = "data_registro", nullable = false)
	private LocalDateTime dataRegistro = LocalDateTime.now();

	@Column(name = "payload", nullable = false, columnDefinition = "jsonb")
	private String payload; // Aqui você pode guardar o evento completo em JSON

	public SseTopico() {
	}

	public SseTopico(String topico, String chave, String payload) {
		this.topico = topico;
		this.chave = chave;
		this.payload = payload;
		this.dataRegistro = LocalDateTime.now();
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