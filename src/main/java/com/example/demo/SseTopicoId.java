package com.example.demo;

import java.io.Serializable;
import java.util.Objects;

public class SseTopicoId implements Serializable {

	private String topico;
	private String chave;

	public SseTopicoId() {
	}

	public SseTopicoId(String topico, String chave) {
		this.topico = topico;
		this.chave = chave;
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

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof SseTopicoId))
			return false;
		SseTopicoId that = (SseTopicoId) o;
		return Objects.equals(topico, that.topico) && Objects.equals(chave, that.chave);
	}

	@Override
	public int hashCode() {
		return Objects.hash(topico, chave);
	}
}