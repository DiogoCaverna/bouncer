package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Repository
public interface SseTopicoRepositorio extends JpaRepository<SseTopico, SseTopicoId> {

	@Modifying
	@Transactional
	@Query(value = "WITH upsert AS (" + "  UPDATE tb_sse_topicos "
			+ "  SET payload = CAST(:payload AS jsonb), data_registro = :dataRegistro "
			+ "  WHERE topico = :topico AND chave = :chave " + "  RETURNING *" + ") "
			+ "INSERT INTO tb_sse_topicos (topico, chave, payload, data_registro) "
			+ "SELECT :topico, :chave, CAST(:payload AS jsonb), :dataRegistro "
			+ "WHERE NOT EXISTS (SELECT * FROM upsert)", nativeQuery = true)
	void upsertTopico(@Param("topico") String topico, @Param("chave") String chave, @Param("payload") String payload,
			@Param("dataRegistro") LocalDateTime dataRegistro);
}