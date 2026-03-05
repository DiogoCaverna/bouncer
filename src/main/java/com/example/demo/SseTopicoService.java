package com.example.demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SseTopicoService {

	private static final String PREFIXO_CANAL = "sse_topico_";
	// Observe que não incluímos a chave aqui, só o nome do tópico.

	@Autowired
	private SseTopicoRepositorio repositorio;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@Transactional
	public SseTopico registrarEvento(String topico, String chave, String jsonPayload) {
		LocalDateTime agora = LocalDateTime.now();

		// 1) Upsert no banco
		repositorio.upsertTopico(topico, chave, jsonPayload, agora);

		// 2) Monta DTO
		SseTopicoDTO dto = new SseTopicoDTO(topico, chave, agora, jsonPayload);

		// 3) NOTIFY no canal do tópico
		notificarViaPostgres(dto);

		// 4) Retorna registro para quem chamou
		return repositorio.findById(new SseTopicoId(topico, chave)).orElse(null);
	}

	private void notificarViaPostgres(SseTopicoDTO dto) {
		try {
			// Serializa o DTO completo, pois contém topico+chave
			String payload = objectMapper.writeValueAsString(dto);
			String payloadEscapado = payload.replace("'", "''");

			// Canal baseado APENAS no tópico
			String canal = PREFIXO_CANAL + dto.getTopico();

			jdbcTemplate.execute("NOTIFY " + canal + ", '" + payloadEscapado + "'");
			System.out.println("NOTIFY no canal: " + canal);

		} catch (JsonProcessingException e) {
			System.err.println("Erro ao serializar notificação: " + e.getMessage());
		}
	}

	/**
	 * Busca um tópico pelo par (topico, chave).
	 */
	public Optional<SseTopico> buscarTopico(String topico, String chave) {
		return repositorio.findById(new SseTopicoId(topico, chave));
	}
}