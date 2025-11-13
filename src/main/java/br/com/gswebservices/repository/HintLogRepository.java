package br.com.gswebservices.repository;

import br.com.gswebservices.entity.HintLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HintLogRepository extends JpaRepository<HintLog, Long> {

    List<HintLog> findBySessionIdOrderByTimestampAsc(Long sessionId);
}