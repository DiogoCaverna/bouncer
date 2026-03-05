package com.example.demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter.SseEventBuilder;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SseTopicoNotificacaoService {

	private final ObjectMapper objectMapper;

	/**
	 * Estrutura: topico -> (chave -> lista de SseEmitters)
	 */
	private final Map<String, Map<String, List<SseEmitter>>> emittersPorTopicoChave = new ConcurrentHashMap<>();

	public SseTopicoNotificacaoService(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/**
	 * Retorna todos os tópicos em que existam SSE emitters atualmente.
	 */
	public Set<String> obterTodosTopicosAtivos() {
		return emittersPorTopicoChave.keySet();
	}

	/**
	 * Adiciona um SSE Emitter para (topico, chave).
	 */
	public SseEmitter adicionarEmitter(String topico, String chave) {
		SseEmitter emitter = criarEmitter();

		// Mapa interno do tópico
		Map<String, List<SseEmitter>> mapChaves = emittersPorTopicoChave.computeIfAbsent(topico,
				t -> new ConcurrentHashMap<>());

		// Lista de emitters para aquela chave específica
		List<SseEmitter> lista = mapChaves.computeIfAbsent(chave, c -> new CopyOnWriteArrayList<>());

		lista.add(emitter);

		return emitter;
	}

	private SseEmitter criarEmitter() {
		SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

		emitter.onCompletion(() -> removerEmitter(emitter));
		emitter.onTimeout(() -> removerEmitter(emitter));
		emitter.onError(e -> removerEmitter(emitter));

		// Envia um evento inicial
		try {
			emitter.send(SseEmitter.event().name("conexao").data("Conexão SSE estabelecida"));
		} catch (IOException e) {
			emitter.completeWithError(e);
		}

		return emitter;
	}

	/**
	 * Remove um emitter de todas as chaves e tópicos.
	 */
	private void removerEmitter(SseEmitter emitter) {
		emittersPorTopicoChave.forEach((topico, mapaChaves) -> {
			mapaChaves.forEach((chave, lista) -> {
				lista.remove(emitter);
			});
		});

		// Remove tópicos sem chaves e chaves sem emissores
		emittersPorTopicoChave.entrySet().removeIf(e -> {
			e.getValue().entrySet().removeIf(ch -> ch.getValue().isEmpty());
			return e.getValue().isEmpty();
		});
	}

	/**
	 * Lê a notificação (payload) recebida do PostgreSQL. Contém topico + chave, e
	 * envia para a lista de SSE emitters correta.
	 */
	public void processarNotificacao(String payload) {
		try {
			SseTopicoDTO dto = objectMapper.readValue(payload, SseTopicoDTO.class);
			enviarNotificacaoTopico(dto);
		} catch (JsonProcessingException e) {
			System.err.println("Erro ao desserializar payload: " + e.getMessage());
		}
	}

	/**
	 * Envia a notificação para o conjunto de SSE Emitters do (topico, chave).
	 */
	public void enviarNotificacaoTopico(SseTopicoDTO dto) {
		String topico = dto.getTopico();
		String chave = dto.getChave();

		Map<String, List<SseEmitter>> mapaChaves = emittersPorTopicoChave.get(topico);
		if (mapaChaves != null) {
			List<SseEmitter> lista = mapaChaves.get(chave);
			if (lista != null) {
				enviarNotificacaoParaEmitters(lista, dto);
			}
		}
	}

	private void enviarNotificacaoParaEmitters(List<SseEmitter> lista, SseTopicoDTO dto) {
		List<SseEmitter> removidos = new ArrayList<>();

		for (SseEmitter emitter : lista) {
			try {
				emitter.send(getSseEvent(dto));
			} catch (IOException e) {
				removidos.add(emitter);
			}
		}

		lista.removeAll(removidos);
	}

	public SseEventBuilder getSseEvent(SseTopicoDTO dto) {
		return SseEmitter.event().name("evento-topico").data(dto);
	}
}